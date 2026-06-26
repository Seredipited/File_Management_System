package com.filesystem.auth.controller;

import com.filesystem.auth.dto.LoginDTO;
import com.filesystem.auth.dto.LoginResultVO;
import com.filesystem.auth.dto.RegisterDTO;
import com.filesystem.auth.service.AuthService;
import com.filesystem.common.result.R;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;

@Tag(name = "认证服务", description = "用户注册、登录、第三方登录")
@RestController
@RequestMapping("/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthService authService;

    @Operation(summary = "用户注册")
    @PostMapping("/register")
    public R<LoginResultVO> register(@Valid @RequestBody RegisterDTO dto) {
        return R.ok(authService.register(dto));
    }

    @Operation(summary = "用户登录")
    @PostMapping("/login")
    public R<LoginResultVO> login(@Valid @RequestBody LoginDTO dto) {
        return R.ok(authService.login(dto));
    }

    @Operation(summary = "第三方登录")
    @PostMapping("/third-party")
    public R<LoginResultVO> thirdPartyLogin(
            @RequestParam String type,
            @RequestParam String openId,
            @RequestParam(required = false) String nickname,
            @RequestParam(required = false) String avatar) {
        return R.ok(authService.thirdPartyLogin(type, openId, nickname, avatar));
    }
}
