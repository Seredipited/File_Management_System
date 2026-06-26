package com.filesystem.user.service;

import com.filesystem.common.exception.BusinessException;
import com.filesystem.common.result.ResultCode;
import com.filesystem.user.dto.UserVO;
import com.filesystem.user.entity.User;
import com.filesystem.user.mapper.UserMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class UserService {

    private final UserMapper userMapper;

    /**
     * 获取用户信息
     */
    public UserVO getUserInfo(Long userId) {
        User user = userMapper.selectById(userId);
        if (user == null) {
            throw new BusinessException(ResultCode.USER_NOT_FOUND);
        }
        return UserVO.fromEntity(user);
    }

    /**
     * 更新用户头像
     */
    public void updateAvatar(Long userId, String avatarUrl) {
        User user = userMapper.selectById(userId);
        if (user == null) {
            throw new BusinessException(ResultCode.USER_NOT_FOUND);
        }
        user.setAvatar(avatarUrl);
        userMapper.updateById(user);
    }

    /**
     * 更新用户昵称
     */
    public void updateNickname(Long userId, String nickname) {
        User user = userMapper.selectById(userId);
        if (user == null) {
            throw new BusinessException(ResultCode.USER_NOT_FOUND);
        }
        user.setNickname(nickname);
        userMapper.updateById(user);
    }
}
