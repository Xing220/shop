package com.shop.controller;

import com.shop.common.Result;
import com.shop.dto.LoginDTO;
import com.shop.dto.RegisterDTO;
import com.shop.dto.ResetPasswordDTO;
import com.shop.entity.User;
import com.shop.service.UserService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/user")
@RequiredArgsConstructor
public class UserController {

    private final UserService userService;

    /** 注册 */
    @PostMapping("/register")
    public Result<?> register(@Valid @RequestBody RegisterDTO dto) {
        userService.register(dto);
        return Result.success("注册成功");
    }

    /** 登录 */
    @PostMapping("/login")
    public Result<?> login(@Valid @RequestBody LoginDTO dto) {
        return Result.success(userService.login(dto));
    }

    /** 忘记密码 */
    @PostMapping("/reset-password")
    public Result<?> resetPassword(@Valid @RequestBody ResetPasswordDTO dto) {
        userService.resetPassword(dto);
        return Result.success("密码重置成功");
    }

    /** 获取当前用户信息 */
    @GetMapping("/info")
    public Result<?> getUserInfo(@AuthenticationPrincipal Long userId) {
        return Result.success(userService.getUserInfo(userId));
    }

    /** 更新用户信息 */
    @PutMapping("/info")
    public Result<?> updateUserInfo(@AuthenticationPrincipal Long userId,
                                    @RequestBody User user) {
        userService.updateUserInfo(userId, user);
        return Result.success("更新成功");
    }

    /** 注销账户 */
    @DeleteMapping("/account")
    public Result<?> deleteAccount(@AuthenticationPrincipal Long userId) {
        userService.deleteAccount(userId);
        return Result.success("账户已注销");
    }
}
