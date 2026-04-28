package com.university.competition.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.university.competition.common.Result;
import com.university.competition.entity.JudgeAssignment;
import com.university.competition.entity.ScoreRecord;
import com.university.competition.entity.User;
import com.university.competition.entity.Work;
import com.university.competition.service.*;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiParam;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

/**
 * 评委控制器
 * 处理评委相关操作
 *
 * @author competition-system
 * @version 1.0.0
 */
@Slf4j
@RestController
@RequestMapping("/api/judge")
@RequiredArgsConstructor
@Api(tags = "评委管理")
public class JudgeController {

    private final JudgeAssignmentService judgeAssignmentService;
    private final ScoreRecordService scoreRecordService;
    private final WorkService workService;
    private final UserService userService;
    private final CompetitionService competitionService;

    /**
     * 获取待评审作品列表
     * @return 分配列表
     */
    @GetMapping("/assignments/pending")
    @ApiOperation("获取待评审作品列表")
    public Result<List<JudgeAssignment>> getPendingAssignments() {
        // 获取当前用户
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String username = authentication.getName();
        User user = userService.getByUsername(username);

        if (user == null) {
            return Result.unauthorized("用户不存在");
        }

        List<JudgeAssignment> assignments = judgeAssignmentService.getPendingByJudge(user.getId());
        return Result.success(assignments);
    }

    /**
     * 获取我的评审记录
     * @return 分配列表
     */
    @GetMapping("/assignments/my")
    @ApiOperation("获取我的评审记录")
    public Result<List<JudgeAssignment>> getMyAssignments() {
        // 获取当前用户
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String username = authentication.getName();
        User user = userService.getByUsername(username);

        if (user == null) {
            return Result.unauthorized("用户不存在");
        }

        List<JudgeAssignment> assignments = judgeAssignmentService.getByJudge(user.getId());
        return Result.success(assignments);
    }

    /**
     * 获取分配详情
     * @param assignmentId 分配ID
     * @return 分配详情
     */
    @GetMapping("/assignments/{assignmentId}")
    @ApiOperation("获取分配详情")
    public Result<JudgeAssignment> getAssignment(
            @ApiParam(value = "分配ID", required = true) @PathVariable Long assignmentId) {

        // 验证分配归属
        JudgeAssignment assignment = judgeAssignmentService.getById(assignmentId);
        if (assignment == null) {
            return Result.error("分配记录不存在");
        }

        // 获取当前用户
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String username = authentication.getName();
        User user = userService.getByUsername(username);

        if (user == null || !user.getId().equals(assignment.getJudgeId())) {
            return Result.forbidden("没有权限访问该分配记录");
        }

        return Result.success(assignment);
    }

    /**
     * 开始评审
     * @param assignmentId 分配ID
     * @return 结果
     */
    @PostMapping("/assignments/{assignmentId}/start")
    @ApiOperation("开始评审")
    public Result<Boolean> startReview(
            @ApiParam(value = "分配ID", required = true) @PathVariable Long assignmentId) {

        // 验证分配归属
        JudgeAssignment assignment = judgeAssignmentService.getById(assignmentId);
        if (assignment == null) {
            return Result.error("分配记录不存在");
        }

        // 获取当前用户
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String username = authentication.getName();
        User user = userService.getByUsername(username);

        if (user == null || !user.getId().equals(assignment.getJudgeId())) {
            return Result.forbidden("没有权限评审该作品");
        }

        log.info("开始评审: assignmentId={}, judgeId={}", assignmentId, user.getId());

        boolean success = judgeAssignmentService.startReview(assignmentId);
        return Result.success("开始评审", success);
    }

    /**
     * 提交评分
     * @param assignmentId 分配ID
     * @param scoreData 评分数据
     * @return 结果
     */
    @PostMapping("/assignments/{assignmentId}/submit-score")
    @ApiOperation("提交评分")
    public Result<Boolean> submitScore(
            @ApiParam(value = "分配ID", required = true) @PathVariable Long assignmentId,
            @RequestBody Map<String, Object> scoreData) {

        // 验证分配归属
        JudgeAssignment assignment = judgeAssignmentService.getById(assignmentId);
        if (assignment == null) {
            return Result.error("分配记录不存在");
        }

        // 获取当前用户
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String username = authentication.getName();
        User user = userService.getByUsername(username);

        if (user == null || !user.getId().equals(assignment.getJudgeId())) {
            return Result.forbidden("没有权限评分该作品");
        }

        // 解析评分数据
        BigDecimal score = scoreData.get("score") != null
                ? new BigDecimal(scoreData.get("score").toString())
                : BigDecimal.ZERO;
        String scoreDetails = scoreData.get("scoreDetails") != null
                ? scoreData.get("scoreDetails").toString()
                : null;
        String comment = scoreData.get("comment") != null
                ? scoreData.get("comment").toString()
                : null;

        log.info("提交评分: assignmentId={}, judgeId={}, score={}", assignmentId, user.getId(), score);

        boolean success = judgeAssignmentService.submitScore(assignmentId, score, scoreDetails, comment);
        return Result.success("评分提交成功", success);
    }

