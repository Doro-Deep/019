package com.university.competition.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.university.competition.entity.AwardRecord;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

/**
 * 奖项记录数据访问层
 *
 * @author competition-system
 * @version 1.0.0
 */
@Mapper
public interface AwardRecordMapper extends BaseMapper<AwardRecord> {

    /**
     * 根据竞赛ID查询奖项记录
     * @param competitionId 竞赛ID
     * @return 奖项列表
     */
    @Select("SELECT * FROM award_record WHERE competition_id = #{competitionId} " +
            "AND deleted = 0 ORDER BY final_score DESC")
    List<AwardRecord> selectByCompetition(@Param("competitionId") Long competitionId);

    /**
     * 根据作品ID查询奖项记录
     * @param workId 作品ID
     * @return 奖项记录
     */
    @Select("SELECT * FROM award_record WHERE work_id = #{workId} AND deleted = 0")
    AwardRecord selectByWorkId(@Param("workId") Long workId);

    /**
     * 查询指定等级的获奖作品数量
     * @param competitionId 竞赛ID
     * @param awardCode 获奖等级代码
     * @return 数量
     */
    @Select("SELECT COUNT(*) FROM award_record WHERE competition_id = #{competitionId} " +
            "AND award_code = #{awardCode} AND deleted = 0")
    int countByCompetitionAndLevel(@Param("competitionId") Long competitionId, @Param("awardCode") String awardCode);
}
