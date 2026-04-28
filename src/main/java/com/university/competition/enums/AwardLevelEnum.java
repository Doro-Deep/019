package com.university.competition.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 获奖等级枚举
 *
 * @author competition-system
 * @version 1.0.0
 */
@Getter
@AllArgsConstructor
public enum AwardLevelEnum {

    SPECIAL("SPECIAL", "特等奖"),
    FIRST("FIRST", "一等奖"),
    SECOND("SECOND", "二等奖"),
    THIRD("THIRD", "三等奖"),
    EXCELLENCE("EXCELLENCE", "优秀奖");

    /**
     * 等级代码
     */
    private final String code;

    /**
     * 等级名称
     */
    private final String name;

    /**
     * 根据代码获取枚举
     * @param code 等级代码
     * @return 等级枚举，如果不存在返回null
     */
    public static AwardLevelEnum getByCode(String code) {
        for (AwardLevelEnum level : values()) {
            if (level.code.equals(code)) {
                return level;
            }
        }
        return null;
    }

    /**
     * 根据名称获取枚举
     * @param name 等级名称
     * @return 等级枚举，如果不存在返回null
     */
    public static AwardLevelEnum getByName(String name) {
        for (AwardLevelEnum level : values()) {
            if (level.name.equals(name)) {
                return level;
            }
        }
        return null;
    }
}
