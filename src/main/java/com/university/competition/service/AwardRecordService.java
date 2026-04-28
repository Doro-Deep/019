package com.university.competition.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.university.competition.entity.AwardRecord;

import java.util.List;

/**
 * 奖项记录服务接口
 *
 * @author competition-system
 * @version 1.0.0
 */
public interface AwardRecordService extends IService<AwardRecord> {

    /**
     * 获取竞赛的奖项记录
     * @param competitionId 竞赛ID
     * @return 奖项列表
     */
    List<AwardRecord> getByCompetition(Long competitionId);

    /**
     * 获取作品的奖项记录
     * @param workId 作品ID
     * @return 奖项记录
     */
    AwardRecord getByWorkId(Long workId);

    /**
     * 自动评定获奖等级
     * 根据竞赛配置的奖项比例和作品得分进行评定
     * @param competitionId 竞赛ID
     * @return 是否成功
     */
    boolean autoEvaluateAwards(Long competitionId);

    /**
     * 手动设置获奖等级
     * @param workId 作品ID
     * @param awardLevel 获奖等级
     * @param awardCode 获奖等级代码
     * @return 是否成功
     */
    boolean setAwardManually(Long workId, String awardLevel, String awardCode);

    /**
     * 确认获奖结果
     * @param competitionId 竞赛ID
     * @return 是否成功
     */
    boolean confirmAwards(Long competitionId);

    /**
     * 公布获奖结果
     * @param competitionId 竞赛ID
     * @return 是否成功
     */
    boolean publishAwards(Long competitionId);

    /**
     * 生成证书编号
     * @param competitionId 竞赛ID
     * @param workId 作品ID
     * @return 证书编号
     */
    String generateCertificateNo(Long competitionId, Long workId);

    /**
     * 获取指定等级的获奖数量
     * @param competitionId 竞赛ID
     * @param awardCode 获奖等级代码
     * @return 数量
     */
    int countByLevel(Long competitionId, String awardCode);
}
