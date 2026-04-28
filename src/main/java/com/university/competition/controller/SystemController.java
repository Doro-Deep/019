package com.university.competition.controller;

import com.university.competition.common.Result;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.HashMap;
import java.util.Map;

/**
 * 系统控制器
 * 处理系统相关操作
 *
 * @author competition-system
 * @version 1.0.0
 */
@Slf4j
@RestController
@RequestMapping("/api/system")
@Api(tags = "系统管理")
public class SystemController {

    /**
     * 获取系统信息
     * @return 系统信息
     */
    @GetMapping("/info")
    @ApiOperation("获取系统信息")
    public Result<Map<String, Object>> getSystemInfo() {
        Map<String, Object> info = new HashMap<>();
        info.put("appName", "高校竞赛作品提交与评审打分系统");
        info.put("version", "1.0.0");
        info.put("description", "高校竞赛作品提交与评审打分系统，支持竞赛项目创建、作品在线提交、格式校验、评委分配盲审、分项打分、分数加权统计、获奖等级自动评定、作品资料归档查询等功能。");
        info.put("systemTime", System.currentTimeMillis());

        return Result.success(info);
    }

    /**
     * 健康检查
     * @return 健康状态
     */
    @GetMapping("/health")
    @ApiOperation("健康检查")
    public Result<Map<String, Object>> healthCheck() {
        Map<String, Object> health = new HashMap<>();
        health.put("status", "UP");
        health.put("timestamp", System.currentTimeMillis());

        return Result.success(health);
    }

    /**
     * 获取角色枚举信息
     * @return 角色列表
     */
    @GetMapping("/roles")
    @ApiOperation("获取角色枚举")
    public Result<Map<String, Object>> getRoles() {
        Map<String, Object> roles = new HashMap<>();
        roles.put("ADMIN", "管理员");
        roles.put("JUDGE", "评委");
        roles.put("STUDENT", "参赛者");

        return Result.success(roles);
    }

    /**
     * 获取竞赛状态枚举
     * @return 状态列表
     */
    @GetMapping("/competition-statuses")
    @ApiOperation("获取竞赛状态枚举")
    public Result<Map<String, Object>> getCompetitionStatuses() {
        Map<String, Object> statuses = new HashMap<>();
        statuses.put("DRAFT", "草稿");
        statuses.put("PUBLISHED", "已发布");
        statuses.put("REGISTRATION_CLOSED", "报名截止");
        statuses.put("REVIEWING", "评审中");
        statuses.put("COMPLETED", "已完成");
        statuses.put("CANCELLED", "已取消");

        return Result.success(statuses);
    }

    /**
     * 获取作品状态枚举
     * @return 状态列表
     */
    @GetMapping("/work-statuses")
    @ApiOperation("获取作品状态枚举")
    public Result<Map<String, Object>> getWorkStatuses() {
        Map<String, Object> statuses = new HashMap<>();
        statuses.put("DRAFT", "草稿");
        statuses.put("SUBMITTED", "已提交");
        statuses.put("CHECKING", "格式校验中");
        statuses.put("CHECK_PASS", "校验通过");
        statuses.put("CHECK_FAIL", "校验不通过");
        statuses.put("REVIEWING", "评审中");
        statuses.put("REVIEWED", "已评审");
        statuses.put("AWARDED", "已获奖");

        return Result.success(statuses);
    }

    /**
     * 获取获奖等级枚举
     * @return 等级列表
     */
    @GetMapping("/award-levels")
    @ApiOperation("获取获奖等级枚举")
    public Result<Map<String, Object>> getAwardLevels() {
        Map<String, Object> levels = new HashMap<>();
        levels.put("SPECIAL", "特等奖");
        levels.put("FIRST", "一等奖");
        levels.put("SECOND", "二等奖");
        levels.put("THIRD", "三等奖");
        levels.put("EXCELLENCE", "优秀奖");

        return Result.success(levels);
    }
}
