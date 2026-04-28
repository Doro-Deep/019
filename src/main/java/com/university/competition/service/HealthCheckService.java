package com.university.competition.service;

import com.university.competition.vo.HealthVO;

/**
 * 健康检查服务接口
 * 定义系统健康检查的标准接口
 *
 * 设计说明：
 * - 支持多种健康检查组件（数据库、缓存、文件系统等）
 * - 支持详细的健康状态报告
 * - 可扩展，方便添加新的检查项
 *
 * @author competition-system
 * @version 1.0.0
 */
public interface HealthCheckService {

    /**
     * 执行完整的健康检查
     * @return 健康检查结果
     */
    HealthVO performHealthCheck();

    /**
     * 快速健康检查（只检查关键组件）
     * @return 健康检查结果
     */
    HealthVO performQuickCheck();

    /**
     * 检查数据库连接
     * @return 数据库健康状态
     */
    HealthVO.ComponentHealth checkDatabase();

    /**
     * 检查文件系统
     * @return 文件系统健康状态
     */
    HealthVO.ComponentHealth checkFileSystem();

    /**
     * 检查磁盘空间
     * @return 磁盘空间健康状态
     */
    HealthVO.ComponentHealth checkDiskSpace();

    /**
     * 检查内存使用
     * @return 内存使用健康状态
     */
    HealthVO.ComponentHealth checkMemory();
}
