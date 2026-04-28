package com.university.competition.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.university.competition.entity.Work;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

/**
 * 作品数据访问层
 *
 * @author competition-system
 * @version 1.0.0
 */
@Mapper
public interface WorkMapper extends BaseMapper<Work> {

    /**
     * 根据作品编号查询
     * @param workCode 作品编号
     * @return 作品对象
     */
    @Select("SELECT * FROM work WHERE work_code = #{workCode} AND deleted = 0")
    Work selectByWorkCode(@Param("workCode") String workCode);

    /**
     * 查询用户提交的作品
     * @param submitterId 提交人ID
     * @return 作品列表
     */
    @Select("SELECT * FROM work WHERE submitter_id = #{submitterId} AND deleted = 0 ORDER BY create_time DESC")
    List<Work> selectBySubmitter(@Param("submitterId") Long submitterId);

    /**
     * 查询竞赛下的作品
     * @param competitionId 竞赛ID
     * @return 作品列表
     */
    @Select("SELECT * FROM work WHERE competition_id = #{competitionId} AND deleted = 0 ORDER BY create_time DESC")
    List<Work> selectByCompetition(@Param("competitionId") Long competitionId);

    /**
     * 查询需要评审的作品（校验通过且未归档）
     * @param competitionId 竞赛ID
     * @return 作品列表
     */
    @Select("SELECT * FROM work WHERE competition_id = #{competitionId} AND status = 'CHECK_PASS' " +
            "AND archived = 0 AND deleted = 0 ORDER BY create_time")
    List<Work> selectWorksForReview(@Param("competitionId") Long competitionId);

    /**
     * 查询已获奖作品
     * @param competitionId 竞赛ID
     * @return 作品列表
     */
    @Select("SELECT * FROM work WHERE competition_id = #{competitionId} AND award_level IS NOT NULL " +
            "AND deleted = 0 ORDER BY final_score DESC")
    List<Work> selectAwardedWorks(@Param("competitionId") Long competitionId);

    /**
     * 验证用户是否已提交该竞赛作品
     * @param competitionId 竞赛ID
     * @param submitterId 提交人ID
     * @return 是否存在
     */
    @Select("SELECT COUNT(*) FROM work WHERE competition_id = #{competitionId} " +
            "AND submitter_id = #{submitterId} AND deleted = 0")
    int countByCompetitionAndSubmitter(@Param("competitionId") Long competitionId, @Param("submitterId") Long submitterId);
}
