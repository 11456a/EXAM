package com.example.exam.controller;

import com.example.exam.common.Result;
import com.example.exam.dto.SubmitExamRequest;
import com.example.exam.security.LoginUser;
import com.example.exam.service.AuthService;
import com.example.exam.service.ExamService;
import com.example.exam.vo.ExamPaperVO;
import com.example.exam.vo.ResultVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@Tag(name = "考试与作答", description = "开始考试、限时提交、自动判卷、成绩查询")
@RestController
@RequestMapping("/api/exam")
@RequiredArgsConstructor
public class ExamController {
    private final ExamService examService;
    private final AuthService authService;

    @Operation(summary = "开始考试")
    @PostMapping("/start/{paperId}")
    public Result<ExamPaperVO> start(@PathVariable Long paperId) {
        LoginUser user = authService.currentUser();
        return Result.ok(examService.start(paperId, user));
    }

    @Operation(summary = "交卷（自动判卷）")
    @PostMapping("/submit")
    public Result<ResultVO> submit(@RequestBody SubmitExamRequest req) {
        LoginUser user = authService.currentUser();
        return Result.ok(examService.submit(req.getRecordId(), req.getAnswers(), user));
    }

    @Operation(summary = "查询成绩")
    @GetMapping("/result/{recordId}")
    public Result<ResultVO> result(@PathVariable Long recordId) {
        LoginUser user = authService.currentUser();
        return Result.ok(examService.result(recordId, user));
    }
}
