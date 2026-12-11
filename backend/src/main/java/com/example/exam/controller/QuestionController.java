package com.example.exam.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.example.exam.common.PageResult;
import com.example.exam.common.Result;
import com.example.exam.dto.QuestionSaveRequest;
import com.example.exam.entity.Question;
import com.example.exam.entity.QuestionCategory;
import com.example.exam.service.QuestionService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.math.BigDecimal;
import java.util.List;

@Tag(name = "题目管理", description = "分类维护、增删改查、批量导入")
@RestController
@RequestMapping("/api/admin/questions")
@RequiredArgsConstructor
public class QuestionController {
    private final QuestionService questionService;

    @Operation(summary = "分页查询题目")
    @GetMapping
    public Result<PageResult<Question>> page(@RequestParam(required = false) Integer current,
                                             @RequestParam(required = false) Integer size,
                                             @RequestParam(required = false) String type,
                                             @RequestParam(required = false) Long categoryId,
                                             @RequestParam(required = false) String keyword) {
        IPage<Question> p = questionService.page(current, size, type, categoryId, keyword);
        return Result.ok(PageResult.of(p, q -> q));
    }

    @Operation(summary = "新增/编辑题目（重复题干拦截）")
    @PostMapping
    public Result<Void> save(@Valid @RequestBody QuestionSaveRequest req) {
        questionService.save(req);
        return Result.ok();
    }

    @Operation(summary = "修改题目分值（仅教师/管理员）")
    @PreAuthorize("hasAnyRole('ADMIN','TEACHER')")
    @PutMapping("/{id}/score")
    public Result<Void> updateScore(@PathVariable Long id, @RequestParam BigDecimal score) {
        questionService.updateScore(id, score);
        return Result.ok();
    }

    @Operation(summary = "删除题目")
    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        Question q = new Question();
        q.setId(id);
        q.setDeleted(1);
        questionService.updateById(q);
        return Result.ok();
    }

    @Operation(summary = "批量导入 CSV（1000 条 ≤30 秒）")
    @PostMapping("/import")
    public Result<Integer> importCsv(@RequestParam("file") MultipartFile file) {
        return Result.ok(questionService.importCsv(file));
    }

    @Operation(summary = "题目分类列表")
    @GetMapping("/categories")
    public Result<List<QuestionCategory>> categories() {
        return Result.ok(questionService.categories());
    }

    @Operation(summary = "新增分类")
    @PostMapping("/categories")
    public Result<Void> saveCategory(@RequestBody QuestionCategory category) {
        questionService.saveCategory(category);
        return Result.ok();
    }

    @Operation(summary = "删除分类")
    @DeleteMapping("/categories/{id}")
    public Result<Void> deleteCategory(@PathVariable Long id) {
        questionService.deleteCategory(id);
        return Result.ok();
    }
}
