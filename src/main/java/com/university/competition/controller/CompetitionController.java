package com.university.competition.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.university.competition.common.PageResult;
import com.university.competition.common.Result;
import com.university.competition.entity.Competition;
import com.university.competition.entity.Work;
import com.university.competition.service.CompetitionService;
import com.university.competition.service.WorkService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiParam;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 竞赛控制器
 * 处理竞赛相关操作
 *
 * @author competition-system
 * @version 1.0.0
 */
@Slf4j
@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
@Api(tags = "竞赛管理")
public class CompetitionController {

    private final CompetitionService competitionService;
    private final WorkService workService;

    // ==================== 公开接口（登录用户可访问） ====================

    /**
     * 获取进行中的竞赛列表
     * @return 竞赛列表
     */
    @GetMapping("/competitions/active")
    @ApiOperation("获取进行中的竞赛列表")
    public Result<List<Competition>> getActiveCompetitions() {
        List<Competition> competitions = competitionService.getActiveCompetitions();
        return Result.success(competitions);
    }

    /**
     * 获取已完成的竞赛列表
     * @return 竞赛列表
     */
    @GetMapping("/competitions/completed")
    @ApiOperation("获取已完成的竞赛列表")
    public Result<List<Competition>> getCompletedCompetitions() {
        List<Competition> competitions = competitionService.getCompletedCompetitions();
        return Result.success(competitions);
    }

    /**
     * 获取竞赛详情
     * @param competitionId 竞赛ID
     * @return 竞赛详情
     */
    @GetMapping("/competitions/{competitionId}")
    @ApiOperation("获取竞赛详情")
    public Result<Competition> getCompetitionById(
            @ApiParam(value = "竞赛ID", required = true) @PathVariable Long competitionId) {

        Competition competition = competitionService.getById(competitionId);
        if (competition == null) {
            return Result.error("竞赛不存在");
        }
        return Result.success(competition);
    }

    /**
     * 分页查询竞赛列表
     * @param pageNum 页码
     * @param pageSize 每页大小
     * @param status 状态筛选
     * @param keyword 关键词搜索
     * @return 竞赛分页列表
     */
    @GetMapping("/competitions")
    @ApiOperation("分页查询竞赛列表")
    public Result<PageResult<Competition>> getCompetitionList(
            @ApiParam(value = "页码", defaultValue = "1") @RequestParam(defaultValue = "1") Integer pageNum,
            @ApiParam(value = "每页大小", defaultValue = "10") @RequestParam(defaultValue = "10") Integer pageSize,
            @ApiParam(value = "状态筛选") @RequestParam(required = false) String status,
            @ApiParam(value = "关键词搜索") @RequestParam(required = false) String keyword) {

        LambdaQueryWrapper<Competition> wrapper = new LambdaQueryWrapper<>();

        // 状态筛选
        if (status != null && !status.isEmpty()) {
            wrapper.eq(Competition::getStatus, status);
        }

        // 关键词搜索（名称、编号、简介）
        if (keyword != null && !keyword.isEmpty()) {
            wrapper.and(w -> w
                    .like(Competition::getName, keyword)
                    .or().like(Competition::getCode, keyword)
                    .or().like(Competition::getDescription, keyword)
            );
        }

        // 按创建时间倒序排列
        wrapper.orderByDesc(Competition::getCreateTime);

        // 分页查询
        Page<Competition> page = new Page<>(pageNum, pageSize);
        Page<Competition> result = competitionService.page(page, wrapper);

        PageResult<Competition> pageResult = PageResult.build(
                (int) result.getCurrent(),
                (int) result.getSize(),
                result.getTotal(),
                result.getRecords()
        );

        return Result.success(pageResult);
    }

    // ==================== 管理员接口 ====================

    /**
     * 创建竞赛
     * @param competition 竞赛信息
     * @return 创建结果
     */
    @PostMapping("/admin/competitions")
    @ApiOperation("创建竞赛")
    public Result<Boolean> createCompetition(@RequestBody Competition competition) {
        log.info("创建竞赛: name={}, code={}", competition.getName(), competition.getCode());

        boolean success = competitionService.createCompetition(competition);
        return Result.success("创建成功", success);
    }

