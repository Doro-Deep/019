package com.university.competition.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

import javax.annotation.PostConstruct;
import java.time.LocalDateTime;

/**
 * 系统配置属性类
 * 从application.yml读取系统相关配置
 *
 * 设计说明：
 * - 使用@ConfigurationProperties注解绑定配置文件中的属性
 * - 支持热更新（配合Spring Cloud Config或手动刷新）
 * - 记录系统启动时间
 *
 * @author competition-system
 * @version 1.0.0
 */
@Data
@Component
@ConfigurationProperties(prefix = "app.system")
public class SystemProperties {

    /**
     * 应用名称
     */
    private String name;

    /**
     * 应用版本
     */
    private String version;

    /**
     * 应用描述
     */
    private String description;

    /**
     * 运行环境
     */
    private String environment;

    /**
     * 最大上传文件大小(MB)
     */
    private Integer maxFileSize;

    /**
     * 文件上传路径（从app.upload.path读取）
     */
    private String uploadPath;

    /**
     * 系统启动时间
     */
    private LocalDateTime startupTime;

    /**
     * 初始化方法，记录启动时间
     */
    @PostConstruct
    public void init() {
        this.startupTime = LocalDateTime.now();
    }

    /**
     * 获取运行环境描述
     * @return 环境描述
     */
    public String getEnvironmentDesc() {
        if (environment == null) {
            return "未知环境";
        }
        switch (environment.toLowerCase()) {
            case "dev":
            case "development":
                return "开发环境";
            case "test":
            case "testing":
                return "测试环境";
            case "prod":
            case "production":
                return "生产环境";
            case "staging":
                return "预发布环境";
            default:
                return environment;
        }
    }

    /**
     * 判断是否为生产环境
     * @return 是否为生产环境
     */
    public boolean isProduction() {
        return environment != null &&
                ("prod".equalsIgnoreCase(environment) || "production".equalsIgnoreCase(environment));
    }

    /**
     * 判断是否为开发环境
     * @return 是否为开发环境
     */
    public boolean isDevelopment() {
        return environment == null ||
                "dev".equalsIgnoreCase(environment) || "development".equalsIgnoreCase(environment);
    }
}
