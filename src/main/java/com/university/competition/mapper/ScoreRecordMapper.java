package com.university.competition.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.university.competition.entity.ScoreRecord;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.math.BigDecimal;
import java.util.List;

/**
 * 评分记录数据访问层
 *
 * @author competition-system
 * @version 1.0.0
 */
@Mapper
public interface ScoreRecordMapper extends BaseMapper<ScoreRecord> {

    /**
     * 根据分配ID查询评分记录
     * @param assignmentId 分配ID
     * @return 评分记录列表
     */
    @Select("SELECT * FROM score_record WHERE assignment_id = #{assignmentId} " +
            "AND deleted = 0 ORDER BY sort_order")
    List<ScoreRecord> selectByAssignment(@Param("assignmentId") Long assignmentId);

    /**
     * 根据作品ID查询所有评分记录
     * @param workId 作品ID
     * @return 评分记录列表
     */
    @Select("SELECT * FROM score_record WHERE work_id = #{workId} " +
            "AND deleted = 0 ORDER judge_id, sort_order")
    List<ScoreRecord> selectByWork(@Param("workId") Long workId);

    /**
     * 计算作品的平均得分
     * @param workId 作品ID
     * @return 平均得分
     */
    @Select("SELECT AVG(weighted_score) FROM score_record WHERE work_id = #{workId} AND deleted = 0")
    BigDecimal calculateAverageScore(@Param("workId") Long workId);

    /**
     * 查询作品的所有评委评分（用于计算最终得分）
     * @param workId 作品ID
     * @return 评分列表
     */
    @Select("SELECT DISTINCT judge_id, SUM(weighted_score) AS total_score FROM score_record " +
            "WHERE work_id = #{workId} AND deleted = 0 GROUP BY judge_id")
    List<ScoreRecord> selectJudgeScoresByWork(@Param("workId") Long workId);
}
