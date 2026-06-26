package com.filesystem.auth.service;

import com.filesystem.auth.dto.LoginDTO;
import com.filesystem.auth.dto.LoginResultVO;
import com.filesystem.auth.dto.RegisterDTO;
import com.filesystem.auth.entity.User;
import com.filesystem.auth.mapper.UserMapper;
import com.filesystem.common.exception.BusinessException;
import com.filesystem.common.result.ResultCode;
import com.filesystem.common.utils.JwtUtils;
import cn.hutool.crypto.SecureUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

@Slf4j
@Service
@RequiredArgsConstructor
public class AuthService {

    private final UserMapper userMapper;

    /** 默认空间5GB */
    private static final long DEFAULT_TOTAL_SPACE = 5L * 1024 * 1024 * 1024;

    /**
     * 用户注册
     */
    public LoginResultVO register(RegisterDTO dto) {
        // 检查用户名是否存在
        Long count = userMapper.selectCount(new LambdaQueryWrapper<User>()
                .eq(User::getUsername, dto.getUsername()));
        if (count > 0) {
            throw new BusinessException(ResultCode.USER_EXIST);
        }

        User user = new User();
        user.setUsername(dto.getUsername());
        user.setPassword(SecureUtil.md5(dto.getPassword()));
        user.setNickname(dto.getNickname() != null ? dto.getNickname() : dto.getUsername());
        user.setEmail(dto.getEmail());
        user.setRole("USER");
        user.setStatus(1);
        user.setTotalSpace(DEFAULT_TOTAL_SPACE);
        user.setUsedSpace(0L);

        userMapper.insert(user);

        String token = JwtUtils.generateToken(user.getId(), user.getUsername(), user.getRole());

        return LoginResultVO.builder()
                .userId(user.getId())
                .username(user.getUsername())
                .nickname(user.getNickname())
                .role(user.getRole())
                .token(token)
                .totalSpace(user.getTotalSpace())
                .usedSpace(user.getUsedSpace())
                .build();
    }

    /**
     * 用户登录
     */
    public LoginResultVO login(LoginDTO dto) {
        User user = userMapper.selectOne(new LambdaQueryWrapper<User>()
                .eq(User::getUsername, dto.getUsername()));

        if (user == null) {
            throw new BusinessException(ResultCode.USER_NOT_FOUND);
        }
        if (user.getStatus() == 0) {
            throw new BusinessException("账号已被禁用");
        }
        if (!SecureUtil.md5(dto.getPassword()).equals(user.getPassword())) {
            throw new BusinessException(ResultCode.PASSWORD_ERROR);
        }

        String token = JwtUtils.generateToken(user.getId(), user.getUsername(), user.getRole());

        return LoginResultVO.builder()
                .userId(user.getId())
                .username(user.getUsername())
                .nickname(user.getNickname())
                .avatar(user.getAvatar())
                .role(user.getRole())
                .token(token)
                .totalSpace(user.getTotalSpace())
                .usedSpace(user.getUsedSpace())
                .build();
    }

    /**
     * 第三方登录（简化模拟）
     */
    public LoginResultVO thirdPartyLogin(String type, String openId, String nickname, String avatar) {
        User user = userMapper.selectOne(new LambdaQueryWrapper<User>()
                .eq(User::getThirdPartyType, type)
                .eq(User::getThirdPartyOpenId, openId));

        if (user == null) {
            // 首次登录，自动注册
            user = new User();
            user.setUsername(type + "_" + openId.substring(0, 8));
            user.setPassword(SecureUtil.md5(openId));
            user.setNickname(nickname != null ? nickname : user.getUsername());
            user.setAvatar(avatar);
            user.setRole("USER");
            user.setStatus(1);
            user.setTotalSpace(DEFAULT_TOTAL_SPACE);
            user.setUsedSpace(0L);
            user.setThirdPartyType(type);
            user.setThirdPartyOpenId(openId);
            userMapper.insert(user);
        }

        String token = JwtUtils.generateToken(user.getId(), user.getUsername(), user.getRole());

        return LoginResultVO.builder()
                .userId(user.getId())
                .username(user.getUsername())
                .nickname(user.getNickname())
                .avatar(user.getAvatar())
                .role(user.getRole())
                .token(token)
                .totalSpace(user.getTotalSpace())
                .usedSpace(user.getUsedSpace())
                .build();
    }
}
