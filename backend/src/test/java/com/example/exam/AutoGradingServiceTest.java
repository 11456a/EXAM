package com.example.exam;

import com.example.exam.entity.Question;
import com.example.exam.service.impl.AutoGradingService;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

/**
 * 自动判卷边界测试：验证无浮点误差、边界分数判定正确
 */
class AutoGradingServiceTest {

    private final AutoGradingService service = new AutoGradingService();

    @Test
    void 单选题判分正确() {
        Question q = new Question();
        q.setId(1L); q.setType("SINGLE"); q.setStem("1+1=?"); q.setAnswer("B");
        Map<Long, Question> qs = Map.of(1L, q);
        Map<Long, BigDecimal> scores = Map.of(1L, new BigDecimal("2.00"));

        var r = service.grade(qs, scores, Map.of(1L, "B"));
        assertEquals(0, r.getTotal().compareTo(new BigDecimal("2.00")), "答对得满分");

        var w = service.grade(qs, scores, Map.of(1L, "A"));
        assertEquals(0, w.getTotal().compareTo(BigDecimal.ZERO), "答错得 0 分");
    }

    @Test
    void 多选题边界分数判定无浮点误差() {
        Question q = new Question();
        q.setId(2L); q.setType("MULTI"); q.setStem("以下哪些是质数？"); q.setAnswer("ABC");
        Map<Long, Question> qs = Map.of(2L, q);
        Map<Long, BigDecimal> scores = Map.of(2L, new BigDecimal("3.00"));

        // 全选对
        var full = service.grade(qs, scores, Map.of(2L, "ABC"));
        assertEquals(0, full.getTotal().compareTo(new BigDecimal("3.00")));
        // 少选一个：3 * 2 / 3 = 2.00，精确无浮点误差
        var partial = service.grade(qs, scores, Map.of(2L, "AB"));
        assertEquals(0, partial.getTotal().compareTo(new BigDecimal("2.00")), "少选按比例得分，无浮点误差");
        // 错选：0 分
        var wrong = service.grade(qs, scores, Map.of(2L, "AD"));
        assertEquals(0, wrong.getTotal().compareTo(BigDecimal.ZERO), "含错误选项得 0 分");
    }

    @Test
    void 小数分值累加无精度丢失() {
        Question q1 = new Question(); q1.setId(1L); q1.setType("SINGLE"); q1.setAnswer("A");
        Question q2 = new Question(); q2.setId(2L); q2.setType("SINGLE"); q2.setAnswer("B");
        Question q3 = new Question(); q3.setId(3L); q3.setType("SINGLE"); q3.setAnswer("C");
        Map<Long, Question> qs = Map.of(1L, q1, 2L, q2, 3L, q3);
        Map<Long, BigDecimal> scores = Map.of(
                1L, new BigDecimal("0.10"), 2L, new BigDecimal("0.20"), 3L, new BigDecimal("0.30"));
        Map<Long, String> answers = new HashMap<>();
        answers.put(1L, "A"); answers.put(2L, "B"); answers.put(3L, "C");
        var r = service.grade(qs, scores, answers);
        assertEquals(0, r.getTotal().compareTo(new BigDecimal("0.60")), "0.10+0.20+0.30 精确等于 0.60");
    }
}
