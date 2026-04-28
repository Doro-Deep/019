package com.university.competition.service.impl;

import cn.hutool.core.util.IdUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.university.competition.common.BusinessException;
import com.university.competition.common.Constants;
import com.university.competition.entity.User;
import com.university.competition.enums.UserRoleEnum;
import com.university.competition.mapper.UserMapper;
import com.university.competition.service.UserService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 用户服务实现类
 *
 * @author competition-system
 * @version 1.0.0
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class UserServiceImpl extends ServiceImpl<UserMapper, User> implements UserService {

    private final UserMapper userMapper;
    private final PasswordEncoder passwordEncoder;

    @Override
    public User getByUsername(String username) {
        return userMapper.selectByUsername(username);
    }

    @Override
    public List<User> getByRole(String role) {
        return userMapper.selectByRole(role);
    }

    @Override
    public List<User> getJudgeList() {
        return userMapper.selectJudgeList();
    }

    @Override
    public User login(String username, String password) {
        // 查询用户
        User user = getByUsername(username);
        if (user == null) {
            throw new BusinessException("用户名或密码错误");
        }

        // 验证状态
        if (user.getStatus() != Constants.STATUS_ENABLED) {
            throw new BusinessException("账号已被禁用，请联系管理员");
        }

        // 验证密码
        if (!passwordEncoder.matches(password, user.getPassword())) {
            throw new BusinessException("用户名或密码错误");
        }

        // 更新登录信息
        user.setLastLoginTime(LocalDateTime.now());
        updateById(user);

        log.info("用户登录成功: username={}, role={}", username, user.getRole());
        return user;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean register(User user) {
        // 验证用户名是否已存在
        if (isUsernameExists(user.getUsername(), null)) {
            throw new BusinessException("用户名已存在");
        }

        // 设置默认值
        if (user.getRole() == null) {
            user.setRole(UserRoleEnum.STUDENT.getCode());
        }
        if (user.getStatus() == null) {
            user.setStatus(Constants.STATUS_ENABLED);
        }

        // 加密密码
        user.setPassword(passwordEncoder.encode(user.getPassword()));

        // 保存用户
        boolean success = save(user);
        if (success) {
            log.info("用户注册成功: username={}, role={}", user.getUsername(), user.getRole());
        }
        return success;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean changePassword(Long userId, String oldPassword, String newPassword) {
        User user = getById(userId);
        if (user == null) {
            throw new BusinessException("用户不存在");
        }

        // 验证旧密码
        if (!passwordEncoder.matches(oldPassword, user.getPassword())) {
            throw new BusinessException("旧密码错误");
        }

        // 更新新密码
        user.setPassword(passwordEncoder.encode(newPassword));
        boolean success = updateById(user);

        if (success) {
            log.info("用户修改密码成功: userId={}", userId);
        }
        return success;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public String resetPassword(Long userId) {
        User user = getById(userId);
        if (user == null) {
            throw new BusinessException("用户不存在");
        }

        // 生成随机密码
        String newPassword = IdUtil.simpleUUID().substring(0, 8);

        // 更新密码
        user.setPassword(passwordEncoder.encode(newPassword));
        updateById(user);

        log.info("重置用户密码成功: userId={}, newPassword={}", userId, newPassword);
        return newPassword;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean updateUser(User user) {
        // 验证用户名是否已存在
        if (user.getUsername() != null && isUsernameExists(user.getUsername(), user.getId())) {
            throw new BusinessException("用户名已存在");
        }

        // 不允许修改密码（通过单独的修改密码接口）
        user.setPassword(null);

        boolean success = updateById(user);
        if (success) {
            log.info("更新用户信息成功: userId={}", user.getId());
        }
        return success;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean deleteUser(Long userId) {
        User user = getById(userId);
        if (user == null) {
            throw new BusinessException("用户不存在");
        }

        // 逻辑删除
        boolean success = removeById(userId);
        if (success) {
            log.info("删除用户成功: userId={}", userId);
        }
        return success;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean toggleStatus(Long userId, Integer status) {
        User user = getById(userId);
        if (user == null) {
            throw new BusinessException("用户不存在");
        }

        user.setStatus(status);
        boolean success = updateById(user);

        if (success) {
            log.info("更新用户状态成功: userId={}, status={}", userId, status);
        }
        return success;
    }

    @Override
    public boolean isUsernameExists(String username, Long excludeId) {
        return userMapper.countByUsername(username, excludeId) > 0;
    }
}
