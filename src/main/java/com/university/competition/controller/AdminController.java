package com.university.competition.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.university.competition.common.PageResult;
import com.university.competition.common.Result;
import com.university.competition.entity.User;
import com.university.competition.service.UserService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiParam;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 管理员控制器
 * 处理管理员专属操作，包括用户管理、系统配置等
 *
 * @author competition-system
 * @version 1.0.0
 */
@Slf4j
@RestController
@RequestMapping("/api/admin")
@RequiredArgsConstructor
@Api(tags = "管理员管理")
public class AdminController {

    private final UserService userService;

    /**
     * 分页查询用户列表
     * @param pageNum 页码
     * @param pageSize 每页大小
     * @param role 角色筛选
     * @param keyword 关键词搜索
     * @return 用户分页列表
     */
    @GetMapping("/users")
    @ApiOperation("分页查询用户列表")
    public Result<PageResult<User>> getUserList(
            @ApiParam(value = "页码", defaultValue = "1") @RequestParam(defaultValue = "1") Integer pageNum,
            @ApiParam(value = "每页大小", defaultValue = "10") @RequestParam(defaultValue = "10") Integer pageSize,
            @ApiParam(value = "角色筛选") @RequestParam(required = false) String role,
            @ApiParam(value = "关键词搜索") @RequestParam(required = false) String keyword) {

        LambdaQueryWrapper<User> wrapper = new LambdaQueryWrapper<>();

        // 角色筛选
        if (role != null && !role.isEmpty()) {
            wrapper.eq(User::getRole, role);
        }

        // 关键词搜索（用户名、真实姓名、学号）
        if (keyword != null && !keyword.isEmpty()) {
            wrapper.and(w -> w
                    .like(User::getUsername, keyword)
                    .or().like(User::getRealName, keyword)
                    .or().like(User::getStudentId, keyword)
            );
        }

        // 按创建时间倒序排列
        wrapper.orderByDesc(User::getCreateTime);

        // 分页查询
        Page<User> page = new Page<>(pageNum, pageSize);
        Page<User> result = userService.page(page, wrapper);

        PageResult<User> pageResult = PageResult.build(
                (int) result.getCurrent(),
                (int) result.getSize(),
                result.getTotal(),
                result.getRecords()
        );

        return Result.success(pageResult);
    }

    /**
     * 根据ID获取用户详情
     * @param userId 用户ID
     * @return 用户信息
     */
    @GetMapping("/users/{userId}")
    @ApiOperation("获取用户详情")
    public Result<User> getUserById(@ApiParam(value = "用户ID", required = true) @PathVariable Long userId) {
        User user = userService.getById(userId);
        if (user == null) {
            return Result.error("用户不存在");
        }
        // 不返回密码
        user.setPassword(null);
        return Result.success(user);
    }

    /**
     * 创建用户
     * @param user 用户信息
     * @return 创建结果
     */
    @PostMapping("/users")
    @ApiOperation("创建用户")
    public Result<Boolean> createUser(@RequestBody User user) {
        log.info("管理员创建用户: username={}, role={}", user.getUsername(), user.getRole());

        boolean success = userService.register(user);
        return Result.success("创建成功", success);
    }

    /**
     * 更新用户信息
     * @param userId 用户ID
     * @param user 用户信息
     * @return 更新结果
     */
    @PutMapping("/users/{userId}")
    @ApiOperation("更新用户信息")
    public Result<Boolean> updateUser(
            @ApiParam(value = "用户ID", required = true) @PathVariable Long userId,
            @RequestBody User user) {

        user.setId(userId);
        boolean success = userService.updateUser(user);
        return Result.success("更新成功", success);
    }

    /**
     * 删除用户
     * @param userId 用户ID
     * @return 删除结果
     */
    @DeleteMapping("/users/{userId}")
    @ApiOperation("删除用户")
    public Result<Boolean> deleteUser(@ApiParam(value = "用户ID", required = true) @PathVariable Long userId) {
        log.info("管理员删除用户: userId={}", userId);

        boolean success = userService.deleteUser(userId);
        return Result.success("删除成功", success);
    }

    /**
     * 批量删除用户
     * @param userIds 用户ID列表
     * @return 删除结果
     */
    @DeleteMapping("/users/batch")
    @ApiOperation("批量删除用户")
    public Result<Boolean> deleteUsers(@RequestBody List<Long> userIds) {
        log.info("管理员批量删除用户: userIds={}", userIds);

        boolean success = userService.removeByIds(userIds);
        return Result.success("批量删除成功", success);
    }

    /**
     * 重置用户密码
     * @param userId 用户ID
     * @return 新密码
     */
    @PostMapping("/users/{userId}/reset-password")
    @ApiOperation("重置用户密码")
    public Result<String> resetPassword(@ApiParam(value = "用户ID", required = true) @PathVariable Long userId) {
        log.info("管理员重置用户密码: userId={}", userId);

        String newPassword = userService.resetPassword(userId);
        return Result.success("密码已重置", newPassword);
    }

    /**
     * 启用/禁用用户
     * @param userId 用户ID
     * @param status 状态（1-启用，0-禁用）
     * @return 操作结果
     */
    @PutMapping("/users/{userId}/status")
    @ApiOperation("启用/禁用用户")
    public Result<Boolean> toggleUserStatus(
            @ApiParam(value = "用户ID", required = true) @PathVariable Long userId,
            @ApiParam(value = "状态（1-启用，0-禁用）", required = true) @RequestParam Integer status) {

        log.info("管理员更新用户状态: userId={}, status={}", userId, status);

        boolean success = userService.toggleStatus(userId, status);
        return Result.success(status == 1 ? "已启用" : "已禁用", success);
    }

    /**
     * 根据角色获取用户列表
     * @param role 角色
     * @return 用户列表
     */
    @GetMapping("/users/role/{role}")
    @ApiOperation("根据角色获取用户列表")
    public Result<List<User>> getUsersByRole(@ApiParam(value = "角色", required = true) @PathVariable String role) {
        List<User> users = userService.getByRole(role);
        return Result.success(users);
    }
}
