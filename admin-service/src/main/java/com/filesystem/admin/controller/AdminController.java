package com.filesystem.admin.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.PageDTO;
import com.filesystem.admin.entity.FileInfo;
import com.filesystem.admin.entity.User;
import com.filesystem.admin.service.AdminService;
import com.filesystem.common.result.R;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;

@Tag(name = "管理员服务", description = "用户管理、文件管理、空间分配")
@RestController
@RequestMapping("/admin")
@RequiredArgsConstructor
public class AdminController {

    private final AdminService adminService;

    // ==================== 用户管理 ====================

    @Operation(summary = "用户列表")
    @GetMapping("/users")
    public R<PageDTO<User>> listUsers(
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer size,
            @RequestParam(required = false) String keyword) {
        return R.ok(adminService.listUsers(page, size, keyword));
    }

    @Operation(summary = "分配空间大小")
    @PutMapping("/users/{userId}/space")
    public R<Void> allocateSpace(
            @PathVariable Long userId,
            @RequestParam Long spaceSize) {
        adminService.allocateSpace(userId, spaceSize);
        return R.ok();
    }

    @Operation(summary = "禁用/启用用户")
    @PutMapping("/users/{userId}/status")
    public R<Void> toggleUserStatus(
            @PathVariable Long userId,
            @RequestParam Integer status) {
        adminService.toggleUserStatus(userId, status);
        return R.ok();
    }

    @Operation(summary = "删除用户")
    @DeleteMapping("/users/{userId}")
    public R<Void> deleteUser(@PathVariable Long userId) {
        adminService.deleteUser(userId);
        return R.ok();
    }

    // ==================== 文件管理 ====================

    @Operation(summary = "所有文件列表")
    @GetMapping("/files")
    public R<PageDTO<FileInfo>> listAllFiles(
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "20") Integer size,
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) Long userId) {
        return R.ok(adminService.listAllFiles(page, size, keyword, userId));
    }

    @Operation(summary = "删除文件")
    @DeleteMapping("/files/{fileId}")
    public R<Void> deleteFile(@PathVariable Long fileId) {
        adminService.deleteFile(fileId);
        return R.ok();
    }

    @Operation(summary = "系统统计")
    @GetMapping("/stats")
    public R<AdminService.SystemStats> getStats() {
        return R.ok(adminService.getSystemStats());
    }
}
