package com.filesystem.admin.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.plugins.pagination.PageDTO;
import com.filesystem.admin.entity.FileInfo;
import com.filesystem.admin.entity.User;
import com.filesystem.admin.mapper.AdminFileMapper;
import com.filesystem.admin.mapper.AdminUserMapper;
import com.filesystem.common.exception.BusinessException;
import com.filesystem.common.result.ResultCode;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class AdminService {

    private final AdminUserMapper userMapper;
    private final AdminFileMapper fileMapper;

    // ==================== 用户管理 ====================

    /**
     * 用户列表（分页）
     */
    public PageDTO<User> listUsers(Integer page, Integer size, String keyword) {
        Page<User> pageParam = new Page<>(page, size);
        LambdaQueryWrapper<User> wrapper = new LambdaQueryWrapper<>();
        if (keyword != null && !keyword.isEmpty()) {
            wrapper.like(User::getUsername, keyword)
                    .or().like(User::getNickname, keyword)
                    .or().like(User::getEmail, keyword);
        }
        wrapper.orderByDesc(User::getCreateTime);
        Page<User> result = userMapper.selectPage(pageParam, wrapper);
        PageDTO<User> dto = new PageDTO<>();
        dto.setRecords(result.getRecords());
        dto.setTotal(result.getTotal());
        dto.setCurrent(result.getCurrent());
        dto.setSize(result.getSize());
        return dto;
    }

    /**
     * 给用户分配空间大小
     */
    public void allocateSpace(Long userId, Long spaceSize) {
        User user = userMapper.selectById(userId);
        if (user == null) {
            throw new BusinessException(ResultCode.USER_NOT_FOUND);
        }
        user.setTotalSpace(spaceSize);
        userMapper.updateById(user);
    }

    /**
     * 禁用/启用用户
     */
    public void toggleUserStatus(Long userId, Integer status) {
        User user = userMapper.selectById(userId);
        if (user == null) {
            throw new BusinessException(ResultCode.USER_NOT_FOUND);
        }
        user.setStatus(status);
        userMapper.updateById(user);
    }

    /**
     * 删除用户
     */
    public void deleteUser(Long userId) {
        User user = userMapper.selectById(userId);
        if (user == null) {
            throw new BusinessException(ResultCode.USER_NOT_FOUND);
        }
        if ("ADMIN".equals(user.getRole())) {
            throw new BusinessException("不能删除管理员账号");
        }
        userMapper.deleteById(userId);
    }

    // ==================== 文件管理 ====================

    /**
     * 所有文件列表（分页）
     */
    public PageDTO<FileInfo> listAllFiles(Integer page, Integer size, String keyword, Long userId) {
        Page<FileInfo> pageParam = new Page<>(page, size);
        LambdaQueryWrapper<FileInfo> wrapper = new LambdaQueryWrapper<>();
        if (keyword != null && !keyword.isEmpty()) {
            wrapper.like(FileInfo::getFileName, keyword);
        }
        if (userId != null) {
            wrapper.eq(FileInfo::getUserId, userId);
        }
        wrapper.eq(FileInfo::getFileType, "file")
                .orderByDesc(FileInfo::getCreateTime);
        Page<FileInfo> result = fileMapper.selectPage(pageParam, wrapper);
        PageDTO<FileInfo> dto = new PageDTO<>();
        dto.setRecords(result.getRecords());
        dto.setTotal(result.getTotal());
        dto.setCurrent(result.getCurrent());
        dto.setSize(result.getSize());
        return dto;
    }

    /**
     * 管理员删除文件
     */
    public void deleteFile(Long fileId) {
        FileInfo file = fileMapper.selectById(fileId);
        if (file == null) {
            throw new BusinessException(ResultCode.FILE_NOT_FOUND);
        }
        fileMapper.deleteById(fileId);
    }

    /**
     * 获取系统统计信息
     */
    public SystemStats getSystemStats() {
        Long userCount = userMapper.selectCount(null);
        Long fileCount = fileMapper.selectCount(null);
        Long activeUserCount = userMapper.selectCount(
                new LambdaQueryWrapper<User>().eq(User::getStatus, 1));
        SystemStats stats = new SystemStats();
        stats.setTotalUsers(userCount);
        stats.setTotalFiles(fileCount);
        stats.setActiveUsers(activeUserCount);
        return stats;
    }

    public static class SystemStats {
        private Long totalUsers;
        private Long totalFiles;
        private Long activeUsers;

        public Long getTotalUsers() { return totalUsers; }
        public void setTotalUsers(Long totalUsers) { this.totalUsers = totalUsers; }
        public Long getTotalFiles() { return totalFiles; }
        public void setTotalFiles(Long totalFiles) { this.totalFiles = totalFiles; }
        public Long getActiveUsers() { return activeUsers; }
        public void setActiveUsers(Long activeUsers) { this.activeUsers = activeUsers; }
    }
}
