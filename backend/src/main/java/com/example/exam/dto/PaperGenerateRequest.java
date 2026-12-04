package com.example.exam.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.math.BigDecimal;
import java.util.List;

/**
 * 按比例随机组卷请求
 */
@Data
public class PaperGenerateRequest {
    @NotBlank(message = "试卷名称不能为空")
    private String name;
    @NotNull(message = "设定总分不能为空")
    private BigDecimal totalScore;
    @NotNull(message = "考试时长不能为空")
    private Integer durationMinutes;
    /** 各题型的抽题规则列表 */
    @NotNull(message = "组卷规则不能为空")
    private List<Rule> rules;

    @Data
    public static class Rule {
        private String type;      // 题型
        private Long categoryId;  // 分类（可选）
        private Integer count;    // 抽题数量
        private BigDecimal score; // 每题分值
    }
}
