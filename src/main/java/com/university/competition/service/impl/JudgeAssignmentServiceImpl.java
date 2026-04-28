package com.university.competition.service.impl;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.university.competition.common.BusinessException;
import com.university.competition.common.Constants;
import com.university.competition.entity.JudgeAssignment;
import com.university.competition.entity.ScoreRecord;
import com.university.competition.entity.User;
import com.university.competition.entity.Work;
import com.university.competition.enums.AssignmentStatusEnum;
import com.university.competition.enums.WorkStatusEnum;
import com.university.competition.mapper.JudgeAssignmentMapper;
import com.university.competition.service.JudgeAssignmentService;
import com.university.competition.service.ScoreRecordService;
import com.university.competition.service.UserService;
import com.university.competition.service.WorkService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.*;

/**
 * 评委分配服务实现类
 *
 * @author competition-system
 * @version 1.0.0
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class JudgeAssignmentServiceImpl extends ServiceImpl<JudgeAssignmentMapper, JudgeAssignment> implements JudgeAssignmentService {

    private final JudgeAssignmentMapper judgeAssignmentMapper;
    private final WorkService workService;
    private final UserService userService;
    private final ScoreRecordService scoreRecordService;

    @Override
    public List<JudgeAssignment> getByJudge(Long judgeId) {
        return judgeAssignmentMapper.selectByJudge(judgeId);
    }

    @Override
    public List<JudgeAssignment> getByWork(Long workId) {
        return judgeAssignmentMapper.selectByWork(workId);
    }

    @Override
    public List<JudgeAssignment> getPendingByJudge(Long judgeId) {
        return judgeAssignmentMapper.selectPendingByJudge(judgeId);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean assignJudges(Long competitionId, Long workId, List<Long> judgeIds) {
        // 验证作品是否存在
        Work work = workService.getById(workId);
        if (work == null) {
            throw new BusinessException("作品不存在");
        }

        // 验证作品状态
        if (!WorkStatusEnum.CHECK_PASS.getCode().equals(work.getStatus())) {
            throw new BusinessException("只有校验通过的作品才能分配评委");
        }

        // 分配评委
        int sortOrder = 1;
        for (Long judgeId : judgeIds) {
            // 验证是否已分配
            if (isAssigned(judgeId, workId)) {
                log.warn("评委已分配该作品，跳过: judgeId={}, workId={}", judgeId, workId);
                continue;
            }

            // 验证评委是否存在
            User judge = userService.getById(judgeId);
            if (judge == null) {
                throw new BusinessException("评委不存在: " + judgeId);
            }

            // 创建分配记录
            JudgeAssignment assignment = new JudgeAssignment();
            assignment.setCompetitionId(competitionId);
            assignment.setWorkId(workId);
            assignment.setWorkCode(work.getWorkCode());
            assignment.setJudgeId(judgeId);
            assignment.setSortOrder(sortOrder++);
            assignment.setStatus(AssignmentStatusEnum.PENDING.getCode());
            assignment.setBlindReview(Constants.YES);

            save(assignment);
        }

        log.info("分配评委完成: workId={}, judgeCount={}", workId, judgeIds.size());
        return true;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean batchAssignJudges(Long competitionId, List<Long> judgeIds, Integer judgesPerWork) {
        // 获取需要评审的作品列表
        List<Work> works = workService.getWorksForReview(competitionId);
        if (works.isEmpty()) {
            throw new BusinessException("没有需要评审的作品");
        }

        // 验证评委
        if (judgeIds.isEmpty()) {
            throw new BusinessException("请选择评委");
        }

        // 每个作品分配的评委数
        int judgeCount = judgeIds.size();
        int actualJudgesPerWork = Math.min(judgesPerWork, judgeCount);

        // 为每个作品分配评委
        Random random = new Random();
        for (Work work : works) {
            // 随机选择评委
            List<Long> selectedJudges = new ArrayList<>();
            List<Long> tempJudgeIds = new ArrayList<>(judgeIds);

            for (int i = 0; i < actualJudgesPerWork && !tempJudgeIds.isEmpty(); i++) {
                int index = random.nextInt(tempJudgeIds.size());
                selectedJudges.add(tempJudgeIds.remove(index));
            }

            // 分配评委
            assignJudges(competitionId, work.getId(), selectedJudges);
        }

        log.info("批量分配评委完成: competitionId={}, workCount={}, judgeCount={}",
                competitionId, works.size(), judgeIds.size());
        return true;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean startReview(Long assignmentId) {
        JudgeAssignment assignment = getById(assignmentId);
        if (assignment == null) {
            throw new BusinessException("分配记录不存在");
        }

        // 只有待评审状态可以开始
        if (!AssignmentStatusEnum.PENDING.getCode().equals(assignment.getStatus())) {
            throw new BusinessException("只有待评审状态的作品可以开始评审");
        }

        assignment.setStatus(AssignmentStatusEnum.REVIEWING.getCode());
        boolean success = updateById(assignment);

        if (success) {
            log.info("开始评审: assignmentId={}", assignmentId);
        }
        return success;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean submitScore(Long assignmentId, BigDecimal score, String scoreDetails, String comment) {
        JudgeAssignment assignment = getById(assignmentId);
        if (assignment == null) {
            throw new BusinessException("分配记录不存在");
        }

        // 只有评审中或待评审状态可以提交
        if (!AssignmentStatusEnum.PENDING.getCode().equals(assignment.getStatus()) &&
                !AssignmentStatusEnum.REVIEWING.getCode().equals(assignment.getStatus())) {
            throw new BusinessException("该作品已完成评审");
        }

        // 解析评分详情并保存到评分记录表
        if (scoreDetails != null && !scoreDetails.isEmpty()) {
            try {
                JSONArray scoreArray = JSON.parseArray(scoreDetails);
                List<ScoreRecord> scoreRecords = new ArrayList<>();

                for (int i = 0; i < scoreArray.size(); i++) {
                    JSONObject item = scoreArray.getJSONObject(i);
                    ScoreRecord record = new ScoreRecord();
                    record.setAssignmentId(assignmentId);
                    record.setWorkId(assignment.getWorkId());
                    record.setJudgeId(assignment.getJudgeId());
                    record.setCompetitionId(assignment.getCompetitionId());
                    record.setItemName(item.getString("itemName"));
                    record.setItemCode(item.getString("itemCode"));
                    record.setWeight(item.getBigDecimal("weight"));
                    record.setMaxScore(item.getBigDecimal("maxScore"));
                    record.setScore(item.getBigDecimal("score"));
                    record.setWeightedScore(item.getBigDecimal("weightedScore"));
                    record.setSortOrder(i + 1);
                    scoreRecords.add(record);
                }

                if (!scoreRecords.isEmpty()) {
                    scoreRecordService.batchSave(
                            assignmentId,
                            assignment.getWorkId(),
                            assignment.getJudgeId(),
                            assignment.getCompetitionId(),
                            scoreRecords
                    );
                }
            } catch (Exception e) {
                log.error("解析评分详情失败", e);
                throw new BusinessException("评分详情格式错误");
            }
        }

        // 更新分配记录状态
        assignment.setScore(score);
        assignment.setScoreDetails(scoreDetails);
        assignment.setComment(comment);
        assignment.setStatus(AssignmentStatusEnum.COMPLETED.getCode());
        assignment.setScoreTime(LocalDateTime.now());

        boolean success = updateById(assignment);
        if (success) {
            log.info("提交评分成功: assignmentId={}, score={}", assignmentId, score);

            // 检查该作品的所有评委是否都已评分，如果是则计算最终得分
            calculateWorkFinalScoreIfAllJudged(assignment.getWorkId());
        }
        return success;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean abandonAssignment(Long assignmentId) {
        JudgeAssignment assignment = getById(assignmentId);
        if (assignment == null) {
            throw new BusinessException("分配记录不存在");
        }

        // 已完成的不能放弃
        if (AssignmentStatusEnum.COMPLETED.getCode().equals(assignment.getStatus())) {
            throw new BusinessException("已完成评审的不能放弃");
        }

        assignment.setStatus(AssignmentStatusEnum.ABANDONED.getCode());
        boolean success = updateById(assignment);

        if (success) {
            log.info("放弃分配: assignmentId={}", assignmentId);
        }
        return success;
    }

    @Override
    public boolean isAssigned(Long judgeId, Long workId) {
        return judgeAssignmentMapper.countByJudgeAndWork(judgeId, workId) > 0;
    }

    /**
     * 如果所有评委都已评分，则计算作品的最终得分
     * @param workId 作品ID
     */
    private void calculateWorkFinalScoreIfAllJudged(Long workId) {
        // 获取该作品的所有分配记录
        List<JudgeAssignment> assignments = getByWork(workId);
        if (assignments.isEmpty()) {
            return;
        }

        // 检查是否所有评委都已完成评分
        boolean allCompleted = assignments.stream()
                .allMatch(a -> AssignmentStatusEnum.COMPLETED.getCode().equals(a.getStatus()));

        if (allCompleted) {
            // 计算最终得分
            BigDecimal finalScore = scoreRecordService.calculateFinalScore(workId);
            workService.saveFinalScore(workId, finalScore);
            log.info("作品所有评委评分完成，计算最终得分: workId={}, finalScore={}", workId, finalScore);
        }
    }
}
