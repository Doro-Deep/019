package com.university.competition.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 作品状态枚举
 * 定义作品从提交到获奖的整个生命周期
 *
 * 状态流转：
 * DRAFT(草稿) -> SUBMITTED(已提交) -> CHECKING(校验中) -> CHECK_PASS(校验通过)
 * -> REVIEWING(评审中) -> REVIEWED(已评审) -> AWARDED(已获奖)
 * 或 CHECK_FAIL(校验不通过)
 *
 * @author competition-system
 * @version 1.0.0
 */
@Getter
@AllArgsConstructor
public enum WorkStatusEnum {

    DRAFT("DRAFT", "草稿"),
    SUBMITTED("SUBMITTED", "已提交"),
    CHECKING("CHECKING", "格式校验中"),
    CHECK_PASS("CHECK_PASS", "校验通过"),
    CHECK_FAIL("CHECK_FAIL", "校验不通过"),
    REVIEWING("REVIEWING", "评审中"),
    REVIEWED("REVIEWED", "已评审"),
    AWARDED("AWARDED", "已获奖");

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
    public static WorkStatusEnum getByCode(String code) {
        for (WorkStatusEnum status : values()) {
            if (status.code.equals(code)) {
                return status;
            }
        }
        return null;
    }
}
