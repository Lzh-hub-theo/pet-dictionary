package com.theo.cn.petdictionary.controller;

import com.theo.cn.petdictionary.common.Result;
import com.theo.cn.petdictionary.model.dto.UserLoginRequest;
import com.theo.cn.petdictionary.model.dto.UserRegisterRequest;
import com.theo.cn.petdictionary.model.entity.User;
import com.theo.cn.petdictionary.service.UserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@Tag(name = "用户管理", description = "用户注册、登录与信息查询")
@RestController
@RequestMapping("/users")
@RequiredArgsConstructor
public class UserController {

    private final UserService userService;

    @Operation(summary = "用户注册", description = "注册新用户，默认角色为普通用户")
    @PostMapping("/register")
    public Result<User> register(@Valid @RequestBody UserRegisterRequest request) {
        return Result.success(userService.register(request));
    }

    @Operation(summary = "用户登录", description = "用户名密码登录，返回用户信息，登录成功后将userId存入session")
    @PostMapping("/login")
    public Result<User> login(@Valid @RequestBody UserLoginRequest request, HttpServletRequest httpServletRequest) {
        User user = userService.login(request, httpServletRequest);
        return Result.success(user);
    }

    @Operation(summary = "用户登出", description = "退出登录，清除session")
    @PostMapping("/logout")
    public Result<Void> logout(HttpSession session) {
        session.invalidate();
        return Result.success();
    }

    @Operation(summary = "查询用户信息", description = "根据用户ID查询用户详情")
    @GetMapping("/{id}")
    public Result<User> getUserById(
            @Parameter(description = "用户ID", required = true) @PathVariable Long id) {
        return Result.success(userService.getUserById(id));
    }
}
