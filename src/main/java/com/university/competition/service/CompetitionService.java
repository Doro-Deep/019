package com.university.competition.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.university.competition.entity.Competition;

import java.util.List;

/**
 * 竞赛项目服务接口
 *
 * @author competition-system
 * @version 1.0.0
 */
public interface CompetitionService extends IService<Competition> {

    /**
     * 根据竞赛编号查询
     * @param code 竞赛编号
     * @return 竞赛对象
     */
    Competition getByCode(String code);

    /**
     * 获取进行中的竞赛
     * @return 竞赛列表
     */
    List<Competition> getActiveCompetitions();

    /**
     * 获取已完成的竞赛
     * @return 竞赛列表
     */
    List<Competition> getCompletedCompetitions();

    /**
     * 创建竞赛
     * @param competition 竞赛信息
     * @return 是否成功
     */
    boolean createCompetition(Competition competition);

    /**
     * 更新竞赛
     * @param competition 竞赛信息
     * @return 是否成功
     */
    boolean updateCompetition(Competition competition);

    /**
     * 删除竞赛
     * @param competitionId 竞赛ID
     * @return 是否成功
     */
    boolean deleteCompetition(Long competitionId);

    /**
     * 发布竞赛
     * @param competitionId 竞赛ID
     * @return 是否成功
     */
    boolean publishCompetition(Long competitionId);

    /**
     * 取消竞赛
     * @param competitionId 竞赛ID
     * @return 是否成功
     */
    boolean cancelCompetition(Long competitionId);

    /**
     * 开始评审
     * @param competitionId 竞赛ID
     * @return 是否成功
     */
    boolean startReview(Long competitionId);

    /**
     * 完成竞赛
     * @param competitionId 竞赛ID
     * @return 是否成功
     */
    boolean completeCompetition(Long competitionId);

    /**
     * 归档竞赛
     * @param competitionId 竞赛ID
     * @return 是否成功
     */
    boolean archiveCompetition(Long competitionId);

    /**
     * 验证竞赛编号是否已存在
     * @param code 竞赛编号
     * @param excludeId 排除的竞赛ID
     * @return 是否存在
     */
    boolean isCodeExists(String code, Long excludeId);

    /**
     * 生成竞赛编号
     * @return 竞赛编号
     */
    String generateCompetitionCode();
}
