package com.university.competition.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.university.competition.common.PageResult;
import com.university.competition.common.Result;
import com.university.competition.entity.User;
import com.university.competition.entity.Work;
import com.university.competition.entity.WorkAttachment;
import com.university.competition.service.UserService;
import com.university.competition.service.WorkAttachmentService;
import com.university.competition.service.WorkService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiParam;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

/**
 * 作品控制器
 * 处理作品相关操作
 *
 * @author competition-system
 * @version 1.0.0
 */
@Slf4j
@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
@Api(tags = "作品管理")
public class WorkController {

    private final WorkService workService;
    private final WorkAttachmentService workAttachmentService;
    private final UserService userService;

    // ==================== 参赛者接口 ====================

    /**
     * 获取当前用户的作品列表
     * @return 作品列表
     */
    @GetMapping("/student/works/my")
    @ApiOperation("获取我的作品列表")
    public Result<List<Work>> getMyWorks() {
        // 获取当前用户
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String username = authentication.getName();
        User user = userService.getByUsername(username);

        if (user == null) {
            return Result.unauthorized("用户不存在");
        }

        List<Work> works = workService.getBySubmitter(user.getId());
        return Result.success(works);
    }

    /**
     * 创建作品（草稿）
     * @param work 作品信息
     * @return 创建结果
     */
    @PostMapping("/student/works")
    @ApiOperation("创建作品")
    public Result<Work> createWork(@RequestBody Work work) {
        // 获取当前用户
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String username = authentication.getName();
        User user = userService.getByUsername(username);

        if (user == null) {
            return Result.unauthorized("用户不存在");
        }

        // 设置提交人
        work.setSubmitterId(user.getId());

        log.info("创建作品: competitionId={}, submitterId={}", work.getCompetitionId(), user.getId());

        boolean success = workService.createWork(work);
        if (success) {
            return Result.success("创建成功", work);
        }
        return Result.error("创建失败");
    }

    /**
     * 更新作品
     * @param workId 作品ID
     * @param work 作品信息
     * @return 更新结果
     */
    @PutMapping("/student/works/{workId}")
    @ApiOperation("更新作品")
    public Result<Boolean> updateWork(
            @ApiParam(value = "作品ID", required = true) @PathVariable Long workId,
            @RequestBody Work work) {

        // 验证作品归属
        Work existing = workService.getById(workId);
        if (existing == null) {
            return Result.error("作品不存在");
        }

        // 获取当前用户
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String username = authentication.getName();
        User user = userService.getByUsername(username);

        if (user == null || !user.getId().equals(existing.getSubmitterId())) {
            return Result.forbidden("没有权限修改该作品");
        }

        work.setId(workId);
        boolean success = workService.updateWork(work);
        return Result.success("更新成功", success);
    }

    /**
     * 删除作品
     * @param workId 作品ID
     * @return 删除结果
     */
    @DeleteMapping("/student/works/{workId}")
    @ApiOperation("删除作品")
    public Result<Boolean> deleteWork(
            @ApiParam(value = "作品ID", required = true) @PathVariable Long workId) {

        // 验证作品归属
        Work existing = workService.getById(workId);
        if (existing == null) {
            return Result.error("作品不存在");
        }

        // 获取当前用户
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String username = authentication.getName();
        User user = userService.getByUsername(username);

        if (user == null || !user.getId().equals(existing.getSubmitterId())) {
            return Result.forbidden("没有权限删除该作品");
        }

        boolean success = workService.deleteWork(workId);
        return Result.success("删除成功", success);
    }

    /**
     * 提交作品
     * @param workId 作品ID
     * @return 提交结果
     */
    @PostMapping("/student/works/{workId}/submit")
    @ApiOperation("提交作品")
    public Result<Boolean> submitWork(
            @ApiParam(value = "作品ID", required = true) @PathVariable Long workId) {

        // 验证作品归属
        Work existing = workService.getById(workId);
        if (existing == null) {
            return Result.error("作品不存在");
        }

        // 获取当前用户
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String username = authentication.getName();
        User user = userService.getByUsername(username);

        if (user == null || !user.getId().equals(existing.getSubmitterId())) {
            return Result.forbidden("没有权限提交该作品");
        }

        boolean success = workService.submitWork(workId);
        return Result.success("提交成功", success);
    }

    /**
     * 上传作品附件
     * @param workId 作品ID
     * @param files 文件列表
     * @return 上传结果
     */
    @PostMapping("/student/works/{workId}/attachments")
    @ApiOperation("上传作品附件")
    public Result<List<WorkAttachment>> uploadAttachments(
            @ApiParam(value = "作品ID", required = true) @PathVariable Long workId,
            @ApiParam(value = "文件列表", required = true) @RequestParam("files") List<MultipartFile> files) {

        // 验证作品归属
        Work existing = workService.getById(workId);
        if (existing == null) {
            return Result.error("作品不存在");
        }

        // 获取当前用户
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String username = authentication.getName();
        User user = userService.getByUsername(username);

        if (user == null || !user.getId().equals(existing.getSubmitterId())) {
            return Result.forbidden("没有权限上传附件");
        }

        List<WorkAttachment> attachments = workAttachmentService.batchUploadFiles(files, workId, existing.getCompetitionId());
        return Result.success("上传成功", attachments);
    }

