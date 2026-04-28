package com.university.competition.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.university.competition.entity.Competition;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

import java.util.List;

/**
 * 竞赛项目数据访问层
 *
 * @author competition-system
 * @version 1.0.0
 */
@Mapper
public interface CompetitionMapper extends BaseMapper<Competition> {

    /**
     * 根据竞赛编号查询
     * @param code 竞赛编号
     * @return 竞赛对象
     */
    @Select("SELECT * FROM competition WHERE code = #{code} AND deleted = 0")
    Competition selectByCode(@Param("code") String code);

    /**
     * 查询进行中的竞赛
     * @return 竞赛列表
     */
    @Select("SELECT * FROM competition WHERE status IN ('PUBLISHED', 'REGISTRATION_CLOSED', 'REVIEWING') " +
            "AND deleted = 0 ORDER BY registration_start_time DESC")
    List<Competition> selectActiveCompetitions();

    /**
     * 查询已完成的竞赛
     * @return 竞赛列表
     */
    @Select("SELECT * FROM competition WHERE status = 'COMPLETED' AND deleted = 0 ORDER BY publish_time DESC")
    List<Competition> selectCompletedCompetitions();

    /**
     * 更新报名人数
     * @param competitionId 竞赛ID
     * @return 影响行数
     */
    @Update("UPDATE competition SET participant_count = participant_count + 1 WHERE id = #{competitionId}")
    int incrementParticipantCount(@Param("competitionId") Long competitionId);

    /**
     * 验证竞赛编号是否存在
     * @param code 竞赛编号
     * @param excludeId 排除的竞赛ID
     * @return 是否存在
     */
    @Select("<script>" +
            "SELECT COUNT(*) FROM competition WHERE code = #{code} AND deleted = 0 " +
            "<if test='excludeId != null'>AND id != #{excludeId}</if>" +
            "</script>")
    int countByCode(@Param("code") String code, @Param("excludeId") Long excludeId);
}
