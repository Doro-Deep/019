package com.university.competition.common;

/**
 * 系统常量类
 * 定义系统中使用的常量值
 *
 * @author competition-system
 * @version 1.0.0
 */
public class Constants {

    /**
     * 默认密码
     */
    public static final String DEFAULT_PASSWORD = "123456";

    /**
     * 逻辑删除 - 未删除
     */
    public static final Integer NOT_DELETED = 0;

    /**
     * 逻辑删除 - 已删除
     */
    public static final Integer DELETED = 1;

    /**
     * 状态 - 启用
     */
    public static final Integer STATUS_ENABLED = 1;

    /**
     * 状态 - 禁用
     */
    public static final Integer STATUS_DISABLED = 0;

    /**
     * 是
     */
    public static final Integer YES = 1;

    /**
     * 否
     */
    public static final Integer NO = 0;

    /**
     * 管理员角色代码
     */
    public static final String ROLE_ADMIN = "ADMIN";

    /**
     * 评委角色代码
     */
    public static final String ROLE_JUDGE = "JUDGE";

    /**
     * 参赛者角色代码
     */
    public static final String ROLE_STUDENT = "STUDENT";

    /**
     * 评分规则 - 直接平均
     */
    public static final String SCORE_RULE_AVERAGE = "AVERAGE";

    /**
     * 评分规则 - 去掉高低分后平均
     */
    public static final String SCORE_RULE_TRIMMED_AVERAGE = "TRIMMED_AVERAGE";

    /**
     * 评分规则 - 加权平均
     */
    public static final String SCORE_RULE_WEIGHTED_AVERAGE = "WEIGHTED_AVERAGE";

    /**
     * 文件上传路径配置key
     */
    public static final String UPLOAD_PATH_CONFIG = "app.upload.path";

    /**
     * JWT密钥配置key
     */
    public static final String JWT_SECRET_CONFIG = "app.jwt.secret";

    /**
     * JWT过期时间配置key
     */
    public static final String JWT_EXPIRATION_CONFIG = "app.jwt.expiration";
}
