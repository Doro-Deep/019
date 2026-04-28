package com.university.competition.service.impl;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.university.competition.common.BusinessException;
import com.university.competition.common.Constants;
import com.university.competition.entity.*;
import com.university.competition.enums.AwardLevelEnum;
import com.university.competition.mapper.AwardRecordMapper;
import com.university.competition.service.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.stream.Collectors;

/**
 * 奖项记录服务实现类
 *
 * 获奖评定规则：
 * 1. 所有评审完成后，根据作品最终得分进行排序
 * 2. 根据竞赛配置的奖项比例自动计算各等级获奖名额
 * 3. 支持手动调整获奖结果
 * 4. 确认后生成证书编号
 *
 * @author competition-system
 * @version 1.0.0
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class AwardRecordServiceImpl extends ServiceImpl<AwardRecordMapper, AwardRecord> implements AwardRecordService {

    private final AwardRecordMapper awardRecordMapper;
    private final WorkService workService;
    private final CompetitionService competitionService;
    private final ScoreRecordService scoreRecordService;

    @Override
    public List<AwardRecord> getByCompetition(Long competitionId) {
        return awardRecordMapper.selectByCompetition(competitionId);
    }

    @Override
    public AwardRecord getByWorkId(Long workId) {
        return awardRecordMapper.selectByWorkId(workId);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean autoEvaluateAwards(Long competitionId) {
        // 验证竞赛是否存在
        Competition competition = competitionService.getById(competitionId);
        if (competition == null) {
            throw new BusinessException("竞赛不存在");
        }

        // 获取该竞赛下已评审的作品（按得分降序排列）
        List<Work> works = workService.list(new LambdaQueryWrapper<Work>()
                .eq(Work::getCompetitionId, competitionId)
                .isNotNull(Work::getFinalScore)
                .orderByDesc(Work::getFinalScore));

        if (works.isEmpty()) {
            throw new BusinessException("没有已评审的作品");
        }

        // 解析奖项配置
        List<AwardConfig> awardConfigs = parseAwardSettings(competition.getAwardSettings());
        if (awardConfigs.isEmpty()) {
            throw new BusinessException("奖项配置为空");
        }

        // 计算每个奖项的名额
        int totalWorks = works.size();
        Map<String, Integer> awardCountMap = calculateAwardCounts(awardConfigs, totalWorks);

        // 删除旧的获奖记录
        remove(new LambdaQueryWrapper<AwardRecord>()
                .eq(AwardRecord::getCompetitionId, competitionId));

        // 按排名分配奖项
        int currentRank = 1;
        int processedCount = 0;
        Map<String, Integer> currentCountMap = new HashMap<>();

        // 初始化计数
        for (String awardCode : awardCountMap.keySet()) {
            currentCountMap.put(awardCode, 0);
        }

        // 为每个作品分配奖项
        for (int i = 0; i < works.size(); i++) {
            Work work = works.get(i);

            // 处理并列排名
            if (i > 0) {
                Work prevWork = works.get(i - 1);
                if (work.getFinalScore().compareTo(prevWork.getFinalScore()) != 0) {
                    currentRank = i + 1;
                }
            }

            // 确定奖项等级
            String awardLevel = null;
            String awardCode = null;

            for (AwardConfig config : awardConfigs) {
                String code = config.getCode();
                int maxCount = awardCountMap.get(code);
                int currentCount = currentCountMap.get(code);

                if (currentCount < maxCount) {
                    // 检查是否需要分配到该等级
                    // 策略：按顺序分配，填满一个等级再到下一个
                    if (processedCount < getCumulativeCount(awardConfigs, awardCountMap, code)) {
                        awardLevel = config.getName();
                        awardCode = code;
                        currentCountMap.put(code, currentCount + 1);
                        processedCount++;
                        break;
                    }
                }
            }

            // 如果没有奖项名额了，分配优秀奖或不获奖
            if (awardLevel == null) {
                // 检查是否有优秀奖配置
                AwardConfig excellenceConfig = awardConfigs.stream()
                        .filter(c -> AwardLevelEnum.EXCELLENCE.getCode().equals(c.getCode()))
                        .findFirst().orElse(null);

                if (excellenceConfig != null) {
                    int excellenceMax = awardCountMap.getOrDefault(excellenceConfig.getCode(), 0);
                    int excellenceCurrent = currentCountMap.getOrDefault(excellenceConfig.getCode(), 0);
                    if (excellenceCurrent < excellenceMax) {
                        awardLevel = excellenceConfig.getName();
                        awardCode = excellenceConfig.getCode();
                        currentCountMap.put(excellenceConfig.getCode(), excellenceCurrent + 1);
                    }
                }
            }

            // 创建获奖记录
            if (awardLevel != null) {
                AwardRecord record = new AwardRecord();
                record.setCompetitionId(competitionId);
                record.setWorkId(work.getId());
                record.setWorkTitle(work.getTitle());
                record.setWorkCode(work.getWorkCode());
                record.setAwardLevel(awardLevel);
                record.setAwardCode(awardCode);
                record.setRank(currentRank);
                record.setFinalScore(work.getFinalScore());
                record.setStatus("PENDING");
                record.setPublished(Constants.NO);

                save(record);

                // 更新作品的获奖等级
                workService.setAwardLevel(work.getId(), awardLevel);
            }
        }

        log.info("自动评定获奖等级完成: competitionId={}, workCount={}", competitionId, works.size());
        return true;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean setAwardManually(Long workId, String awardLevel, String awardCode) {
        Work work = workService.getById(workId);
        if (work == null) {
            throw new BusinessException("作品不存在");
        }

        // 检查是否已有获奖记录
        AwardRecord existing = getByWorkId(workId);
        if (existing == null) {
            // 创建新记录
            existing = new AwardRecord();
            existing.setCompetitionId(work.getCompetitionId());
            existing.setWorkId(workId);
            existing.setWorkTitle(work.getTitle());
            existing.setWorkCode(work.getWorkCode());
            existing.setFinalScore(work.getFinalScore());
            existing.setStatus("PENDING");
            existing.setPublished(Constants.NO);
        }

        existing.setAwardLevel(awardLevel);
        existing.setAwardCode(awardCode);

        if (existing.getId() == null) {
            save(existing);
        } else {
            updateById(existing);
        }

        // 更新作品的获奖等级
        workService.setAwardLevel(workId, awardLevel);

        log.info("手动设置获奖等级: workId={}, awardLevel={}", workId, awardLevel);
        return true;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean confirmAwards(Long competitionId) {
        List<AwardRecord> records = getByCompetition(competitionId);
        for (AwardRecord record : records) {
            record.setStatus("CONFIRMED");
            // 生成证书编号
            record.setCertificateNo(generateCertificateNo(competitionId, record.getWorkId()));
        }
        updateBatchById(records);

        log.info("确认获奖结果: competitionId={}", competitionId);
        return true;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean publishAwards(Long competitionId) {
        List<AwardRecord> records = getByCompetition(competitionId);
        for (AwardRecord record : records) {
            record.setStatus("PUBLISHED");
            record.setPublished(Constants.YES);
            record.setPublishTime(LocalDateTime.now());
        }
        updateBatchById(records);

        log.info("公布获奖结果: competitionId={}", competitionId);
        return true;
    }

    @Override
    public String generateCertificateNo(Long competitionId, Long workId) {
        // 格式: CERT + 年份 + 竞赛ID后4位 + 作品ID后4位 + 随机码
        String year = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy"));
        String compPart = String.format("%04d", competitionId % 10000);
        String workPart = String.format("%04d", workId % 10000);
        String randomPart = UUID.randomUUID().toString().substring(0, 4).toUpperCase();
        return "CERT" + year + compPart + workPart + randomPart;
    }

    @Override
    public int countByLevel(Long competitionId, String awardCode) {
        return awardRecordMapper.countByCompetitionAndLevel(competitionId, awardCode);
    }

    /**
     * 解析奖项配置
     * @param awardSettings JSON格式的奖项配置
     * @return 奖项配置列表
     */
    private List<AwardConfig> parseAwardSettings(String awardSettings) {
        List<AwardConfig> configs = new ArrayList<>();

        if (awardSettings == null || awardSettings.isEmpty()) {
            // 返回默认配置
            configs.add(new AwardConfig(AwardLevelEnum.SPECIAL.getCode(), "特等奖", 0.02));
            configs.add(new AwardConfig(AwardLevelEnum.FIRST.getCode(), "一等奖", 0.08));
            configs.add(new AwardConfig(AwardLevelEnum.SECOND.getCode(), "二等奖", 0.15));
            configs.add(new AwardConfig(AwardLevelEnum.THIRD.getCode(), "三等奖", 0.25));
            configs.add(new AwardConfig(AwardLevelEnum.EXCELLENCE.getCode(), "优秀奖", 0.20));
            return configs;
        }

        try {
            JSONArray array = JSON.parseArray(awardSettings);
            for (int i = 0; i < array.size(); i++) {
                JSONObject obj = array.getJSONObject(i);
                String code = obj.getString("code");
                String name = obj.getString("level");
                double ratio = obj.getDoubleValue("ratio");

                if (name != null && !name.isEmpty()) {
                    // 根据名称确定code
                    if (code == null) {
                        AwardLevelEnum levelEnum = AwardLevelEnum.getByName(name);
                        if (levelEnum != null) {
                            code = levelEnum.getCode();
                        }
                    }
                    configs.add(new AwardConfig(code, name, ratio));
                }
            }
        } catch (Exception e) {
            log.error("解析奖项配置失败", e);
            // 返回默认配置
            configs.add(new AwardConfig(AwardLevelEnum.SPECIAL.getCode(), "特等奖", 0.02));
            configs.add(new AwardConfig(AwardLevelEnum.FIRST.getCode(), "一等奖", 0.08));
            configs.add(new AwardConfig(AwardLevelEnum.SECOND.getCode(), "二等奖", 0.15));
            configs.add(new AwardConfig(AwardLevelEnum.THIRD.getCode(), "三等奖", 0.25));
            configs.add(new AwardConfig(AwardLevelEnum.EXCELLENCE.getCode(), "优秀奖", 0.20));
        }

        return configs;
    }

    /**
     * 计算每个奖项的名额
     * @param configs 奖项配置
     * @param totalWorks 总作品数
     * @return 奖项名额映射
     */
    private Map<String, Integer> calculateAwardCounts(List<AwardConfig> configs, int totalWorks) {
        Map<String, Integer> countMap = new LinkedHashMap<>();
        int assignedCount = 0;

        for (AwardConfig config : configs) {
            int count;
            if (config.getRatio() <= 0) {
                count = 0;
            } else {
                count = (int) Math.ceil(totalWorks * config.getRatio());
            }
            countMap.put(config.getCode(), count);
            assignedCount += count;
        }

        return countMap;
    }

    /**
     * 获取到指定奖项等级为止的累积名额
     * @param configs 奖项配置
     * @param countMap 名额映射
     * @param targetCode 目标奖项代码
     * @return 累积名额
     */
    private int getCumulativeCount(List<AwardConfig> configs, Map<String, Integer> countMap, String targetCode) {
        int cumulative = 0;
        for (AwardConfig config : configs) {
            cumulative += countMap.getOrDefault(config.getCode(), 0);
            if (config.getCode().equals(targetCode)) {
                break;
            }
        }
        return cumulative;
    }

    /**
     * 奖项配置内部类
     */
    @lombok.Data
    @lombok.AllArgsConstructor
    static class AwardConfig {
        private String code;
        private String name;
        private double ratio;
    }
}