    /**
     * 更新竞赛
     * @param competitionId 竞赛ID
     * @param competition 竞赛信息
     * @return 更新结果
     */
    @PutMapping("/admin/competitions/{competitionId}")
    @ApiOperation("更新竞赛")
    public Result<Boolean> updateCompetition(
            @ApiParam(value = "竞赛ID", required = true) @PathVariable Long competitionId,
            @RequestBody Competition competition) {

        competition.setId(competitionId);
        boolean success = competitionService.updateCompetition(competition);
        return Result.success("更新成功", success);
    }

    /**
     * 删除竞赛
     * @param competitionId 竞赛ID
     * @return 删除结果
     */
    @DeleteMapping("/admin/competitions/{competitionId}")
    @ApiOperation("删除竞赛")
    public Result<Boolean> deleteCompetition(
            @ApiParam(value = "竞赛ID", required = true) @PathVariable Long competitionId) {

        log.info("删除竞赛: competitionId={}", competitionId);

        boolean success = competitionService.deleteCompetition(competitionId);
        return Result.success("删除成功", success);
    }

    /**
     * 发布竞赛
     * @param competitionId 竞赛ID
     * @return 结果
     */
    @PostMapping("/admin/competitions/{competitionId}/publish")
    @ApiOperation("发布竞赛")
    public Result<Boolean> publishCompetition(
            @ApiParam(value = "竞赛ID", required = true) @PathVariable Long competitionId) {

        log.info("发布竞赛: competitionId={}", competitionId);

        boolean success = competitionService.publishCompetition(competitionId);
        return Result.success("发布成功", success);
    }

    /**
     * 取消竞赛
     * @param competitionId 竞赛ID
     * @return 结果
     */
    @PostMapping("/admin/competitions/{competitionId}/cancel")
    @ApiOperation("取消竞赛")
    public Result<Boolean> cancelCompetition(
            @ApiParam(value = "竞赛ID", required = true) @PathVariable Long competitionId) {

        log.info("取消竞赛: competitionId={}", competitionId);

        boolean success = competitionService.cancelCompetition(competitionId);
        return Result.success("取消成功", success);
    }

    /**
     * 开始评审
     * @param competitionId 竞赛ID
     * @return 结果
     */
    @PostMapping("/admin/competitions/{competitionId}/start-review")
    @ApiOperation("开始评审")
    public Result<Boolean> startReview(
            @ApiParam(value = "竞赛ID", required = true) @PathVariable Long competitionId) {

        log.info("开始竞赛评审: competitionId={}", competitionId);

        boolean success = competitionService.startReview(competitionId);
        return Result.success("已开始评审", success);
    }

    /**
     * 完成竞赛
     * @param competitionId 竞赛ID
     * @return 结果
     */
    @PostMapping("/admin/competitions/{competitionId}/complete")
    @ApiOperation("完成竞赛")
    public Result<Boolean> completeCompetition(
            @ApiParam(value = "竞赛ID", required = true) @PathVariable Long competitionId) {

        log.info("完成竞赛: competitionId={}", competitionId);

        boolean success = competitionService.completeCompetition(competitionId);
        return Result.success("竞赛已完成", success);
    }

    /**
     * 归档竞赛
     * @param competitionId 竞赛ID
     * @return 结果
     */
    @PostMapping("/admin/competitions/{competitionId}/archive")
    @ApiOperation("归档竞赛")
    public Result<Boolean> archiveCompetition(
            @ApiParam(value = "竞赛ID", required = true) @PathVariable Long competitionId) {

        log.info("归档竞赛: competitionId={}", competitionId);

        boolean success = competitionService.archiveCompetition(competitionId);
        return Result.success("归档成功", success);
    }

    /**
     * 获取竞赛下的作品列表
     * @param competitionId 竞赛ID
     * @return 作品列表
     */
    @GetMapping("/admin/competitions/{competitionId}/works")
    @ApiOperation("获取竞赛下的作品列表")
    public Result<List<Work>> getCompetitionWorks(
            @ApiParam(value = "竞赛ID", required = true) @PathVariable Long competitionId) {

        List<Work> works = workService.getByCompetition(competitionId);
        return Result.success(works);
    }
}
