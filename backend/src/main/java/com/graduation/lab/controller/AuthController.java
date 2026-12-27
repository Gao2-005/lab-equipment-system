package com.graduation.lab.controller;

import com.graduation.lab.common.Result;
import com.graduation.lab.dto.LoginRequest;
import com.graduation.lab.dto.LoginResponse;
import com.graduation.lab.entity.SysUser;
import com.graduation.lab.service.AuthService;
import javax.validation.Valid;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    @PostMapping("/login")
    public Result<LoginResponse> login(@Valid @RequestBody LoginRequest request) {
        return Result.ok(authService.login(request));
    }

    @GetMapping("/profile")
    public Result<SysUser> profile(Authentication authentication) {
        Long userId = (Long) authentication.getPrincipal();
        return Result.ok(authService.getById(userId));
    }
}

