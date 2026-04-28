package com.university.competition.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.university.competition.entity.ScoreRecord;
import com.university.competition.mapper.ScoreRecordMapper;
import com.university.competition.service.ScoreRecordService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 评分记录服务实现类
 *
 * 评分规则说明：
 * 1. 每个评委对作品进行分项打分
 * 2. 每个分项根据权重计算加权得分
 * 3. 同一作品可能有多个评委评分
 * 4. 最终得分计算规则：去掉一个最高分和一个最低分，然后取平均
 *
 * @author competition-system
 * @version 1.0.0
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class ScoreRecordServiceImpl extends ServiceImpl<ScoreRecordMapper, ScoreRecord> implements ScoreRecordService {

    private final ScoreRecordMapper scoreRecordMapper;

    @Override
    public List<ScoreRecord> getByAssignment(Long assignmentId) {
        return scoreRecordMapper.selectByAssignment(assignmentId);
    }

    @Override
    public BigDecimal calculateFinalScore(Long workId) {
        // 获取该作品的所有评委评分（每个评委一个总分）
        List<ScoreRecord> judgeScores = getJudgeScoresByWork(workId);
        if (judgeScores.isEmpty()) {
            return BigDecimal.ZERO;
        }

        // 提取所有评委的总分
        List<BigDecimal> scores = judgeScores.stream()
                .map(ScoreRecord::getWeightedScore)
                .filter(s -> s != null)
                .collect(Collectors.toList());

        if (scores.isEmpty()) {
            return BigDecimal.ZERO;
        }

        // 如果评分人数小于等于2，直接取平均
        if (scores.size() <= 2) {
            BigDecimal sum = scores.stream()
                    .reduce(BigDecimal.ZERO, BigDecimal::add);
            return sum.divide(BigDecimal.valueOf(scores.size()), 2, RoundingMode.HALF_UP);
        }

        // 排序，去掉一个最高分和一个最低分
        Collections.sort(scores);
        List<BigDecimal> trimmedScores = scores.subList(1, scores.size() - 1);

        // 计算平均值
        BigDecimal sum = trimmedScores.stream()
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        BigDecimal average = sum.divide(BigDecimal.valueOf(trimmedScores.size()), 2, RoundingMode.HALF_UP);

        log.info("计算作品最终得分: workId={}, totalScores={}, trimmedScores={}, average={}",
                workId, scores.size(), trimmedScores.size(), average);

        return average;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean batchSave(Long assignmentId, Long workId, Long judgeId, Long competitionId, List<ScoreRecord> scoreRecords) {
        // 先删除该分配ID下的旧记录
        remove(new com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper<ScoreRecord>()
                .eq(ScoreRecord::getAssignmentId, assignmentId));

        // 批量保存新记录
        boolean success = saveBatch(scoreRecords);
        if (success) {
            log.info("批量保存评分记录成功: assignmentId={}, count={}", assignmentId, scoreRecords.size());
        }
        return success;
    }

    @Override
    public List<ScoreRecord> getJudgeScoresByWork(Long workId) {
        return scoreRecordMapper.selectJudgeScoresByWork(workId);
    }
}
