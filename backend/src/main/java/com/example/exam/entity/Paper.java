package com.example.exam.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * Paper 实体（对应表 paper）
 */
@Data
@TableName("paper")
public class Paper {
    @TableId(type = IdType.AUTO)
    private Long id;

    private String name;
    private BigDecimal totalScore;
    private Integer durationMinutes;
    private Integer status;
    private Long creatorId;
    private Integer deleted;
    private LocalDateTime createdAt;
}
