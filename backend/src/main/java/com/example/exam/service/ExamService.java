package com.example.exam.service;

import com.alibaba.fastjson2.JSON;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.example.exam.common.BusinessException;
import com.example.exam.entity.*;
import com.example.exam.mapper.*;
import com.example.exam.security.LoginUser;
import com.example.exam.service.impl.AutoGradingService;
import com.example.exam.vo.ExamPaperVO;
import com.example.exam.vo.ResultVO;
import lombok.RequiredArgsConstructor;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

/**
 * 考试与作答服务：开始考试、限时提交、超时处理
 * 指标：同一考生不可重复开考；提交事务完整
 */
@Service
@RequiredArgsConstructor
public class ExamService {

    private static final String EXAM_LOCK_PREFIX = "exam:lock:";

    private final PaperMapper paperMapper;
    private final PaperQuestionMapper paperQuestionMapper;
    private final QuestionMapper questionMapper;
    private final ExamRecordMapper recordMapper;
    private final AnswerRecordMapper answerMapper;
    private final AutoGradingService gradingService;
    private final RedisTemplate<String, Object> redisTemplate;

    /** 开始考试：Redis 分布式锁 + 数据库唯一索引双保险防重复开考 */
    @Transactional(rollbackFor = Exception.class)
    public ExamPaperVO start(Long paperId, LoginUser user) {
        // Redis 分布式锁：同一考生同一试卷互斥
        String lockKey = EXAM_LOCK_PREFIX + paperId + ":" + user.getUserId();
        Boolean locked = redisTemplate.opsForValue().setIfAbsent(lockKey, "1", 30, TimeUnit.MINUTES);
        if (!Boolean.TRUE.equals(locked)) {
            throw new BusinessException(409, "同一考生不可重复开考");
        }
        try {
            Paper paper = paperMapper.selectById(paperId);
            if (paper == null || paper.getStatus() == null || paper.getStatus() != 1) {
                throw new BusinessException(404, "试卷不存在或未发布");
            }
            // 唯一索引兜底
            Long exists = recordMapper.selectCount(new LambdaQueryWrapper<ExamRecord>()
                    .eq(ExamRecord::getPaperId, paperId)
                    .eq(ExamRecord::getUserId, user.getUserId()));
            if (exists != null && exists > 0) {
                throw new BusinessException(409, "同一考生不可重复开考");
            }

            ExamRecord record = new ExamRecord();
            record.setPaperId(paperId);
            record.setUserId(user.getUserId());
            LocalDateTime now = LocalDateTime.now();
            record.setStartTime(now);
            record.setEndTime(now.plusMinutes(paper.getDurationMinutes()));
            record.setStatus("ONGOING");
            record.setObjectiveScore(BigDecimal.ZERO);
            record.setSubjectiveScore(BigDecimal.ZERO);
            record.setTotalScore(BigDecimal.ZERO);
            record.setDeleted(0);
            recordMapper.insert(record);

            return buildPaper(record, paper);
        } catch (Exception e) {
            // 事务回滚时释放锁，允许重试
            redisTemplate.delete(lockKey);
            if (e instanceof BusinessException) throw (BusinessException) e;
            throw new BusinessException(500, "开考失败：" + e.getMessage());
        }
    }

    /** 构造考生试卷（剥离答案，防止泄题） */
    private ExamPaperVO buildPaper(ExamRecord record, Paper paper) {
        List<PaperQuestion> pqList = paperQuestionMapper.selectList(new LambdaQueryWrapper<PaperQuestion>()
                .eq(PaperQuestion::getPaperId, paper.getId()).orderByAsc(PaperQuestion::getSort));
        List<Long> qids = pqList.stream().map(PaperQuestion::getQuestionId).collect(Collectors.toList());
        Map<Long, Question> qMap = qids.isEmpty() ? Map.of()
                : questionMapper.selectBatchIds(qids).stream().collect(Collectors.toMap(Question::getId, q -> q));
        Map<Long, BigDecimal> scoreMap = pqList.stream().collect(Collectors.toMap(
                PaperQuestion::getQuestionId, PaperQuestion::getScore, (a, b) -> a));

        ExamPaperVO vo = new ExamPaperVO();
        vo.setRecordId(record.getId());
        vo.setPaperId(paper.getId());
        vo.setPaperName(paper.getName());
        vo.setDurationMinutes(paper.getDurationMinutes());
        vo.setStartTime(record.getStartTime());
        vo.setEndTime(record.getEndTime());
        vo.setTotalScore(paper.getTotalScore());
        List<ExamPaperVO.QuestionVO> questions = new ArrayList<>();
        for (PaperQuestion pq : pqList) {
            Question q = qMap.get(pq.getQuestionId());
            if (q == null) continue;
            ExamPaperVO.QuestionVO qv = new ExamPaperVO.QuestionVO();
            qv.setQuestionId(q.getId());
            qv.setType(q.getType());
            qv.setStem(q.getStem());
            if (q.getOptionsJson() != null) {
                qv.setOptions(JSON.parseArray(q.getOptionsJson(), String.class));
            }
            qv.setScore(scoreMap.get(q.getId()));
            questions.add(qv);
        }
        vo.setQuestions(questions);
        return vo;
    }

