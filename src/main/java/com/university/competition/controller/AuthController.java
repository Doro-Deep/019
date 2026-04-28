package com.university.competition.controller;

import com.university.competition.common.Result;
import com.university.competition.entity.User;
import com.university.competition.service.UserService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiParam;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 认证控制器
 * 处理用户登录、注册、获取用户信息等认证相关操作
 *
 * @author competition-system
 * @version 1.0.0
 */
@Slf4j
@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
@Api(tags = "认证管理")
public class AuthController {

    private final UserService userService;

    /**
     * 用户登录
     * @param username 用户名
     * @param password 密码
     * @return 登录结果
     */
    @PostMapping("/login")
    @ApiOperation("用户登录")
    public Result<Map<String, Object>> login(
            @ApiParam(value = "用户名", required = true) @RequestParam String username,
            @ApiParam(value = "密码", required = true) @RequestParam String password) {

        log.info("用户登录请求: username={}", username);

        User user = userService.login(username, password);

        // 构建返回数据
        Map<String, Object> result = new HashMap<>();
        result.put("id", user.getId());
        result.put("username", user.getUsername());
        result.put("realName", user.getRealName());
        result.put("role", user.getRole());
        result.put("avatar", user.getAvatar());
        result.put("department", user.getDepartment());

        return Result.success("登录成功", result);
    }

    /**
     * 用户注册
     * @param user 用户信息
     * @return 注册结果
     */
    @PostMapping("/register")
    @ApiOperation("用户注册")
    public Result<Boolean> register(@RequestBody User user) {
        log.info("用户注册请求: username={}, role={}", user.getUsername(), user.getRole());

        boolean success = userService.register(user);
        return Result.success("注册成功", success);
    }

    /**
     * 获取当前登录用户信息
     * @return 用户信息
     */
    @GetMapping("/info")
    @ApiOperation("获取当前用户信息")
    public Result<Map<String, Object>> getCurrentUser() {
        // 从SecurityContext获取当前认证信息
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null || !authentication.isAuthenticated()) {
            return Result.unauthorized("未登录");
        }

        String username = authentication.getName();
        User user = userService.getByUsername(username);

        if (user == null) {
            return Result.unauthorized("用户不存在");
        }

        // 构建返回数据
        Map<String, Object> result = new HashMap<>();
        result.put("id", user.getId());
        result.put("username", user.getUsername());
        result.put("realName", user.getRealName());
        result.put("role", user.getRole());
        result.put("avatar", user.getAvatar());
        result.put("department", user.getDepartment());
        result.put("major", user.getMajor());
        result.put("grade", user.getGrade());
        result.put("studentId", user.getStudentId());
        result.put("phone", user.getPhone());
        result.put("email", user.getEmail());

        return Result.success(result);
    }

    /**
     * 修改密码
     * @param oldPassword 旧密码
     * @param newPassword 新密码
     * @return 修改结果
     */
    @PostMapping("/change-password")
    @ApiOperation("修改密码")
    public Result<Boolean> changePassword(
            @ApiParam(value = "旧密码", required = true) @RequestParam String oldPassword,
            @ApiParam(value = "新密码", required = true) @RequestParam String newPassword) {

        // 获取当前用户
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String username = authentication.getName();
        User user = userService.getByUsername(username);

        if (user == null) {
            return Result.unauthorized("用户不存在");
        }

        boolean success = userService.changePassword(user.getId(), oldPassword, newPassword);
        return Result.success("密码修改成功", success);
    }

    /**
     * 获取评委列表（公开接口，用于分配评委）
     * @return 评委列表
     */
    @GetMapping("/judges")
    @ApiOperation("获取评委列表")
    public Result<List<User>> getJudgeList() {
        List<User> judges = userService.getJudgeList();
        return Result.success(judges);
    }
}
