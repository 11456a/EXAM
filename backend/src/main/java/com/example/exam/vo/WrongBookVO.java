package com.example.exam.vo;

import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

/**
 * 错题本视图对象：按题目聚合，展示题型、错误次数与最近错误时间
 */
@Data
public class WrongBookVO {
    private Long questionId;
    private String stem;
    /** 题型编码：SINGLE / MULTI / JUDGE / SUBJECTIVE */
    private String type;
    /** 题型名称：单选题 / 多选题 / 判断题 / 主观题 */
    private String typeName;
    private String categoryName;
    private List<String> options;
    private String userAnswer;
    private String correctAnswer;
    private String analysis;
    /** 本次得分（错题通常为 0） */
    private BigDecimal score;
    /** 该题满分 */
    private BigDecimal fullScore;
    /** 累计做错次数 */
    private Integer wrongCount;
    /** 最近一次做错时间 */
    private LocalDateTime lastWrongTime;
    /** 最近一次做错的试卷 */
    private String paperName;

    /** 题型编码转中文名称 */
    public static String typeName(String type) {
        if (type == null) return "未知题型";
        switch (type) {
            case "SINGLE": return "单选题";
            case "MULTI": return "多选题";
            case "JUDGE": return "判断题";
            case "SUBJECTIVE": return "主观题";
            default: return type;
        }
    }

    /** 题型分布统计 */
    @Data
    public static class TypeStat {
        private String type;
        private String typeName;
        private Integer count;
    }
}
