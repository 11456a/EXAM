package com.example.exam.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.math.BigDecimal;
import java.util.List;

@Data
public class QuestionSaveRequest {
    private Long id;
    @NotNull(message = "分类不能为空")
    private Long categoryId;
    @NotBlank(message = "题型不能为空")
    private String type; // SINGLE/MULTI/JUDGE/SUBJECTIVE
    @NotBlank(message = "题干不能为空")
    private String stem;
    private List<String> options;
    @NotBlank(message = "答案不能为空")
    private String answer;
    private String analysis;
    private BigDecimal score;
    private Integer difficulty;
}