    /**
     * 获取评分记录
     * @param assignmentId 分配ID
     * @return 评分记录列表
     */
    @GetMapping("/assignments/{assignmentId}/scores")
    @ApiOperation("获取评分记录")
    public Result<List<ScoreRecord>> getScoreRecords(
            @ApiParam(value = "分配ID", required = true) @PathVariable Long assignmentId) {

        // 验证分配归属
        JudgeAssignment assignment = judgeAssignmentService.getById(assignmentId);
        if (assignment == null) {
            return Result.error("分配记录不存在");
        }

        // 获取当前用户
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String username = authentication.getName();
        User user = userService.getByUsername(username);

        if (user == null || !user.getId().equals(assignment.getJudgeId())) {
            return Result.forbidden("没有权限访问该评分记录");
        }

        List<ScoreRecord> records = scoreRecordService.getByAssignment(assignmentId);
        return Result.success(records);
    }

    // ==================== 管理员接口（分配评委） ====================

    /**
     * 为作品分配评委
     * @param workId 作品ID
     * @param judgeIds 评委ID列表
     * @return 结果
     */
    @PostMapping("/admin/assign/works/{workId}")
    @ApiOperation("为作品分配评委")
    public Result<Boolean> assignJudgesToWork(
            @ApiParam(value = "作品ID", required = true) @PathVariable Long workId,
            @ApiParam(value = "评委ID列表", required = true) @RequestBody List<Long> judgeIds) {

        Work work = workService.getById(workId);
        if (work == null) {
            return Result.error("作品不存在");
        }

        log.info("为作品分配评委: workId={}, judgeIds={}", workId, judgeIds);

        boolean success = judgeAssignmentService.assignJudges(work.getCompetitionId(), workId, judgeIds);
        return Result.success("分配成功", success);
    }

    /**
     * 批量分配评委
     * @param competitionId 竞赛ID
     * @param judgeIds 评委ID列表
     * @param judgesPerWork 每个作品分配评委数
     * @return 结果
     */
    @PostMapping("/admin/assign/batch")
    @ApiOperation("批量分配评委")
    public Result<Boolean> batchAssignJudges(
            @ApiParam(value = "竞赛ID", required = true) @RequestParam Long competitionId,
            @ApiParam(value = "评委ID列表", required = true) @RequestBody List<Long> judgeIds,
            @ApiParam(value = "每个作品分配评委数", defaultValue = "3") @RequestParam(defaultValue = "3") Integer judgesPerWork) {

        log.info("批量分配评委: competitionId={}, judgeIds={}, judgesPerWork={}",
                competitionId, judgeIds, judgesPerWork);

        boolean success = judgeAssignmentService.batchAssignJudges(competitionId, judgeIds, judgesPerWork);
        return Result.success("批量分配成功", success);
    }

    /**
     * 获取作品的评委分配列表
     * @param workId 作品ID
     * @return 分配列表
     */
    @GetMapping("/admin/assign/works/{workId}")
    @ApiOperation("获取作品的评委分配列表")
    public Result<List<JudgeAssignment>> getWorkAssignments(
            @ApiParam(value = "作品ID", required = true) @PathVariable Long workId) {

        List<JudgeAssignment> assignments = judgeAssignmentService.getByWork(workId);
        return Result.success(assignments);
    }

    /**
     * 获取竞赛的评委分配列表
     * @param competitionId 竞赛ID
     * @return 分配列表
     */
    @GetMapping("/admin/assign/competitions/{competitionId}")
    @ApiOperation("获取竞赛的评委分配列表")
    public Result<List<JudgeAssignment>> getCompetitionAssignments(
            @ApiParam(value = "竞赛ID", required = true) @PathVariable Long competitionId) {

        List<JudgeAssignment> assignments = judgeAssignmentService.list(
                new LambdaQueryWrapper<JudgeAssignment>()
                        .eq(JudgeAssignment::getCompetitionId, competitionId)
                        .orderByAsc(JudgeAssignment::getWorkId, JudgeAssignment::getSortOrder)
        );
        return Result.success(assignments);
    }
}
