package com.university.competition.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.university.competition.entity.User;

import java.util.List;

/**
 * 用户服务接口
 *
 * @author competition-system
 * @version 1.0.0
 */
public interface UserService extends IService<User> {

    /**
     * 根据用户名查询用户
     * @param username 用户名
     * @return 用户对象
     */
    User getByUsername(String username);

    /**
     * 根据角色查询用户列表
     * @param role 角色
     * @return 用户列表
     */
    List<User> getByRole(String role);

    /**
     * 获取评委列表
     * @return 评委列表
     */
    List<User> getJudgeList();

    /**
     * 登录
     * @param username 用户名
     * @param password 密码
     * @return 用户对象
     */
    User login(String username, String password);

    /**
     * 注册用户
     * @param user 用户信息
     * @return 是否成功
     */
    boolean register(User user);

    /**
     * 修改密码
     * @param userId 用户ID
     * @param oldPassword 旧密码
     * @param newPassword 新密码
     * @return 是否成功
     */
    boolean changePassword(Long userId, String oldPassword, String newPassword);

    /**
     * 重置密码
     * @param userId 用户ID
     * @return 新密码（明文）
     */
    String resetPassword(Long userId);

    /**
     * 更新用户信息
     * @param user 用户信息
     * @return 是否成功
     */
    boolean updateUser(User user);

    /**
     * 删除用户
     * @param userId 用户ID
     * @return 是否成功
     */
    boolean deleteUser(Long userId);

    /**
     * 启用/禁用用户
     * @param userId 用户ID
     * @param status 状态
     * @return 是否成功
     */
    boolean toggleStatus(Long userId, Integer status);

    /**
     * 验证用户名是否已存在
     * @param username 用户名
     * @param excludeId 排除的用户ID
     * @return 是否存在
     */
    boolean isUsernameExists(String username, Long excludeId);
}
