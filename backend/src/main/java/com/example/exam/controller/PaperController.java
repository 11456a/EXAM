package com.example.exam.controller;

import com.example.exam.common.Result;
import com.example.exam.dto.PaperGenerateRequest;
import com.example.exam.entity.Paper;
import com.example.exam.security.LoginUser;
import com.example.exam.service.AuthService;
import com.example.exam.service.PaperService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.List;

@Tag(name = "试卷管理", description = "手工组卷、按比例随机抽题、总分校验")
@RestController
@RequestMapping("/api/admin/papers")
@RequiredArgsConstructor
public class PaperController {
    private final PaperService paperService;
    private final AuthService authService;

    @Operation(summary = "按比例随机组卷")
    @PostMapping("/generate")
    public Result<Long> generate(@Valid @RequestBody PaperGenerateRequest req) {
        LoginUser user = authService.currentUser();
        return Result.ok(paperService.generate(req, user.getUserId()));
    }

    @Operation(summary = "手工组卷")
    @PostMapping("/manual")
    public Result<Long> manual(@RequestParam String name,
                               @RequestParam BigDecimal totalScore,
                               @RequestParam Integer durationMinutes,
                               @RequestParam List<Long> questionIds,
                               @RequestParam List<BigDecimal> scores) {
        LoginUser user = authService.currentUser();
        return Result.ok(paperService.manual(name, totalScore, durationMinutes, questionIds, scores, user.getUserId()));
    }

    @Operation(summary = "试卷列表")
    @GetMapping
    public Result<List<Paper>> list() {
        return Result.ok(paperService.list());
    }

    @Operation(summary = "删除试卷（仅管理员）")
    @PreAuthorize("hasRole('ADMIN')")
    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        paperService.deletePaper(id);
        return Result.ok();
    }
}
