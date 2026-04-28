package com.university.competition.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.university.competition.common.PageResult;
import com.university.competition.common.Result;
import com.university.competition.entity.AwardRecord;
import com.university.competition.entity.Competition;
import com.university.competition.entity.Work;
import com.university.competition.service.AwardRecordService;
import com.university.competition.service.CompetitionService;
import com.university.competition.service.ScoreRecordService;
import com.university.competition.service.WorkService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiParam;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.List;

/**
 * 奖项控制器
 * 处理获奖评定相关操作
 *
 * @author competition-system
 * @version 1.0.0
 */
@Slf4j
@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
@Api(tags = "奖项管理")
public class AwardController {

    private final AwardRecordService awardRecordService;
    private final WorkService workService;
    private final CompetitionService competitionService;
    private final ScoreRecordService scoreRecordService;

    // ==================== 公开接口（查看获奖结果） ====================

    /**
     * 获取竞赛获奖结果
     * @param competitionId 竞赛ID
     * @return 获奖列表
     */
    @GetMapping("/awards/competitions/{competitionId}")
    @ApiOperation("获取竞赛获奖结果")
    public Result<List<AwardRecord>> getCompetitionAwards(
            @ApiParam(value = "竞赛ID", required = true) @PathVariable Long competitionId) {

        // 只返回已公布的获奖结果
        List<AwardRecord> awards = awardRecordService.list(
                new LambdaQueryWrapper<AwardRecord>()
                        .eq(AwardRecord::getCompetitionId, competitionId)
                        .eq(AwardRecord::getPublished, 1)
                        .orderByAsc(AwardRecord::getAwardCode)
                        .orderByAsc(AwardRecord::getRank)
        );

        return Result.success(awards);
    }

    /**
     * 获取作品的获奖情况
     * @param workId 作品ID
     * @return 获奖记录
     */
    @GetMapping("/awards/works/{workId}")
    @ApiOperation("获取作品获奖情况")
    public Result<AwardRecord> getWorkAward(
            @ApiParam(value = "作品ID", required = true) @PathVariable Long workId) {

        AwardRecord award = awardRecordService.getByWorkId(workId);
        return Result.success(award);
    }

    // ==================== 管理员接口（获奖评定） ====================

    /**
     * 自动评定获奖等级
     * @param competitionId 竞赛ID
     * @return 结果
     */
    @PostMapping("/admin/awards/auto-evaluate")
    @ApiOperation("自动评定获奖等级")
    public Result<Boolean> autoEvaluateAwards(
            @ApiParam(value = "竞赛ID", required = true) @RequestParam Long competitionId) {

        log.info("自动评定获奖等级: competitionId={}", competitionId);

        boolean success = awardRecordService.autoEvaluateAwards(competitionId);
        return Result.success("评定完成", success);
    }

    /**
     * 手动设置获奖等级
     * @param workId 作品ID
     * @param awardLevel 获奖等级名称
     * @param awardCode 获奖等级代码
     * @return 结果
     */
    @PostMapping("/admin/awards/works/{workId}")
    @ApiOperation("手动设置获奖等级")
    public Result<Boolean> setAwardManually(
            @ApiParam(value = "作品ID", required = true) @PathVariable Long workId,
            @ApiParam(value = "获奖等级名称", required = true) @RequestParam String awardLevel,
            @ApiParam(value = "获奖等级代码") @RequestParam(required = false) String awardCode) {

        log.info("手动设置获奖等级: workId={}, awardLevel={}", workId, awardLevel);

        boolean success = awardRecordService.setAwardManually(workId, awardLevel, awardCode);
        return Result.success("设置成功", success);
    }

    /**
     * 确认获奖结果
     * @param competitionId 竞赛ID
     * @return 结果
     */
    @PostMapping("/admin/awards/confirm")
    @ApiOperation("确认获奖结果")
    public Result<Boolean> confirmAwards(
            @ApiParam(value = "竞赛ID", required = true) @RequestParam Long competitionId) {

        log.info("确认获奖结果: competitionId={}", competitionId);

        boolean success = awardRecordService.confirmAwards(competitionId);
        return Result.success("确认成功", success);
    }

    /**
     * 公布获奖结果
     * @param competitionId 竞赛ID
     * @return 结果
     */
    @PostMapping("/admin/awards/publish")
    @ApiOperation("公布获奖结果")
    public Result<Boolean> publishAwards(
            @ApiParam(value = "竞赛ID", required = true) @RequestParam Long competitionId) {

        log.info("公布获奖结果: competitionId={}", competitionId);

        boolean success = awardRecordService.publishAwards(competitionId);

        // 同时更新竞赛状态为已完成
        competitionService.completeCompetition(competitionId);

        return Result.success("公布成功", success);
    }

