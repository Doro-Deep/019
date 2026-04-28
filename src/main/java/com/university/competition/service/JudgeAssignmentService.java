package com.university.competition.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.university.competition.entity.JudgeAssignment;

import java.util.List;

/**
 * 评委分配服务接口
 *
 * @author competition-system
 * @version 1.0.0
 */
public interface JudgeAssignmentService extends IService<JudgeAssignment> {

    /**
     * 获取评委的分配列表
     * @param judgeId 评委ID
     * @return 分配列表
     */
    List<JudgeAssignment> getByJudge(Long judgeId);

    /**
     * 获取作品的分配列表
     * @param workId 作品ID
     * @return 分配列表
     */
    List<JudgeAssignment> getByWork(Long workId);

    /**
     * 获取评委待评审的作品
     * @param judgeId 评委ID
     * @return 分配列表
     */
    List<JudgeAssignment> getPendingByJudge(Long judgeId);

    /**
     * 分配评委给作品
     * @param competitionId 竞赛ID
     * @param workId 作品ID
     * @param judgeIds 评委ID列表
     * @return 是否成功
     */
    boolean assignJudges(Long competitionId, Long workId, List<Long> judgeIds);

    /**
     * 批量分配评委（为竞赛下所有作品分配评委）
     * @param competitionId 竞赛ID
     * @param judgeIds 评委ID列表
     * @param judgesPerWork 每个作品分配评委数
     * @return 是否成功
     */
    boolean batchAssignJudges(Long competitionId, List<Long> judgeIds, Integer judgesPerWork);

    /**
     * 开始评审
     * @param assignmentId 分配ID
     * @return 是否成功
     */
    boolean startReview(Long assignmentId);

    /**
     * 提交评分
     * @param assignmentId 分配ID
     * @param score 总分
     * @param scoreDetails 评分详情（JSON）
     * @param comment 评语
     * @return 是否成功
     */
    boolean submitScore(Long assignmentId, java.math.BigDecimal score, String scoreDetails, String comment);

    /**
     * 取消分配
     * @param assignmentId 分配ID
     * @return 是否成功
     */
    boolean abandonAssignment(Long assignmentId);

    /**
     * 验证评委是否已分配该作品
     * @param judgeId 评委ID
     * @param workId 作品ID
     * @return 是否存在
     */
    boolean isAssigned(Long judgeId, Long workId);
}
