package com.example.exam.service;

import com.alibaba.fastjson2.JSON;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.example.exam.entity.AnswerRecord;
import com.example.exam.entity.ExamRecord;
import com.example.exam.entity.Paper;
import com.example.exam.entity.Question;
import com.example.exam.entity.QuestionCategory;
import com.example.exam.mapper.AnswerRecordMapper;
import com.example.exam.mapper.ExamRecordMapper;
import com.example.exam.mapper.PaperMapper;
import com.example.exam.mapper.QuestionCategoryMapper;
import com.example.exam.mapper.QuestionMapper;
import com.example.exam.security.LoginUser;
import com.example.exam.vo.WrongBookVO;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * 错题本服务
 * 数据源：answer_record 中 is_correct = 0 的作答明细，关联 question 得到题型，
 * 关联 exam_record 得到考生与提交时间。同一道题做错多次会聚合，记录错误次数与最近错误时间。
 * 学生只看自己的错题；教师/管理员可查看全部错题用于教学分析。
 */
@Service
@RequiredArgsConstructor
public class WrongBookService {

    private static final List<String> TYPE_ORDER = List.of("SINGLE", "MULTI", "JUDGE", "SUBJECTIVE");

    private final ExamRecordMapper recordMapper;
    private final AnswerRecordMapper answerMapper;
    private final QuestionMapper questionMapper;
    private final QuestionCategoryMapper categoryMapper;
    private final PaperMapper paperMapper;

    /** 错题列表：可按题型、题干关键字过滤，按错误次数与最近错误时间排序 */
    public List<WrongBookVO> list(LoginUser user, String type, String keyword) {
        List<ExamRecord> records = myRecords(user);
        if (records.isEmpty()) return Collections.emptyList();

        Map<Long, ExamRecord> recordMap = records.stream()
                .collect(Collectors.toMap(ExamRecord::getId, r -> r, (a, b) -> a));
        List<Long> recordIds = new ArrayList<>(recordMap.keySet());

        List<AnswerRecord> wrongs = answerMapper.selectList(new LambdaQueryWrapper<AnswerRecord>()
                .in(AnswerRecord::getRecordId, recordIds)
                .eq(AnswerRecord::getIsCorrect, 0));
        if (wrongs.isEmpty()) return Collections.emptyList();

        List<Long> qids = wrongs.stream().map(AnswerRecord::getQuestionId)
                .filter(Objects::nonNull).distinct().collect(Collectors.toList());
        Map<Long, Question> qMap = qids.isEmpty() ? Map.of()
                : questionMapper.selectBatchIds(qids).stream()
                        .collect(Collectors.toMap(Question::getId, q -> q, (a, b) -> a));

        Set<Long> catIds = qMap.values().stream().map(Question::getCategoryId)
                .filter(Objects::nonNull).collect(Collectors.toSet());
        Map<Long, String> catNames = catIds.isEmpty() ? Map.of()
                : categoryMapper.selectBatchIds(catIds).stream()
                        .collect(Collectors.toMap(QuestionCategory::getId, QuestionCategory::getName, (a, b) -> a));

        Set<Long> paperIds = records.stream().map(ExamRecord::getPaperId)
                .filter(Objects::nonNull).collect(Collectors.toSet());
        Map<Long, String> paperNames = paperIds.isEmpty() ? Map.of()
                : paperMapper.selectBatchIds(paperIds).stream()
                        .collect(Collectors.toMap(Paper::getId, Paper::getName, (a, b) -> a));

        // 按题目聚合：错题次数累加，保留最近一次的作答与试卷
        Map<Long, WrongBookVO> merged = new LinkedHashMap<>();
        for (AnswerRecord ar : wrongs) {
            Question q = qMap.get(ar.getQuestionId());
            if (q == null) continue;
            ExamRecord rec = recordMap.get(ar.getRecordId());
            LocalDateTime wrongTime = rec == null ? null : rec.getSubmitTime();
            WrongBookVO vo = merged.get(q.getId());
            if (vo == null) {
                vo = new WrongBookVO();
                vo.setQuestionId(q.getId());
                vo.setStem(q.getStem());
                vo.setType(q.getType());
                vo.setTypeName(WrongBookVO.typeName(q.getType()));
                vo.setCategoryName(catNames.get(q.getCategoryId()));
                vo.setOptions(q.getOptionsJson() == null ? Collections.emptyList()
                        : JSON.parseArray(q.getOptionsJson(), String.class));
                vo.setUserAnswer(ar.getUserAnswer());
                vo.setCorrectAnswer(ar.getCorrectAnswer());
                vo.setAnalysis(q.getAnalysis());
                vo.setScore(ar.getScore());
                vo.setFullScore(q.getScore());
                vo.setWrongCount(1);
                vo.setLastWrongTime(wrongTime);
                vo.setPaperName(rec == null ? null : paperNames.get(rec.getPaperId()));
                merged.put(q.getId(), vo);
            } else {
                vo.setWrongCount(vo.getWrongCount() + 1);
                if (wrongTime != null && (vo.getLastWrongTime() == null || wrongTime.isAfter(vo.getLastWrongTime()))) {
                    vo.setLastWrongTime(wrongTime);
                    vo.setUserAnswer(ar.getUserAnswer());
                    vo.setCorrectAnswer(ar.getCorrectAnswer());
                    vo.setPaperName(rec == null ? vo.getPaperName() : paperNames.get(rec.getPaperId()));
                }
            }
        }

        return merged.values().stream()
                .filter(v -> type == null || type.isBlank() || type.equals(v.getType()))
                .filter(v -> keyword == null || keyword.isBlank()
                        || (v.getStem() != null && v.getStem().contains(keyword)))
                .sorted(Comparator.comparing(WrongBookVO::getWrongCount, Comparator.reverseOrder())
                        .thenComparing(WrongBookVO::getLastWrongTime,
                                Comparator.nullsLast(Comparator.reverseOrder())))
                .collect(Collectors.toList());
    }

