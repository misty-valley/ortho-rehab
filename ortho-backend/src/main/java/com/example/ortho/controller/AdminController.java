package com.example.ortho.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.example.ortho.common.R;
import com.example.ortho.entity.OperateLog;
import com.example.ortho.service.AdminService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/** 管理员：用户管理与日志审计（SecurityConfig 限制仅 ADMIN） */
@RestController
@RequestMapping("/api/admin")
@RequiredArgsConstructor
public class AdminController {

    private final AdminService adminService;

    @GetMapping("/users")
    public R<Page<AdminService.UserVO>> users(
            @RequestParam(defaultValue = "1") long page,
            @RequestParam(defaultValue = "10") long size,
            @RequestParam(required = false) String keyword) {
        return R.ok(adminService.pageUsers(page, size, keyword));
    }

    @PostMapping("/users/{id}/status")
    public R<Void> setStatus(@PathVariable Long id, @RequestParam Integer status) {
        adminService.setUserStatus(id, status);
        return R.ok();
    }

    @GetMapping("/logs")
    public R<Page<OperateLog>> logs(
            @RequestParam(defaultValue = "1") long page,
            @RequestParam(defaultValue = "10") long size) {
        return R.ok(adminService.pageLogs(page, size));
    }
}
