package com.university.competition.service.impl;

import com.university.competition.config.UploadProperties;
import com.university.competition.service.HealthCheckService;
import com.university.competition.vo.HealthVO;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import javax.sql.DataSource;
import java.io.File;
import java.sql.Connection;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * 健康检查服务实现类
 * 实现系统各组件的健康检查
 *
 * 检查项包括：
 * 1. 数据库连接检查
 * 2. 文件系统检查
 * 3. 磁盘空间检查
 * 4. 内存使用检查
 *
 * @author competition-system
 * @version 1.0.0
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class HealthCheckServiceImpl implements HealthCheckService {

    private final DataSource dataSource;
    private final UploadProperties uploadProperties;

    /**
     * 磁盘空间警告阈值（GB）
     */
    private static final long DISK_WARNING_THRESHOLD_GB = 5;

    /**
     * 内存警告阈值（百分比）
     */
    private static final double MEMORY_WARNING_THRESHOLD = 0.85;

    @Override
    public HealthVO performHealthCheck() {
        long startTime = System.currentTimeMillis();

        Map<String, HealthVO.ComponentHealth> components = new LinkedHashMap<>();

        // 执行各项检查
        components.put("database", checkDatabase());
        components.put("fileSystem", checkFileSystem());
        components.put("diskSpace", checkDiskSpace());
        components.put("memory", checkMemory());

        // 计算整体状态
        String overallStatus = calculateOverallStatus(components);

        long responseTime = System.currentTimeMillis() - startTime;

        return HealthVO.builder()
                .status(overallStatus)
                .timestamp(System.currentTimeMillis())
                .checkTime(LocalDateTime.now())
                .responseTime(responseTime)
                .components(components)
                .build();
    }

    @Override
    public HealthVO performQuickCheck() {
        long startTime = System.currentTimeMillis();

        Map<String, HealthVO.ComponentHealth> components = new LinkedHashMap<>();

        // 只检查关键组件：数据库
        components.put("database", checkDatabase());

        String overallStatus = calculateOverallStatus(components);
        long responseTime = System.currentTimeMillis() - startTime;

        return HealthVO.builder()
                .status(overallStatus)
                .timestamp(System.currentTimeMillis())
                .checkTime(LocalDateTime.now())
                .responseTime(responseTime)
                .components(components)
                .build();
    }

    @Override
    public HealthVO.ComponentHealth checkDatabase() {
        long startTime = System.currentTimeMillis();

        try (Connection connection = dataSource.getConnection()) {
            if (connection != null && !connection.isClosed()) {
                // 执行一个简单的查询来验证连接
                boolean valid = connection.isValid(5);
                long responseTime = System.currentTimeMillis() - startTime;

                if (valid) {
                    return HealthVO.ComponentHealth.builder()
                            .status(HealthVO.STATUS_UP)
                            .details("数据库连接正常")
                            .responseTime(responseTime)
                            .build();
                }
            }

            return HealthVO.ComponentHealth.builder()
                    .status(HealthVO.STATUS_DOWN)
                    .details("数据库连接无效")
                    .responseTime(System.currentTimeMillis() - startTime)
                    .build();

        } catch (SQLException e) {
            log.error("数据库健康检查失败", e);
            return HealthVO.ComponentHealth.builder()
                    .status(HealthVO.STATUS_DOWN)
                    .details("数据库连接异常: " + e.getMessage())
                    .responseTime(System.currentTimeMillis() - startTime)
                    .build();
        }
    }

    @Override
    public HealthVO.ComponentHealth checkFileSystem() {
        long startTime = System.currentTimeMillis();

        try {
            String uploadPath = uploadProperties.getPath();
            if (uploadPath == null || uploadPath.isEmpty()) {
                uploadPath = "D:/competition_uploads/";
            }

            File uploadDir = new File(uploadPath);

            // 检查目录是否存在
            if (!uploadDir.exists()) {
                return HealthVO.ComponentHealth.builder()
                        .status(HealthVO.STATUS_UNKNOWN)
                        .details("上传目录不存在: " + uploadPath)
                        .responseTime(System.currentTimeMillis() - startTime)
                        .build();
            }

            // 检查是否可写
            if (!uploadDir.canWrite()) {
                return HealthVO.ComponentHealth.builder()
                        .status(HealthVO.STATUS_DOWN)
                        .details("上传目录不可写: " + uploadPath)
                        .responseTime(System.currentTimeMillis() - startTime)
                        .build();
            }

            return HealthVO.ComponentHealth.builder()
                    .status(HealthVO.STATUS_UP)
                    .details("文件系统正常，上传目录: " + uploadPath)
                    .responseTime(System.currentTimeMillis() - startTime)
                    .build();

        } catch (Exception e) {
            log.error("文件系统健康检查失败", e);
            return HealthVO.ComponentHealth.builder()
                    .status(HealthVO.STATUS_DOWN)
                    .details("文件系统检查异常: " + e.getMessage())
                    .responseTime(System.currentTimeMillis() - startTime)
                    .build();
        }
    }

    @Override
    public HealthVO.ComponentHealth checkDiskSpace() {
        long startTime = System.currentTimeMillis();

        try {
            // 获取应用根目录的磁盘信息
            File root = new File(System.getProperty("user.dir"));
            long freeSpace = root.getFreeSpace();
            long totalSpace = root.getTotalSpace();

            // 转换为GB
            double freeSpaceGB = (double) freeSpace / (1024 * 1024 * 1024);
            double usedPercent = (double) (totalSpace - freeSpace) / totalSpace;

            String status;
            String details = String.format("可用空间: %.2f GB, 使用率: %.2f%%",
                    freeSpaceGB, usedPercent * 100);

            if (freeSpaceGB < DISK_WARNING_THRESHOLD_GB) {
                status = HealthVO.STATUS_DOWN;
                details += " (警告: 磁盘空间不足)";
            } else if (usedPercent > 0.9) {
                status = HealthVO.STATUS_UNKNOWN;
                details += " (警告: 磁盘使用率过高)";
            } else {
                status = HealthVO.STATUS_UP;
            }

            return HealthVO.ComponentHealth.builder()
                    .status(status)
                    .details(details)
                    .responseTime(System.currentTimeMillis() - startTime)
                    .build();

        } catch (Exception e) {
            log.error("磁盘空间检查失败", e);
            return HealthVO.ComponentHealth.builder()
                    .status(HealthVO.STATUS_UNKNOWN)
                    .details("磁盘空间检查异常: " + e.getMessage())
                    .responseTime(System.currentTimeMillis() - startTime)
                    .build();
        }
    }

    @Override
    public HealthVO.ComponentHealth checkMemory() {
        long startTime = System.currentTimeMillis();

        try {
            Runtime runtime = Runtime.getRuntime();
            long maxMemory = runtime.maxMemory();
            long totalMemory = runtime.totalMemory();
            long freeMemory = runtime.freeMemory();
            long usedMemory = totalMemory - freeMemory;

            // 转换为MB
            double maxMemoryMB = (double) maxMemory / (1024 * 1024);
            double usedMemoryMB = (double) usedMemory / (1024 * 1024);
            double usagePercent = (double) usedMemory / maxMemory;

            String status;
            String details = String.format("已用内存: %.2f MB / %.2f MB (%.2f%%)",
                    usedMemoryMB, maxMemoryMB, usagePercent * 100);

            if (usagePercent > MEMORY_WARNING_THRESHOLD) {
                status = HealthVO.STATUS_UNKNOWN;
                details += " (警告: 内存使用率过高)";
            } else {
                status = HealthVO.STATUS_UP;
            }

            return HealthVO.ComponentHealth.builder()
                    .status(status)
                    .details(details)
                    .responseTime(System.currentTimeMillis() - startTime)
                    .build();

        } catch (Exception e) {
            log.error("内存检查失败", e);
            return HealthVO.ComponentHealth.builder()
                    .status(HealthVO.STATUS_UNKNOWN)
                    .details("内存检查异常: " + e.getMessage())
                    .responseTime(System.currentTimeMillis() - startTime)
                    .build();
        }
    }

    /**
     * 计算整体健康状态
     * @param components 各组件健康状态
     * @return 整体状态
     */
    private String calculateOverallStatus(Map<String, HealthVO.ComponentHealth> components) {
        if (components == null || components.isEmpty()) {
            return HealthVO.STATUS_UNKNOWN;
        }

        boolean hasDown = components.values().stream()
                .anyMatch(c -> HealthVO.STATUS_DOWN.equals(c.getStatus()));

        if (hasDown) {
            return HealthVO.STATUS_DOWN;
        }

        boolean hasUnknown = components.values().stream()
                .anyMatch(c -> !HealthVO.STATUS_UP.equals(c.getStatus()));

        if (hasUnknown) {
            return HealthVO.STATUS_UNKNOWN;
        }

        return HealthVO.STATUS_UP;
    }
}
