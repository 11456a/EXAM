package com.example.exam.controller;

import com.example.exam.common.Result;
import com.example.exam.security.LoginUser;
import com.example.exam.service.AuthService;
import com.example.exam.service.WrongBookService;
import com.example.exam.vo.WrongBookVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * 错题本：学生查看自己的错题，教师/管理员查看全部错题
 */
@Tag(name = "错题本", description = "按题型统计与查看错题")
@RestController
@RequestMapping("/api/wrong-book")
@RequiredArgsConstructor
public class WrongBookController {

    private final WrongBookService wrongBookService;
    private final AuthService authService;

    @Operation(summary = "错题列表（可按题型、关键字筛选）")
    @GetMapping
    public Result<List<WrongBookVO>> list(@RequestParam(required = false) String type,
                                          @RequestParam(required = false) String keyword) {
        LoginUser user = authService.currentUser();
        return Result.ok(wrongBookService.list(user, type, keyword));
    }

    @Operation(summary = "题型分布统计")
    @GetMapping("/types")
    public Result<List<WrongBookVO.TypeStat>> types() {
        LoginUser user = authService.currentUser();
        return Result.ok(wrongBookService.typeStats(user));
    }
}
