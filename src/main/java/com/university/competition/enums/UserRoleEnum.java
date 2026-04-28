package com.university.competition.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 用户角色枚举
 * 定义系统中所有用户角色
 *
 * 角色权限说明：
 * - ADMIN: 系统管理员，拥有所有权限
 * - JUDGE: 评委，可以评审分配给自己的作品
 * - STUDENT: 参赛者，可以提交作品、查看结果
 *
 * @author competition-system
 * @version 1.0.0
 */
@Getter
@AllArgsConstructor
public enum UserRoleEnum {

    ADMIN("ADMIN", "管理员"),
    JUDGE("JUDGE", "评委"),
    STUDENT("STUDENT", "参赛者");

    /**
     * 角色代码
     */
    private final String code;

    /**
     * 角色名称
     */
    private final String name;

    /**
     * 根据代码获取枚举
     * @param code 角色代码
     * @return 角色枚举，如果不存在返回null
     */
    public static UserRoleEnum getByCode(String code) {
        for (UserRoleEnum role : values()) {
            if (role.code.equals(code)) {
                return role;
            }
        }
        return null;
    }
}
