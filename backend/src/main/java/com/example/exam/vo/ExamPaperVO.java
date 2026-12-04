package com.example.exam.vo;

import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

/**
 * 考试试卷视图（不含答案，供考生作答）
 */
@Data
public class ExamPaperVO {
    private Long recordId;
    private Long paperId;
    private String paperName;
    private Integer durationMinutes;
    private LocalDateTime startTime;
    private LocalDateTime endTime;
    private BigDecimal totalScore;
    private List<QuestionVO> questions;

    @Data
    public static class QuestionVO {
        private Long questionId;
        private String type;
        private String stem;
        private List<String> options;
        private BigDecimal score;
    }
}
