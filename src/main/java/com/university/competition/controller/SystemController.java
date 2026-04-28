package com.university.competition.controller;

import com.university.competition.config.SystemProperties;
import com.university.competition.config.UploadProperties;
import com.university.competition.common.Result;
import com.university.competition.service.HealthCheckService;
import com.university.competition.util.EnumUtils;
import com.university.competition.vo.EnumOptionVO;
import com.university.competition.vo.HealthVO;
import com.university.competition.vo.SystemInfoVO;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiParam;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 系统控制器
 * 处理系统相关操作，提供系统信息、健康检查、枚举值等接口
 *
 * 重构说明：
 * 1. 从配置文件动态读取系统信息，消除硬编码
 * 2. 从枚举类动态获取枚举选项，便于扩展
 * 3. 添加适当的权限控制：
 *    - 健康检查接口保持公开（用于负载均衡、监控等）
 *    - 系统信息和枚举接口需要登录才能访问
 * 4. 使用统一的VO对象封装返回数据
 * 5. 提供详细的API文档
 *
 * @author competition-system
 * @version 2.0.0
 */
@Slf4j
@RestController
@RequestMapping("/api/system")
@RequiredArgsConstructor
@Api(tags = "系统管理")
public class SystemController {

    private final SystemProperties systemProperties;
    private final UploadProperties uploadProperties;
    private final HealthCheckService healthCheckService;

    // ==================== 公开接口（无需登录） ====================

    /**
     * 健康检查接口（公开）
     * 用于负载均衡器、监控系统等探测服务可用性
     * 不返回敏感信息，只返回基本健康状态
     *
     * @param full 是否执行完整检查（true=完整检查，false=快速检查）
     * @return 健康检查结果
     */
    @GetMapping("/health")
    @ApiOperation("健康检查（公开）")
    public Result<HealthVO> healthCheck(
            @ApiParam(value = "是否执行完整检查", defaultValue = "false")
            @RequestParam(required = false, defaultValue = "false") Boolean full) {

        log.debug("执行健康检查，full={}", full);

        HealthVO health;
        if (Boolean.TRUE.equals(full)) {
            health = healthCheckService.performHealthCheck();
        } else {
            health = healthCheckService.performQuickCheck();
        }

        return Result.success(health);
    }

    /**
     * 简单健康检查（公开，用于Liveness探测）
     * 只返回简单的UP/DOWN状态，不执行数据库等检查
     *
     * @return 简单健康状态
     */
    @GetMapping("/health/liveness")
    @ApiOperation("Liveness健康检查（公开）")
    public Result<Map<String, Object>> livenessCheck() {
        Map<String, Object> result = new HashMap<>();
        result.put("status", "UP");
        result.put("timestamp", System.currentTimeMillis());
        return Result.success(result);
    }

    /**
     * Readiness健康检查（公开，用于Readiness探测）
     * 检查服务是否准备好接收流量
     *
     * @return Readiness状态
     */
    @GetMapping("/health/readiness")
    @ApiOperation("Readiness健康检查（公开）")
    public Result<HealthVO> readinessCheck() {
        // Readiness需要检查关键依赖，如数据库
        HealthVO health = healthCheckService.performQuickCheck();
        return Result.success(health);
    }

    // ==================== 需要登录的接口 ====================

    /**
     * 获取系统信息
     * 从配置文件动态读取，修改配置无需重新打包
     *
     * @return 系统信息
     */
    @GetMapping("/info")
    @ApiOperation("获取系统信息")
    @PreAuthorize("isAuthenticated()")
    public Result<SystemInfoVO> getSystemInfo() {
        SystemInfoVO info = SystemInfoVO.builder()
                .appName(systemProperties.getName())
                .version(systemProperties.getVersion())
                .description(systemProperties.getDescription())
                .environment(systemProperties.getEnvironmentDesc())
                .systemTime(System.currentTimeMillis())
                .currentTime(LocalDateTime.now())
                .startupTime(systemProperties.getStartupTime())
                .uploadPath(uploadProperties.getPath())
                .maxFileSize(systemProperties.getMaxFileSize())
                .build();

        log.debug("获取系统信息: appName={}, version={}", info.getAppName(), info.getVersion());
        return Result.success(info);
    }

