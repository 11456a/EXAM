package com.example.exam.vo;

import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
public class RecordStatVO {
    private Long recordId;
    private Long paperId;
    private String realName;
    private LocalDateTime submitTime;
    private String status;
    private BigDecimal totalScore;

    @Data
    public static class Summary {
        private Long paperId;
        private Integer count;
        private BigDecimal avgScore;
        private BigDecimal maxScore;
        private BigDecimal minScore;
    }
}
