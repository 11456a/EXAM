package com.example.exam.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * AnswerRecord 实体（对应表 answer_record）
 */
@Data
@TableName("answer_record")
public class AnswerRecord {
    @TableId(type = IdType.AUTO)
    private Long id;

    private Long recordId;
    private Long questionId;
    private String userAnswer;
    private String correctAnswer;
    private BigDecimal score;
    private Integer isCorrect;
}
