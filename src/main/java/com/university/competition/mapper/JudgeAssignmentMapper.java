package com.university.competition.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.university.competition.entity.JudgeAssignment;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

/**
 * 评委分配数据访问层
 *
 * @author competition-system
 * @version 1.0.0
 */
@Mapper
public interface JudgeAssignmentMapper extends BaseMapper<JudgeAssignment> {

    /**
     * 查询评委的分配列表
     * @param judgeId 评委ID
     * @return 分配列表
     */
    @Select("SELECT ja.*, c.name AS competition_name, w.title AS work_title " +
            "FROM judge_assignment ja " +
            "LEFT JOIN competition c ON ja.competition_id = c.id " +
            "LEFT JOIN work w ON ja.work_id = w.id " +
            "WHERE ja.judge_id = #{judgeId} AND ja.deleted = 0 " +
            "ORDER BY ja.create_time DESC")
    List<JudgeAssignment> selectByJudge(@Param("judgeId") Long judgeId);

    /**
     * 查询作品的分配列表
     * @param workId 作品ID
     * @return 分配列表
     */
    @Select("SELECT ja.*, u.real_name AS judge_name, u.department AS judge_department " +
            "FROM judge_assignment ja " +
            "LEFT JOIN sys_user u ON ja.judge_id = u.id " +
            "WHERE ja.work_id = #{workId} AND ja.deleted = 0 " +
            "ORDER BY ja.sort_order")
    List<JudgeAssignment> selectByWork(@Param("workId") Long workId);

    /**
     * 查询竞赛的分配列表
     * @param competitionId 竞赛ID
     * @return 分配列表
     */
    @Select("SELECT * FROM judge_assignment WHERE competition_id = #{competitionId} " +
            "AND deleted = 0 ORDER BY work_id, sort_order")
    List<JudgeAssignment> selectByCompetition(@Param("competitionId") Long competitionId);

    /**
     * 查询待评审的作品
     * @param judgeId 评委ID
     * @return 分配列表
     */
    @Select("SELECT * FROM judge_assignment WHERE judge_id = #{judgeId} " +
            "AND status = 'PENDING' AND deleted = 0 ORDER BY create_time")
    List<JudgeAssignment> selectPendingByJudge(@Param("judgeId") Long judgeId);

    /**
     * 验证评委是否已分配该作品
     * @param judgeId 评委ID
     * @param workId 作品ID
     * @return 是否存在
     */
    @Select("SELECT COUNT(*) FROM judge_assignment WHERE judge_id = #{judgeId} " +
            "AND work_id = #{workId} AND deleted = 0")
    int countByJudgeAndWork(@Param("judgeId") Long judgeId, @Param("workId") Long workId);
}
