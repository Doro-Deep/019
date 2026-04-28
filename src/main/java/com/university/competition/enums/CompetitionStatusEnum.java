package com.university.competition.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 竞赛状态枚举
 * 定义竞赛的整个生命周期状态
 *
 * 状态流转：
 * DRAFT(草稿) -> PUBLISHED(已发布) -> REGISTRATION_CLOSED(报名截止)
 * -> REVIEWING(评审中) -> COMPLETED(已完成)
 * 或任意状态 -> CANCELLED(已取消)
 *
 * @author competition-system
 * @version 1.0.0
 */
@Getter
@AllArgsConstructor
public enum CompetitionStatusEnum {

    DRAFT("DRAFT", "草稿"),
    PUBLISHED("PUBLISHED", "已发布"),
    REGISTRATION_CLOSED("REGISTRATION_CLOSED", "报名截止"),
    REVIEWING("REVIEWING", "评审中"),
    COMPLETED("COMPLETED", "已完成"),
    CANCELLED("CANCELLED", "已取消");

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
    public static CompetitionStatusEnum getByCode(String code) {
        for (CompetitionStatusEnum status : values()) {
            if (status.code.equals(code)) {
                return status;
            }
        }
        return null;
    }
}
