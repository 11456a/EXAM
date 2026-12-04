package com.example.exam.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.example.exam.common.Result;
import com.example.exam.service.RecordStatService;
import com.example.exam.vo.RecordStatVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Tag(name = "记录统计", description = "按考试聚合、分页查询、导出")
@RestController
@RequestMapping("/api/admin/records")
@RequiredArgsConstructor
public class RecordStatController {
    private final RecordStatService statService;

    @Operation(summary = "分页查询考试记录")
    @GetMapping
    public Result<Page<RecordStatVO>> page(@RequestParam(required = false) Long paperId,
                                           @RequestParam(required = false) Integer current,
                                           @RequestParam(required = false) Integer size) {
        return Result.ok(statService.page(paperId, current, size));
    }

    @Operation(summary = "按考试聚合统计")
    @GetMapping("/summary")
    public Result<List<RecordStatVO.Summary>> summary(@RequestParam(required = false) Long paperId) {
        return Result.ok(statService.summary(paperId));
    }
}
