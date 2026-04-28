package com.university.competition.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

/**
 * 文件上传配置属性类
 * 从application.yml读取文件上传相关配置
 *
 * @author competition-system
 * @version 1.0.0
 */
@Data
@Component
@ConfigurationProperties(prefix = "app.upload")
public class UploadProperties {

    /**
     * 文件上传路径
     */
    private String path = "D:/competition_uploads/";
}