    /**
     * 分页查询获奖记录
     * @param pageNum 页码
     * @param pageSize 每页大小
     * @param competitionId 竞赛ID筛选
     * @param awardCode 获奖等级筛选
     * @return 获奖分页列表
     */
    @GetMapping("/admin/awards")
    @ApiOperation("分页查询获奖记录")
    public Result<PageResult<AwardRecord>> getAwardList(
            @ApiParam(value = "页码", defaultValue = "1") @RequestParam(defaultValue = "1") Integer pageNum,
            @ApiParam(value = "每页大小", defaultValue = "10") @RequestParam(defaultValue = "10") Integer pageSize,
            @ApiParam(value = "竞赛ID筛选") @RequestParam(required = false) Long competitionId,
            @ApiParam(value = "获奖等级筛选") @RequestParam(required = false) String awardCode) {

        LambdaQueryWrapper<AwardRecord> wrapper = new LambdaQueryWrapper<>();

        // 竞赛ID筛选
        if (competitionId != null) {
            wrapper.eq(AwardRecord::getCompetitionId, competitionId);
        }

        // 获奖等级筛选
        if (awardCode != null && !awardCode.isEmpty()) {
            wrapper.eq(AwardRecord::getAwardCode, awardCode);
        }

        // 排序：按获奖等级升序，排名升序
        wrapper.orderByAsc(AwardRecord::getAwardCode, AwardRecord::getRank);

        // 分页查询
        Page<AwardRecord> page = new Page<>(pageNum, pageSize);
        Page<AwardRecord> result = awardRecordService.page(page, wrapper);

        PageResult<AwardRecord> pageResult = PageResult.build(
                (int) result.getCurrent(),
                (int) result.getSize(),
                result.getTotal(),
                result.getRecords()
        );

        return Result.success(pageResult);
    }

    /**
     * 计算作品最终得分（手动触发）
     * @param workId 作品ID
     * @return 最终得分
     */
    @PostMapping("/admin/awards/calculate-score/{workId}")
    @ApiOperation("计算作品最终得分")
    public Result<BigDecimal> calculateFinalScore(
            @ApiParam(value = "作品ID", required = true) @PathVariable Long workId) {

        BigDecimal finalScore = scoreRecordService.calculateFinalScore(workId);

        // 保存到作品表
        if (finalScore != null && finalScore.compareTo(BigDecimal.ZERO) > 0) {
            workService.saveFinalScore(workId, finalScore);
        }

        log.info("计算作品最终得分: workId={}, finalScore={}", workId, finalScore);

        return Result.success(finalScore);
    }

    /**
     * 批量计算竞赛下所有作品的最终得分
     * @param competitionId 竞赛ID
     * @return 结果
     */
    @PostMapping("/admin/awards/calculate-all-scores")
    @ApiOperation("批量计算作品最终得分")
    public Result<Boolean> calculateAllScores(
            @ApiParam(value = "竞赛ID", required = true) @RequestParam Long competitionId) {

        log.info("批量计算作品最终得分: competitionId={}", competitionId);

        // 获取竞赛下所有已完成评审的作品
        List<Work> works = workService.list(
                new LambdaQueryWrapper<Work>()
                        .eq(Work::getCompetitionId, competitionId)
                        .eq(Work::getStatus, "REVIEWED")
                        .or()
                        .eq(Work::getStatus, "CHECK_PASS")
        );

        for (Work work : works) {
            BigDecimal finalScore = scoreRecordService.calculateFinalScore(work.getId());
            if (finalScore != null && finalScore.compareTo(BigDecimal.ZERO) > 0) {
                workService.saveFinalScore(work.getId(), finalScore);
            }
        }

        return Result.success("计算完成", true);
    }

    /**
     * 删除获奖记录
     * @param awardId 获奖记录ID
     * @return 结果
     */
    @DeleteMapping("/admin/awards/{awardId}")
    @ApiOperation("删除获奖记录")
    public Result<Boolean> deleteAward(
            @ApiParam(value = "获奖记录ID", required = true) @PathVariable Long awardId) {

        log.info("删除获奖记录: awardId={}", awardId);

        boolean success = awardRecordService.removeById(awardId);
        return Result.success("删除成功", success);
    }
}
