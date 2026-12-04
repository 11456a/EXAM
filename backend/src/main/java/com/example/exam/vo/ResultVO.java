package com.example.exam.vo;

import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Data
public class ResultVO {
    private Long recordId;
    private String realName;
    private String paperName;
    private LocalDateTime submitTime;
    private BigDecimal objectiveScore;
    private BigDecimal subjectiveScore;
    private BigDecimal totalScore;
    private List<Detail> details;

    @Data
    public static class Detail {
        private Long questionId;
        private String stem;
        private String userAnswer;
        private String correctAnswer;
        private BigDecimal score;
        private Boolean correct;
    }
}
