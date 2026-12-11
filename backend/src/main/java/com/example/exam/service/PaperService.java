package com.example.exam.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.example.exam.common.BusinessException;
import com.example.exam.dto.PaperGenerateRequest;
import com.example.exam.entity.Paper;
import com.example.exam.entity.PaperQuestion;
import com.example.exam.entity.Question;
import com.example.exam.mapper.PaperMapper;
import com.example.exam.mapper.PaperQuestionMapper;
import com.example.exam.mapper.QuestionMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * 试卷管理服务：手工组卷、按比例随机抽题、总分校验
 * 指标：抽题不重复；总分与设定偏差为 0
 */
@Service
@RequiredArgsConstructor
public class PaperService extends ServiceImpl<PaperMapper, Paper> {

    private final QuestionMapper questionMapper;
    private final PaperQuestionMapper paperQuestionMapper;

    /** 随机组卷：按题型/分类规则抽题（Fisher-Yates 洗牌），去重且总分精确等于设定值 */
    @Transactional(rollbackFor = Exception.class)
    public Long generate(PaperGenerateRequest req, Long creatorId) {
        List<Question> selected = new ArrayList<>();
        Set<Long> usedIds = new HashSet<>(); // 保证抽题不重复

        for (PaperGenerateRequest.Rule rule : req.getRules()) {
            LambdaQueryWrapper<Question> q = new LambdaQueryWrapper<>();
            q.eq(Question::getType, rule.getType())
             .eq(rule.getCategoryId() != null, Question::getCategoryId, rule.getCategoryId())
             .eq(Question::getDeleted, 0);
            List<Question> pool = questionMapper.selectList(q);
            // 洗牌后取前 N 条，天然不重复
            Collections.shuffle(pool);
            int need = rule.getCount() == null ? 0 : rule.getCount();
            if (pool.size() < need) {
                throw new BusinessException(400, "题库数量不足：" + rule.getType() + " 需要 " + need + " 题，仅有 " + pool.size() + " 题");
            }
            for (int i = 0; i < need; i++) {
                if (usedIds.add(pool.get(i).getId())) {
                    selected.add(pool.get(i));
                }
            }
        }

        // 总分校验：使用 BigDecimal 累加，与设定偏差必须为 0
        BigDecimal actual = BigDecimal.ZERO;
        for (PaperGenerateRequest.Rule rule : req.getRules()) {
            int count = rule.getCount() == null ? 0 : rule.getCount();
            BigDecimal score = rule.getScore() == null ? BigDecimal.ZERO : rule.getScore();
            actual = actual.add(score.multiply(BigDecimal.valueOf(count)));
        }
        if (actual.compareTo(req.getTotalScore()) != 0) {
            throw new BusinessException(400, "总分校验失败：规则合计 " + actual + " 与设定 " + req.getTotalScore() + " 偏差不为 0");
        }

        Paper paper = new Paper();
        paper.setName(req.getName());
        paper.setTotalScore(req.getTotalScore());
        paper.setDurationMinutes(req.getDurationMinutes());
        paper.setStatus(1);
        paper.setCreatorId(creatorId);
        paper.setDeleted(0);
        baseMapper.insert(paper);

        int idx = 0;
        for (PaperGenerateRequest.Rule rule : req.getRules()) {
            for (Question question : selected) {
                if (!question.getType().equals(rule.getType())) continue;
                PaperQuestion pq = new PaperQuestion();
                pq.setPaperId(paper.getId());
                pq.setQuestionId(question.getId());
                pq.setSort(++idx);
                pq.setScore(rule.getScore());
                paperQuestionMapper.insert(pq);
            }
        }
        return paper.getId();
    }

    /** 手工组卷：直接指定题目 ID 列表与每题分值 */
    @Transactional(rollbackFor = Exception.class)
    public Long manual(String name, BigDecimal totalScore, Integer duration,
                       List<Long> questionIds, List<BigDecimal> scores, Long creatorId) {
        if (questionIds == null || scores == null || questionIds.size() != scores.size()) {
            throw new BusinessException(400, "题目与分值列表数量不一致");
        }
        Set<Long> unique = new HashSet<>(questionIds);
        if (unique.size() != questionIds.size()) {
            throw new BusinessException(400, "抽题不重复：题目 ID 存在重复");
        }
        BigDecimal sum = BigDecimal.ZERO;
        for (BigDecimal s : scores) sum = sum.add(s);
        if (sum.compareTo(totalScore) != 0) {
            throw new BusinessException(400, "总分校验失败：合计 " + sum + " 与设定 " + totalScore + " 偏差不为 0");
        }
        Paper paper = new Paper();
        paper.setName(name);
        paper.setTotalScore(totalScore);
        paper.setDurationMinutes(duration);
        paper.setStatus(1);
        paper.setCreatorId(creatorId);
        paper.setDeleted(0);
        baseMapper.insert(paper);
        for (int i = 0; i < questionIds.size(); i++) {
            PaperQuestion pq = new PaperQuestion();
            pq.setPaperId(paper.getId());
            pq.setQuestionId(questionIds.get(i));
            pq.setSort(i + 1);
            pq.setScore(scores.get(i));
            paperQuestionMapper.insert(pq);
        }
        return paper.getId();
    }

    public List<Paper> list() {
        return baseMapper.selectList(new LambdaQueryWrapper<Paper>()
                .eq(Paper::getDeleted, 0).orderByDesc(Paper::getId));
    }

    /** 删除试卷（管理员）：逻辑删除试卷，并清理试卷-题目关联，防止残留 */
    @Transactional(rollbackFor = Exception.class)
    public void deletePaper(Long id) {
        if (id == null) throw new BusinessException(400, "试卷 ID 不能为空");
        Paper paper = baseMapper.selectById(id);
        if (paper == null || Integer.valueOf(1).equals(paper.getDeleted())) {
            throw new BusinessException(404, "试卷不存在");
        }
        Paper upd = new Paper();
        upd.setId(id);
        upd.setDeleted(1);
        baseMapper.updateById(upd);
        paperQuestionMapper.delete(new LambdaQueryWrapper<PaperQuestion>()
                .eq(PaperQuestion::getPaperId, id));
    }
}
