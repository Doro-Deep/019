package com.university.competition.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 评委分配状态枚举
 *
 * @author competition-system
 * @version 1.0.0
 */
@Getter
@AllArgsConstructor
public enum AssignmentStatusEnum {

    PENDING("PENDING", "待评审"),
    REVIEWING("REVIEWING", "评审中"),
    COMPLETED("COMPLETED", "已完成"),
    ABANDONED("ABANDONED", "已放弃");

    /**
     * 状态代码
     */
    private final String code;

    /**
     * 状态名称
     */
    private final String name;

    /**
     * 根据代码获取枚举
     * @param code 状态代码
     * @return 状态枚举，如果不存在返回null
     */
    public static AssignmentStatusEnum getByCode(String code) {
        for (AssignmentStatusEnum status : values()) {
            if (status.code.equals(code)) {
                return status;
            }
        }
        return null;
    }
}