    /** 交卷：限时校验 + 自动判卷 + 事务完整写入 */
    @Transactional(rollbackFor = Exception.class)
    public ResultVO submit(Long recordId, Map<Long, String> answers, LoginUser user) {
        ExamRecord record = recordMapper.selectById(recordId);
        if (record == null || !record.getUserId().equals(user.getUserId())) {
            throw new BusinessException(403, "无权提交他人考试记录");
        }
        if (!"ONGOING".equals(record.getStatus())) {
            throw new BusinessException(409, "该考试已提交，不可重复提交");
        }
        LocalDateTime now = LocalDateTime.now();
        // 超时处理：超过应结束时间强制按超时提交
        boolean overdue = now.isAfter(record.getEndTime());

        List<PaperQuestion> pqList = paperQuestionMapper.selectList(new LambdaQueryWrapper<PaperQuestion>()
                .eq(PaperQuestion::getPaperId, record.getPaperId()));
        List<Long> qids = pqList.stream().map(PaperQuestion::getQuestionId).collect(Collectors.toList());
        Map<Long, Question> qMap = qids.isEmpty() ? Map.of()
                : questionMapper.selectBatchIds(qids).stream().collect(Collectors.toMap(Question::getId, q -> q));
        Map<Long, BigDecimal> scoreMap = pqList.stream().collect(Collectors.toMap(
                PaperQuestion::getQuestionId, PaperQuestion::getScore, (a, b) -> a));

        // 自动判卷（BigDecimal 精确计分）
        var gradeResult = gradingService.grade(qMap, scoreMap, answers == null ? Map.of() : answers);

        // 作答明细事务写入
        for (var detail : gradeResult.getDetails()) {
            AnswerRecord ar = new AnswerRecord();
            ar.setRecordId(recordId);
            ar.setQuestionId(detail.getQuestionId());
            ar.setUserAnswer(detail.getUserAnswer());
            ar.setCorrectAnswer(detail.getCorrectAnswer());
            ar.setScore(detail.getScore());
            ar.setIsCorrect(detail.getCorrect() ? 1 : 0);
            answerMapper.insert(ar);
        }

        record.setSubmitTime(now);
        record.setStatus(overdue ? "OVERDUE" : "SUBMITTED");
        record.setObjectiveScore(gradeResult.getObjective());
        record.setSubjectiveScore(gradeResult.getSubjective());
        record.setTotalScore(gradeResult.getTotal());
        recordMapper.updateById(record);

        // 释放开考锁
        redisTemplate.delete(EXAM_LOCK_PREFIX + record.getPaperId() + ":" + user.getUserId());

        ResultVO vo = new ResultVO();
        vo.setRecordId(recordId);
        vo.setPaperName(paperMapper.selectById(record.getPaperId()).getName());
        vo.setSubmitTime(now);
        vo.setObjectiveScore(gradeResult.getObjective());
        vo.setSubjectiveScore(gradeResult.getSubjective());
        vo.setTotalScore(gradeResult.getTotal());
        vo.setDetails(gradeResult.getDetails());
        return vo;
    }

    /** 查看成绩 */
    public ResultVO result(Long recordId, LoginUser user) {
        ExamRecord record = recordMapper.selectById(recordId);
        if (record == null) throw new BusinessException(404, "记录不存在");
        if (!user.getRole().equals("ADMIN") && !user.getRole().equals("TEACHER")
                && !record.getUserId().equals(user.getUserId())) {
            throw new BusinessException(403, "越权访问：无权查看他人成绩");
        }
        ResultVO vo = new ResultVO();
        vo.setRecordId(recordId);
        vo.setTotalScore(record.getTotalScore());
        vo.setObjectiveScore(record.getObjectiveScore());
        vo.setSubjectiveScore(record.getSubjectiveScore());
        vo.setSubmitTime(record.getSubmitTime());
        Paper p = paperMapper.selectById(record.getPaperId());
        vo.setPaperName(p == null ? "" : p.getName());
        List<AnswerRecord> ars = answerMapper.selectList(new LambdaQueryWrapper<AnswerRecord>()
                .eq(AnswerRecord::getRecordId, recordId));
        vo.setDetails(ars.stream().map(ar -> {
            ResultVO.Detail d = new ResultVO.Detail();
            d.setQuestionId(ar.getQuestionId());
            d.setUserAnswer(ar.getUserAnswer());
            d.setCorrectAnswer(ar.getCorrectAnswer());
            d.setScore(ar.getScore());
            d.setCorrect(ar.getIsCorrect() == 1);
            Question q = questionMapper.selectById(ar.getQuestionId());
            d.setStem(q == null ? "" : q.getStem());
            return d;
        }).collect(Collectors.toList()));
        return vo;
    }
}
