package com.university.competition.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 用户实体类
 * 系统中的所有用户都使用该实体，通过角色区分权限
 *
 * 角色说明：
 * - ADMIN: 系统管理员，拥有最高权限
 * - JUDGE: 评委，负责评审作品
 * - STUDENT: 参赛者，负责提交作品
 *
 * @author competition-system
 * @version 1.0.0
 */
@Data
@TableName("sys_user")
public class User implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 主键ID
     */
    @TableId(type = IdType.AUTO)
    private Long id;

    /**
     * 用户名/账号
     * 登录使用，唯一标识
     */
    private String username;

    /**
     * 密码
     * 加密存储，使用BCrypt加密
     */
    private String password;

    /**
     * 真实姓名
     */
    private String realName;

    /**
     * 角色
     * ADMIN-管理员, JUDGE-评委, STUDENT-参赛者
     */
    private String role;

    /**
     * 学号/工号
     * 评委为空或使用工号，学生为学号
     */
    private String studentId;

    /**
     * 所属学院/部门
     */
    private String department;

    /**
     * 专业（仅学生）
     */
    private String major;

    /**
     * 年级（仅学生）
     */
    private String grade;

    /**
     * 手机号码
     */
    private String phone;

    /**
     * 邮箱
     */
    private String email;

    /**
     * 头像URL
     */
    private String avatar;

    /**
     * 性别
     * MALE-男, FEMALE-女
     */
    private String gender;

    /**
     * 状态
     * 1-启用, 0-禁用
     */
    private Integer status;

    /**
     * 最后登录时间
     */
    private LocalDateTime lastLoginTime;

    /**
     * 最后登录IP
     */
    private String lastLoginIp;

    /**
     * 逻辑删除标识
     * 0-未删除, 1-已删除
     */
    @TableLogic
    private Integer deleted;

    /**
     * 创建时间
     */
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;

    /**
     * 更新时间
     */
    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;

    /**
     * 创建人ID
     */
    private Long createBy;

    /**
     * 更新人ID
     */
    private Long updateBy;
}
