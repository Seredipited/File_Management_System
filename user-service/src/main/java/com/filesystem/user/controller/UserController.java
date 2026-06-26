package com.filesystem.user.controller;

import com.filesystem.common.result.R;
import com.filesystem.user.dto.UserVO;
import com.filesystem.user.service.UserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;

@Tag(name = "用户服务", description = "用户信息管理")
@RestController
@RequestMapping("/user")
@RequiredArgsConstructor
public class UserController {

    private final UserService userService;

    @Operation(summary = "获取当前用户信息")
    @GetMapping("/info")
    public R<UserVO> getUserInfo(HttpServletRequest request) {
        Long userId = Long.parseLong(request.getHeader("X-User-Id"));
        return R.ok(userService.getUserInfo(userId));
    }

    @Operation(summary = "更新头像")
    @PutMapping("/avatar")
    public R<Void> updateAvatar(@RequestParam String avatarUrl, HttpServletRequest request) {
        Long userId = Long.parseLong(request.getHeader("X-User-Id"));
        userService.updateAvatar(userId, avatarUrl);
        return R.ok();
    }

    @Operation(summary = "更新昵称")
    @PutMapping("/nickname")
    public R<Void> updateNickname(@RequestParam String nickname, HttpServletRequest request) {
        Long userId = Long.parseLong(request.getHeader("X-User-Id"));
        userService.updateNickname(userId, nickname);
        return R.ok();
    }
}
