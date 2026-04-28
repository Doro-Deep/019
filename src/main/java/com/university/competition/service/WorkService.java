package com.university.competition.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.university.competition.entity.Work;

import java.util.List;

/**
 * 作品服务接口
 *
 * @author competition-system
 * @version 1.0.0
 */
public interface WorkService extends IService<Work> {

    /**
     * 根据作品编号查询
     * @param workCode 作品编号
     * @return 作品对象
     */
    Work getByWorkCode(String workCode);

    /**
     * 获取用户提交的作品
     * @param submitterId 提交人ID
     * @return 作品列表
     */
    List<Work> getBySubmitter(Long submitterId);

    /**
     * 获取竞赛下的作品
     * @param competitionId 竞赛ID
     * @return 作品列表
     */
    List<Work> getByCompetition(Long competitionId);

    /**
     * 获取需要评审的作品
     * @param competitionId 竞赛ID
     * @return 作品列表
     */
    List<Work> getWorksForReview(Long competitionId);

    /**
     * 创建作品（草稿）
     * @param work 作品信息
     * @return 是否成功
     */
    boolean createWork(Work work);

    /**
     * 提交作品
     * @param workId 作品ID
     * @return 是否成功
     */
    boolean submitWork(Long workId);

    /**
     * 更新作品
     * @param work 作品信息
     * @return 是否成功
     */
    boolean updateWork(Work work);

    /**
     * 删除作品
     * @param workId 作品ID
     * @return 是否成功
     */
    boolean deleteWork(Long workId);

    /**
     * 格式校验通过
     * @param workId 作品ID
     * @return 是否成功
     */
    boolean passCheck(Long workId);

    /**
     * 格式校验不通过
     * @param workId 作品ID
     * @param remark 校验不通过原因
     * @return 是否成功
     */
    boolean failCheck(Long workId, String remark);

    /**
     * 保存最终得分
     * @param workId 作品ID
     * @param finalScore 最终得分
     * @return 是否成功
     */
    boolean saveFinalScore(Long workId, java.math.BigDecimal finalScore);

    /**
     * 设置获奖等级
     * @param workId 作品ID
     * @param awardLevel 获奖等级
     * @return 是否成功
     */
    boolean setAwardLevel(Long workId, String awardLevel);

    /**
     * 归档作品
     * @param workId 作品ID
     * @return 是否成功
     */
    boolean archiveWork(Long workId);

    /**
     * 验证用户是否已提交该竞赛作品
     * @param competitionId 竞赛ID
     * @param submitterId 提交人ID
     * @return 是否存在
     */
    boolean hasSubmitted(Long competitionId, Long submitterId);

    /**
     * 生成作品编号
     * @param competitionId 竞赛ID
     * @return 作品编号
     */
    String generateWorkCode(Long competitionId);
}
