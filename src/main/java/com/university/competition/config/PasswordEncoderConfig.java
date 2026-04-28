package com.university.competition.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;

/**
 * 密码编码器配置类
 * 提供BCrypt密码加密功能
 *
 * BCrypt算法特点：
 * 1. 自动加盐，每次加密结果不同
 * 2. 可配置计算强度
 * 3. 安全性高，破解成本高
 *
 * @author competition-system
 * @version 1.0.0
 */
@Configuration
public class PasswordEncoderConfig {

    /**
     * 创建BCrypt密码编码器
     * strength参数越大，计算越耗时，安全性越高
     */
    @Bean
    public PasswordEncoder passwordEncoder() {
        // strength=10 表示计算2^10=1024次，平衡安全性和性能
        return new BCryptPasswordEncoder(10);
    }
}