    // ==================== 枚举接口（需要登录） ====================

    /**
     * 获取用户角色枚举
     * 从EnumUtils动态获取，支持排序和描述
     *
     * @return 角色选项列表
     */
    @GetMapping("/roles")
    @ApiOperation("获取用户角色枚举")
    @PreAuthorize("isAuthenticated()")
    public Result<List<EnumOptionVO<String>>> getRoles() {
        List<EnumOptionVO<String>> roles = EnumUtils.getRoleOptions();
        log.debug("获取用户角色枚举: count={}", roles.size());
        return Result.success(roles);
    }

    /**
     * 获取竞赛状态枚举
     *
     * @return 竞赛状态选项列表
     */
    @GetMapping("/competition-statuses")
    @ApiOperation("获取竞赛状态枚举")
    @PreAuthorize("isAuthenticated()")
    public Result<List<EnumOptionVO<String>>> getCompetitionStatuses() {
        List<EnumOptionVO<String>> statuses = EnumUtils.getCompetitionStatusOptions();
        return Result.success(statuses);
    }

    /**
     * 获取竞赛类型枚举
     *
     * @return 竞赛类型选项列表
     */
    @GetMapping("/competition-types")
    @ApiOperation("获取竞赛类型枚举")
    @PreAuthorize("isAuthenticated()")
    public Result<List<EnumOptionVO<String>>> getCompetitionTypes() {
        List<EnumOptionVO<String>> types = EnumUtils.getCompetitionTypeOptions();
        return Result.success(types);
    }

    /**
     * 获取竞赛级别枚举
     *
     * @return 竞赛级别选项列表
     */
    @GetMapping("/competition-levels")
    @ApiOperation("获取竞赛级别枚举")
    @PreAuthorize("isAuthenticated()")
    public Result<List<EnumOptionVO<String>>> getCompetitionLevels() {
        List<EnumOptionVO<String>> levels = EnumUtils.getCompetitionLevelOptions();
        return Result.success(levels);
    }

    /**
     * 获取作品状态枚举
     *
     * @return 作品状态选项列表
     */
    @GetMapping("/work-statuses")
    @ApiOperation("获取作品状态枚举")
    @PreAuthorize("isAuthenticated()")
    public Result<List<EnumOptionVO<String>>> getWorkStatuses() {
        List<EnumOptionVO<String>> statuses = EnumUtils.getWorkStatusOptions();
        return Result.success(statuses);
    }

    /**
     * 获取评委分配状态枚举
     *
     * @return 分配状态选项列表
     */
    @GetMapping("/assignment-statuses")
    @ApiOperation("获取评委分配状态枚举")
    @PreAuthorize("isAuthenticated()")
    public Result<List<EnumOptionVO<String>>> getAssignmentStatuses() {
        List<EnumOptionVO<String>> statuses = EnumUtils.getAssignmentStatusOptions();
        return Result.success(statuses);
    }

    /**
     * 获取获奖等级枚举
     * 从EnumUtils动态获取，支持自定义排序
     * 注意：获奖等级可以根据实际需求在EnumUtils中扩展，无需修改此接口
     *
     * @return 获奖等级选项列表
     */
    @GetMapping("/award-levels")
    @ApiOperation("获取获奖等级枚举")
    @PreAuthorize("isAuthenticated()")
    public Result<List<EnumOptionVO<String>>> getAwardLevels() {
        List<EnumOptionVO<String>> levels = EnumUtils.getAwardLevelOptions();
        log.debug("获取获奖等级枚举: count={}", levels.size());
        return Result.success(levels);
    }