    /** 题型分布统计：固定返回四种题型（含 0），便于页面直接渲染筛选卡片 */
    public List<WrongBookVO.TypeStat> typeStats(LoginUser user) {
        List<WrongBookVO> all = list(user, null, null);
        Map<String, Long> counts = all.stream()
                .collect(Collectors.groupingBy(
                        v -> v.getType() == null ? "UNKNOWN" : v.getType(), Collectors.counting()));

        List<WrongBookVO.TypeStat> stats = new ArrayList<>();
        for (String t : TYPE_ORDER) {
            WrongBookVO.TypeStat s = new WrongBookVO.TypeStat();
            s.setType(t);
            s.setTypeName(WrongBookVO.typeName(t));
            s.setCount(counts.getOrDefault(t, 0L).intValue());
            stats.add(s);
        }
        long known = stats.stream().mapToLong(WrongBookVO.TypeStat::getCount).sum();
        if (known != all.size()) {
            WrongBookVO.TypeStat s = new WrongBookVO.TypeStat();
            s.setType("UNKNOWN");
            s.setTypeName("其他题型");
            s.setCount((int) (all.size() - known));
            stats.add(s);
        }
        return stats;
    }

    /** 当前用户可见的考试记录：学生仅本人，教师/管理员为全部 */
    private List<ExamRecord> myRecords(LoginUser user) {
        LambdaQueryWrapper<ExamRecord> q = new LambdaQueryWrapper<ExamRecord>()
                .eq(ExamRecord::getDeleted, 0);
        if ("STUDENT".equals(user.getRole())) {
            q.eq(ExamRecord::getUserId, user.getUserId());
        }
        q.select(ExamRecord::getId, ExamRecord::getPaperId, ExamRecord::getSubmitTime);
        return recordMapper.selectList(q);
    }
}
