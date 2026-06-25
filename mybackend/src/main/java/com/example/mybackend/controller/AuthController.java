package com.example.mybackend.controller;

import com.example.mybackend.common.Result;
import com.example.mybackend.controller.AuthController.LoginRequest;
import com.example.mybackend.controller.AuthController.RegisterRequest;
import com.example.mybackend.service.LostFoundItemService;
import com.example.mybackend.service.SysUserService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@Slf4j
@RestController
@RequestMapping("/api/auth")
@Validated
public class AuthController {

    private final SysUserService sysUserService;
    private final LostFoundItemService lostFoundItemService;

    public AuthController(SysUserService sysUserService, LostFoundItemService lostFoundItemService) {
        this.sysUserService = sysUserService;
        this.lostFoundItemService = lostFoundItemService;
    }

    public record LoginRequest(String username, String password) {}

    public record RegisterRequest(String username, String realName, String password, String phone) {}

    public record LoginResponse(String token, Object user) {}

    @PostMapping("/login")
    public Result<LoginResponse> login(@RequestBody LoginRequest request) {
        log.info("=== 收到登录请求 === username: {}", request.username());
        log.info("请求体: {}", request);
        LoginResponse loginResponse = sysUserService.login(request);
        log.info("=== 登录成功 === token: {}", loginResponse.token());
        lostFoundItemService.expireBefore(java.time.LocalDateTime.now().minusDays(30));
        return Result.ok(loginResponse);
    }

    @PostMapping("/register")
    public Result<Void> register(@RequestBody RegisterRequest request) {
        log.info("=== 收到注册请求 === username: {}", request.username());
        sysUserService.register(request);
        log.info("=== 注册成功 ===");
        return Result.ok();
    }
}
