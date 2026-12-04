package com.example.exam.service.impl;

import com.example.exam.entity.Question;
import com.example.exam.vo.ResultVO;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * 自动判卷服务
 * 指标：客观题自动判分、主观题按规则评分；边界分数判定正确，无浮点误差
 * 实现要点：全程 BigDecimal，禁用 double/float；答案规范化比较（去空格、大写）
 */
@Service
@RequiredArgsConstructor
public class AutoGradingService {

    @Data
    @AllArgsConstructor
    public static class GradeResult {
        private BigDecimal objective;
        private BigDecimal subjective;
        private BigDecimal total;
        private List<ResultVO.Detail> details;
    }

    /** 判卷主入口 */
    public GradeResult grade(Map<Long, Question> questionMap,
                             Map<Long, BigDecimal> scoreMap,
                             Map<Long, String> answers) {
        BigDecimal objective = BigDecimal.ZERO;
        BigDecimal subjective = BigDecimal.ZERO;
        List<ResultVO.Detail> details = new ArrayList<>();

        for (Map.Entry<Long, Question> entry : questionMap.entrySet()) {
            Long qid = entry.getKey();
            Question q = entry.getValue();
            BigDecimal score = scoreMap.getOrDefault(qid, BigDecimal.ZERO);
            String userAnswer = normalize(answers.get(qid));
            String correct = normalize(q.getAnswer());
            BigDecimal got = BigDecimal.ZERO;
            boolean correctFlag = false;

            if ("SINGLE".equals(q.getType()) || "JUDGE".equals(q.getType())) {
                // 单选/判断：精确相等判分
                correctFlag = userAnswer.equals(correct);
                got = correctFlag ? score : BigDecimal.ZERO;
                objective = objective.add(got);
            } else if ("MULTI".equals(q.getType())) {
                // 多选：全部选对得满分；少选按每个正确选项得分；错选 0 分（边界判定）
                correctFlag = userAnswer.equals(correct);
                if (correctFlag) {
                    got = score;
                } else if (!userAnswer.isEmpty() && isSubset(userAnswer, correct)) {
                    int correctCount = correct.length();
                    int selectedCount = userAnswer.length();
                    got = score.multiply(BigDecimal.valueOf(selectedCount))
                            .divide(BigDecimal.valueOf(correctCount), 2, RoundingMode.HALF_UP);
                }
                objective = objective.add(got);
            } else if ("SUBJECTIVE".equals(q.getType())) {
                // 主观题：按评分要点命中数比例给分（规则评分），保留 2 位小数
                got = subjectiveScore(q, userAnswer, score);
                correctFlag = got.compareTo(score) == 0;
                subjective = subjective.add(got);
            }
            // 边界分数归零保护：避免出现 -0.00 或超出满分
            got = got.max(BigDecimal.ZERO).min(score);

            ResultVO.Detail d = new ResultVO.Detail();
            d.setQuestionId(qid);
            d.setStem(q.getStem());
            d.setUserAnswer(userAnswer);
            d.setCorrectAnswer(correct);
            d.setScore(got.setScale(2, RoundingMode.HALF_UP));
            d.setCorrect(correctFlag);
            details.add(d);
        }
        BigDecimal total = objective.add(subjective).setScale(2, RoundingMode.HALF_UP);
        return new GradeResult(
                objective.setScale(2, RoundingMode.HALF_UP),
                subjective.setScale(2, RoundingMode.HALF_UP),
                total, details);
    }

    /** 主观题规则评分：答案中按 "|" 分隔评分要点，命中一个要点得 1/要点数 */
    private BigDecimal subjectiveScore(Question q, String userAnswer, BigDecimal fullScore) {
        if (q.getAnswer() == null || q.getAnswer().isBlank()) return BigDecimal.ZERO;
        String[] points = q.getAnswer().split("\\|");
        int hit = 0;
        for (String point : points) {
            String p = point.trim().toUpperCase();
            if (!p.isEmpty() && userAnswer.toUpperCase().contains(p)) hit++;
        }
        if (hit == 0) return BigDecimal.ZERO;
        return fullScore.multiply(BigDecimal.valueOf(hit))
                .divide(BigDecimal.valueOf(points.length), 2, RoundingMode.HALF_UP);
    }

    /** 答案规范化：去空白、转大写、多选排序（保证 ABD 与 BDA 等价） */
    private String normalize(String s) {
        if (s == null) return "";
        String cleaned = s.replaceAll("\\s+", "").toUpperCase();
        char[] chars = cleaned.toCharArray();
        java.util.Arrays.sort(chars);
        return new String(chars);
    }

    /** 判断 user 是否为 correct 的子集（多选少选判定） */
    private boolean isSubset(String user, String correct) {
        for (char c : user.toCharArray()) {
            if (correct.indexOf(c) < 0) return false;
        }
        return true;
    }
}
