package com.example.exam.dto;

import lombok.Data;

import java.util.Map;

/**
 * 交卷请求：questionId -> 考生答案
 */
@Data
public class SubmitExamRequest {
    private Long recordId;
    private Map<Long, String> answers;
}
