package com.techtalk.controller;

import com.techtalk.annotation.CurrentUser;
import com.techtalk.annotation.OperationLog;
import com.techtalk.annotation.RateLimit;
import com.techtalk.common.Result;
import com.techtalk.dto.LoginDTO;
import com.techtalk.dto.RefreshTokenDTO;
import com.techtalk.dto.RegisterDTO;
import com.techtalk.service.UserService;
import com.techtalk.vo.LoginVO;
import com.techtalk.vo.UserVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@Tag(name = "用户模块")
@SecurityRequirement(name = "Bearer")
@RestController
@RequestMapping("/api/users")
@RequiredArgsConstructor
public class UserController {

    private final UserService userService;

    @OperationLog("用户注册")
    @RateLimit(maxRequests = 3, windowSeconds = 60, message = "注册太频繁，请稍后再试")
    @Operation(summary = "用户注册")
    @PostMapping("/register")
    public Result<Void> register(@Valid @RequestBody RegisterDTO dto) {
        return userService.register(dto);
    }

    @OperationLog("用户登录")
    @RateLimit(maxRequests = 5, windowSeconds = 60, message = "登录太频繁，请稍后再试")
    @Operation(summary = "用户登录")
    @PostMapping("/login")
    public Result<LoginVO> login(@Valid @RequestBody LoginDTO dto) {
        return userService.login(dto);
    }

    @Operation(summary = "刷新Token")
    @PostMapping("/refresh")
    public Result<LoginVO> refresh(@Valid @RequestBody RefreshTokenDTO dto) {
        return userService.refreshToken(dto.getRefreshToken());
    }

    @Operation(summary = "获取当前用户信息")
    @GetMapping("/me")
    public Result<UserVO> me(@Parameter(hidden = true) @CurrentUser Long userId) {
        return Result.success(userService.getUserById(userId));
    }
}