    /**
     * 获取附件类型枚举
     *
     * @return 附件类型选项列表
     */
    @GetMapping("/attachment-types")
    @ApiOperation("获取附件类型枚举")
    @PreAuthorize("isAuthenticated()")
    public Result<List<EnumOptionVO<String>>> getAttachmentTypes() {
        List<EnumOptionVO<String>> types = EnumUtils.getAttachmentTypeOptions();
        return Result.success(types);
    }

    // ==================== 批量获取枚举接口 ====================

    /**
     * 批量获取所有常用枚举
     * 减少前端多次请求，一次性获取所有枚举
     *
     * @return 所有枚举的Map
     */
    @GetMapping("/enums")
    @ApiOperation("批量获取所有常用枚举")
    @PreAuthorize("isAuthenticated()")
    public Result<Map<String, List<EnumOptionVO<String>>>> getAllEnums() {
        Map<String, List<EnumOptionVO<String>>> enums = new HashMap<>();

        enums.put("roles", EnumUtils.getRoleOptions());
        enums.put("competitionStatuses", EnumUtils.getCompetitionStatusOptions());
        enums.put("competitionTypes", EnumUtils.getCompetitionTypeOptions());
        enums.put("competitionLevels", EnumUtils.getCompetitionLevelOptions());
        enums.put("workStatuses", EnumUtils.getWorkStatusOptions());
        enums.put("assignmentStatuses", EnumUtils.getAssignmentStatusOptions());
        enums.put("awardLevels", EnumUtils.getAwardLevelOptions());
        enums.put("attachmentTypes", EnumUtils.getAttachmentTypeOptions());

        log.debug("批量获取所有枚举: keys={}", enums.keySet());
        return Result.success(enums);
    }

    // ==================== 仅管理员可访问的接口 ====================

    /**
     * 获取系统配置详情（仅管理员）
     * 返回更详细的系统配置信息，包括敏感配置的脱敏显示
     *
     * @return 系统配置详情
     */
    @GetMapping("/config-details")
    @ApiOperation("获取系统配置详情（仅管理员）")
    @PreAuthorize("hasAuthority('ADMIN')")
    public Result<Map<String, Object>> getConfigDetails() {
        Map<String, Object> config = new HashMap<>();

        // 系统信息
        config.put("appName", systemProperties.getName());
        config.put("version", systemProperties.getVersion());
        config.put("description", systemProperties.getDescription());
        config.put("environment", systemProperties.getEnvironment());
        config.put("environmentDesc", systemProperties.getEnvironmentDesc());
        config.put("isProduction", systemProperties.isProduction());
        config.put("isDevelopment", systemProperties.isDevelopment());

        // 上传配置
        config.put("uploadPath", uploadProperties.getPath());
        config.put("maxFileSizeMB", systemProperties.getMaxFileSize());

        // 运行时信息
        config.put("startupTime", systemProperties.getStartupTime());
        config.put("currentTime", LocalDateTime.now());

        // JVM信息（脱敏）
        Runtime runtime = Runtime.getRuntime();
        Map<String, Object> jvm = new HashMap<>();
        jvm.put("maxMemoryMB", runtime.maxMemory() / (1024 * 1024));
        jvm.put("totalMemoryMB", runtime.totalMemory() / (1024 * 1024));
        jvm.put("freeMemoryMB", runtime.freeMemory() / (1024 * 1024));
        config.put("jvm", jvm);

        log.info("管理员获取系统配置详情");
        return Result.success(config);
    }

    /**
     * 执行完整系统诊断（仅管理员）
     * 执行完整的健康检查，返回详细的诊断报告
     *
     * @return 系统诊断报告
     */
    @GetMapping("/diagnosis")
    @ApiOperation("执行系统诊断（仅管理员）")
    @PreAuthorize("hasAuthority('ADMIN')")
    public Result<HealthVO> performDiagnosis() {
        log.info("管理员执行系统诊断");
        HealthVO health = healthCheckService.performHealthCheck();
        return Result.success(health);
    }
}
