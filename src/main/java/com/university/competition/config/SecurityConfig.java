package com.university.competition.config;

import com.university.competition.common.Constants;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.method.configuration.EnableGlobalMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

import java.util.Arrays;

/**
 * Spring Security配置类
 * 配置安全策略和访问控制
 *
 * 权限说明：
 * - ADMIN: 管理员，拥有所有权限
 * - JUDGE: 评委，可以评审分配给自己的作品
 * - STUDENT: 参赛者，可以提交作品、查看结果
 *
 * @author competition-system
 * @version 1.0.0
 */
@Configuration
@EnableWebSecurity
@EnableGlobalMethodSecurity(prePostEnabled = true)
public class SecurityConfig {

    /**
     * 配置安全过滤链
     */
    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http
            // 禁用CSRF（前后端分离项目不需要）
            .csrf().disable()
            // 允许跨域
            .cors().and()
            // 配置会话管理 - 使用无状态会话
            .sessionManagement().sessionCreationPolicy(SessionCreationPolicy.IF_REQUIRED)
            .and()
            // 配置登录
            .formLogin()
                .loginProcessingUrl("/api/auth/login")
                .successHandler((request, response, authentication) -> {
                    response.setContentType("application/json;charset=UTF-8");
                    response.getWriter().write("{\"code\":200,\"message\":\"登录成功\"}");
                })
                .failureHandler((request, response, exception) -> {
                    response.setContentType("application/json;charset=UTF-8");
                    response.getWriter().write("{\"code\":401,\"message\":\"登录失败：" + exception.getMessage() + "\"}");
                })
                .permitAll()
            .and()
            // 配置登出
            .logout()
                .logoutUrl("/api/auth/logout")
                .logoutSuccessHandler((request, response, authentication) -> {
                    response.setContentType("application/json;charset=UTF-8");
                    response.getWriter().write("{\"code\":200,\"message\":\"登出成功\"}");
                })
                .permitAll()
            .and()
            // 配置URL访问权限
            .authorizeRequests()
                // 公开访问的接口（健康检查、登录、注册、接口文档等）
                .antMatchers(
                    "/",
                    "/index.html",
                    "/api/auth/login",
                    "/api/auth/register",
                    "/api/system/health/**",
                    "/doc.html",
                    "/swagger-ui.html",
                    "/swagger-resources/**",
                    "/webjars/**",
                    "/v2/api-docs",
                    "/v3/api-docs",
                    "/error"
                ).permitAll()
                // 管理员接口
                .antMatchers("/api/admin/**").hasAuthority(Constants.ROLE_ADMIN)
                // 评委接口
                .antMatchers("/api/judge/**").hasAnyAuthority(Constants.ROLE_ADMIN, Constants.ROLE_JUDGE)
                // 参赛者接口
                .antMatchers("/api/student/**").hasAnyAuthority(Constants.ROLE_ADMIN, Constants.ROLE_STUDENT)
                // 其他接口需要登录
                .anyRequest().authenticated()
            .and()
            // 配置异常处理
            .exceptionHandling()
                .accessDeniedHandler((request, response, exception) -> {
                    response.setContentType("application/json;charset=UTF-8");
                    response.setStatus(403);
                    response.getWriter().write("{\"code\":403,\"message\":\"没有权限访问该资源\"}");
                })
                .authenticationEntryPoint((request, response, exception) -> {
                    response.setContentType("application/json;charset=UTF-8");
                    response.setStatus(401);
                    response.getWriter().write("{\"code\":401,\"message\":\"请先登录\"}");
                });

        return http.build();
    }

    /**
     * 配置CORS跨域
     */
    @Bean
    public CorsConfigurationSource corsConfigurationSource() {
        CorsConfiguration configuration = new CorsConfiguration();
        configuration.setAllowedOrigins(Arrays.asList("*"));
        configuration.setAllowedMethods(Arrays.asList("GET", "POST", "PUT", "DELETE", "OPTIONS"));
        configuration.setAllowedHeaders(Arrays.asList("*"));
        configuration.setExposedHeaders(Arrays.asList("*"));
        configuration.setAllowCredentials(true);

        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/**", configuration);
        return source;
    }
}