    /**
     * 获取作品附件列表
     * @param workId 作品ID
     * @return 附件列表
     */
    @GetMapping("/works/{workId}/attachments")
    @ApiOperation("获取作品附件列表")
    public Result<List<WorkAttachment>> getWorkAttachments(
            @ApiParam(value = "作品ID", required = true) @PathVariable Long workId) {

        List<WorkAttachment> attachments = workAttachmentService.getByWorkId(workId);
        return Result.success(attachments);
    }

    /**
     * 删除作品附件
     * @param attachmentId 附件ID
     * @return 删除结果
     */
    @DeleteMapping("/student/works/attachments/{attachmentId}")
    @ApiOperation("删除作品附件")
    public Result<Boolean> deleteAttachment(
            @ApiParam(value = "附件ID", required = true) @PathVariable Long attachmentId) {

        WorkAttachment attachment = workAttachmentService.getById(attachmentId);
        if (attachment == null) {
            return Result.error("附件不存在");
        }

        // 验证作品归属
        Work work = workService.getById(attachment.getWorkId());
        if (work == null) {
            return Result.error("作品不存在");
        }

        // 获取当前用户
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String username = authentication.getName();
        User user = userService.getByUsername(username);

        if (user == null || !user.getId().equals(work.getSubmitterId())) {
            return Result.forbidden("没有权限删除该附件");
        }

        boolean success = workAttachmentService.deleteAttachment(attachmentId);
        return Result.success("删除成功", success);
    }

    // ==================== 管理员接口 ====================

    /**
     * 分页查询作品列表
     * @param pageNum 页码
     * @param pageSize 每页大小
     * @param competitionId 竞赛ID筛选
     * @param status 状态筛选
     * @return 作品分页列表
     */
    @GetMapping("/admin/works")
    @ApiOperation("分页查询作品列表")
    public Result<PageResult<Work>> getWorkList(
            @ApiParam(value = "页码", defaultValue = "1") @RequestParam(defaultValue = "1") Integer pageNum,
            @ApiParam(value = "每页大小", defaultValue = "10") @RequestParam(defaultValue = "10") Integer pageSize,
            @ApiParam(value = "竞赛ID筛选") @RequestParam(required = false) Long competitionId,
            @ApiParam(value = "状态筛选") @RequestParam(required = false) String status) {

        LambdaQueryWrapper<Work> wrapper = new LambdaQueryWrapper<>();

        // 竞赛ID筛选
        if (competitionId != null) {
            wrapper.eq(Work::getCompetitionId, competitionId);
        }

        // 状态筛选
        if (status != null && !status.isEmpty()) {
            wrapper.eq(Work::getStatus, status);
        }

        // 按创建时间倒序排列
        wrapper.orderByDesc(Work::getCreateTime);

        // 分页查询
        Page<Work> page = new Page<>(pageNum, pageSize);
        Page<Work> result = workService.page(page, wrapper);

        PageResult<Work> pageResult = PageResult.build(
                (int) result.getCurrent(),
                (int) result.getSize(),
                result.getTotal(),
                result.getRecords()
        );

        return Result.success(pageResult);
    }

    /**
     * 获取作品详情
     * @param workId 作品ID
     * @return 作品详情
     */
    @GetMapping("/works/{workId}")
    @ApiOperation("获取作品详情")
    public Result<Work> getWorkById(
            @ApiParam(value = "作品ID", required = true) @PathVariable Long workId) {

        Work work = workService.getById(workId);
        if (work == null) {
            return Result.error("作品不存在");
        }
        return Result.success(work);
    }

    /**
     * 格式校验通过
     * @param workId 作品ID
     * @return 结果
     */
    @PostMapping("/admin/works/{workId}/check-pass")
    @ApiOperation("格式校验通过")
    public Result<Boolean> checkPass(
            @ApiParam(value = "作品ID", required = true) @PathVariable Long workId) {

        log.info("作品格式校验通过: workId={}", workId);

        boolean success = workService.passCheck(workId);
        return Result.success("校验通过", success);
    }

    /**
     * 格式校验不通过
     * @param workId 作品ID
     * @param remark 不通过原因
     * @return 结果
     */
    @PostMapping("/admin/works/{workId}/check-fail")
    @ApiOperation("格式校验不通过")
    public Result<Boolean> checkFail(
            @ApiParam(value = "作品ID", required = true) @PathVariable Long workId,
            @ApiParam(value = "不通过原因") @RequestParam(required = false) String remark) {

        log.info("作品格式校验不通过: workId={}, remark={}", workId, remark);

        boolean success = workService.failCheck(workId, remark);
        return Result.success("校验不通过", success);
    }

    /**
     * 获取需要评审的作品列表
     * @param competitionId 竞赛ID
     * @return 作品列表
     */
    @GetMapping("/admin/works/for-review")
    @ApiOperation("获取需要评审的作品列表")
    public Result<List<Work>> getWorksForReview(
            @ApiParam(value = "竞赛ID", required = true) @RequestParam Long competitionId) {

        List<Work> works = workService.getWorksForReview(competitionId);
        return Result.success(works);
    }
}
