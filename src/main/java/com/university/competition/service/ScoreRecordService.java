package com.university.competition.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.university.competition.entity.ScoreRecord;

import java.math.BigDecimal;
import java.util.List;

/**
 * 评分记录服务接口
 *
 * @author competition-system
 * @version 1.0.0
 */
public interface ScoreRecordService extends IService<ScoreRecord> {

    /**
     * 根据分配ID查询评分记录
     * @param assignmentId 分配ID
     * @return 评分记录列表
     */
    List<ScoreRecord> getByAssignment(Long assignmentId);

    /**
     * 计算作品最终得分
     * 规则：去掉一个最高分和一个最低分，然后取平均
     * @param workId 作品ID
     * @return 最终得分
     */
    BigDecimal calculateFinalScore(Long workId);

    /**
     * 批量保存评分记录
     * @param assignmentId 分配ID
     * @param workId 作品ID
     * @param judgeId 评委ID
     * @param competitionId 竞赛ID
     * @param scoreRecords 评分记录列表
     * @return 是否成功
     */
    boolean batchSave(Long assignmentId, Long workId, Long judgeId, Long competitionId, List<ScoreRecord> scoreRecords);

    /**
     * 获取作品的所有评委评分
     * @param workId 作品ID
     * @return 评分列表
     */
    List<ScoreRecord> getJudgeScoresByWork(Long workId);
}
