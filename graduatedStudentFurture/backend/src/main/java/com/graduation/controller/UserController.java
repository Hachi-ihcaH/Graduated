package com.graduation.controller;

import com.graduation.dto.UserMeDto;
import com.graduation.security.CurrentUser;
import com.graduation.service.UserService;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/user")
public class UserController {

    private final UserService userService;

    public UserController(UserService userService) {
        this.userService = userService;
    }

    @GetMapping("/me")
    public UserMeDto getMe(@AuthenticationPrincipal CurrentUser user) {
        if (user == null || user.getUserId() == null) throw new RuntimeException("未登录");
        return userService.getMe(user.getUserId(), user.getRole());
    }

    @PutMapping("/me")
    public UserMeDto updateMe(@AuthenticationPrincipal CurrentUser user, @RequestBody UserMeDto body) {
        if (user == null || user.getUserId() == null) throw new RuntimeException("未登录");
        return userService.updateMe(user.getUserId(), user.getRole(), body);
    }

    @PatchMapping("/me/password")
    public void updateMyPassword(@AuthenticationPrincipal CurrentUser user, @RequestBody Map<String, String> body) {
        if (user == null || user.getUserId() == null) throw new RuntimeException("未登录");
        if (body == null) throw new RuntimeException("请求体不能为空");
        String oldUsername = body.get("oldUsername");
        String oldPassword = body.get("oldPassword");
        String newUsername = body.get("newUsername");
        String newPassword = body.get("newPassword");
        if (oldUsername == null || oldPassword == null || newPassword == null) {
            throw new RuntimeException("请填写当前账号、当前密码和新密码");
        }
        userService.updateAccountAndPassword(
                user.getUserId(),
                oldUsername,
                oldPassword,
                newUsername,
                newPassword
        );
    }
}
