package com.example.exam.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.example.exam.common.Result;
import com.example.exam.entity.SysUser;
import com.example.exam.mapper.SysUserMapper;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Tag(name = "用户与权限", description = "用户管理、角色区分")
@RestController
@RequestMapping("/api/admin/users")
@RequiredArgsConstructor
public class UserController {
    private final SysUserMapper userMapper;
    private final PasswordEncoder passwordEncoder;

    @Operation(summary = "用户列表")
    @GetMapping
    public Result<List<SysUser>> list() {
        return Result.ok(userMapper.selectList(new LambdaQueryWrapper<SysUser>()
                .eq(SysUser::getDeleted, 0)
                .select(SysUser::getId, SysUser::getUsername, SysUser::getRealName,
                        SysUser::getRole, SysUser::getStatus, SysUser::getCreatedAt)));
    }

    @Operation(summary = "新增用户")
    @PostMapping
    public Result<Void> add(@RequestBody SysUser user) {
        user.setPasswordHash(passwordEncoder.encode(user.getPasswordHash() == null ? "123456" : user.getPasswordHash()));
        user.setDeleted(0);
        userMapper.insert(user);
        return Result.ok();
    }

    @Operation(summary = "停用/启用用户")
    @PutMapping("/{id}/status")
    public Result<Void> status(@PathVariable Long id, @RequestParam Integer status) {
        SysUser u = new SysUser();
        u.setId(id);
        u.setStatus(status);
        userMapper.updateById(u);
        return Result.ok();
    }
}
