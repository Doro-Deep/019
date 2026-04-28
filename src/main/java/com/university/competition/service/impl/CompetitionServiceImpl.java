package com.university.competition.service.impl;

import cn.hutool.core.util.IdUtil;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.university.competition.common.BusinessException;
import com.university.competition.common.Constants;
import com.university.competition.entity.Competition;
import com.university.competition.enums.CompetitionStatusEnum;
import com.university.competition.mapper.CompetitionMapper;
import com.university.competition.service.CompetitionService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

/**
 * 竞赛项目服务实现类
 *
 * @author competition-system
 * @version 1.0.0
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class CompetitionServiceImpl extends ServiceImpl<CompetitionMapper, Competition> implements CompetitionService {

    private final CompetitionMapper competitionMapper;

    @Override
    public Competition getByCode(String code) {
        return competitionMapper.selectByCode(code);
    }

    @Override
    public List<Competition> getActiveCompetitions() {
        return competitionMapper.selectActiveCompetitions();
    }

    @Override
    public List<Competition> getCompletedCompetitions() {
        return competitionMapper.selectCompletedCompetitions();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean createCompetition(Competition competition) {
        // 生成竞赛编号
        if (competition.getCode() == null || competition.getCode().isEmpty()) {
            competition.setCode(generateCompetitionCode());
        }

        // 验证竞赛编号是否已存在
        if (isCodeExists(competition.getCode(), null)) {
            throw new BusinessException("竞赛编号已存在");
        }

        // 设置默认值
        if (competition.getStatus() == null) {
            competition.setStatus(CompetitionStatusEnum.DRAFT.getCode());
        }
        if (competition.getParticipantCount() == null) {
            competition.setParticipantCount(0);
        }
        if (competition.getArchived() == null) {
            competition.setArchived(Constants.NO);
        }

        boolean success = save(competition);
        if (success) {
            log.info("创建竞赛成功: competitionId={}, name={}", competition.getId(), competition.getName());
        }
        return success;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean updateCompetition(Competition competition) {
        // 验证竞赛是否存在
        Competition existing = getById(competition.getId());
        if (existing == null) {
            throw new BusinessException("竞赛不存在");
        }

        // 验证竞赛编号是否已存在
        if (competition.getCode() != null && isCodeExists(competition.getCode(), competition.getId())) {
            throw new BusinessException("竞赛编号已存在");
        }

        boolean success = updateById(competition);
        if (success) {
            log.info("更新竞赛成功: competitionId={}", competition.getId());
        }
        return success;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean deleteCompetition(Long competitionId) {
        Competition competition = getById(competitionId);
        if (competition == null) {
            throw new BusinessException("竞赛不存在");
        }

        // 只有草稿状态可以删除
        if (!CompetitionStatusEnum.DRAFT.getCode().equals(competition.getStatus())) {
            throw new BusinessException("只有草稿状态的竞赛可以删除");
        }

        boolean success = removeById(competitionId);
        if (success) {
            log.info("删除竞赛成功: competitionId={}", competitionId);
        }
        return success;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean publishCompetition(Long competitionId) {
        Competition competition = getById(competitionId);
        if (competition == null) {
            throw new BusinessException("竞赛不存在");
        }

        // 只有草稿状态可以发布
        if (!CompetitionStatusEnum.DRAFT.getCode().equals(competition.getStatus())) {
            throw new BusinessException("只有草稿状态的竞赛可以发布");
        }

        competition.setStatus(CompetitionStatusEnum.PUBLISHED.getCode());
        boolean success = updateById(competition);

        if (success) {
            log.info("发布竞赛成功: competitionId={}", competitionId);
        }
        return success;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean cancelCompetition(Long competitionId) {
        Competition competition = getById(competitionId);
        if (competition == null) {
            throw new BusinessException("竞赛不存在");
        }

        // 已完成的竞赛不能取消
        if (CompetitionStatusEnum.COMPLETED.getCode().equals(competition.getStatus())) {
            throw new BusinessException("已完成的竞赛不能取消");
        }

        competition.setStatus(CompetitionStatusEnum.CANCELLED.getCode());
        boolean success = updateById(competition);

        if (success) {
            log.info("取消竞赛成功: competitionId={}", competitionId);
        }
        return success;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean startReview(Long competitionId) {
        Competition competition = getById(competitionId);
        if (competition == null) {
            throw new BusinessException("竞赛不存在");
        }

        competition.setStatus(CompetitionStatusEnum.REVIEWING.getCode());
        boolean success = updateById(competition);

        if (success) {
            log.info("开始评审竞赛: competitionId={}", competitionId);
        }
        return success;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean completeCompetition(Long competitionId) {
        Competition competition = getById(competitionId);
        if (competition == null) {
            throw new BusinessException("竞赛不存在");
        }

        competition.setStatus(CompetitionStatusEnum.COMPLETED.getCode());
        competition.setPublishTime(LocalDateTime.now());
        boolean success = updateById(competition);

        if (success) {
            log.info("完成竞赛: competitionId={}", competitionId);
        }
        return success;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean archiveCompetition(Long competitionId) {
        Competition competition = getById(competitionId);
        if (competition == null) {
            throw new BusinessException("竞赛不存在");
        }

        // 只有已完成的竞赛可以归档
        if (!CompetitionStatusEnum.COMPLETED.getCode().equals(competition.getStatus())) {
            throw new BusinessException("只有已完成的竞赛可以归档");
        }

        competition.setArchived(Constants.YES);
        boolean success = updateById(competition);

        if (success) {
            log.info("归档竞赛成功: competitionId={}", competitionId);
        }
        return success;
    }

    @Override
    public boolean isCodeExists(String code, Long excludeId) {
        return competitionMapper.countByCode(code, excludeId) > 0;
    }

    @Override
    public String generateCompetitionCode() {
        // 格式: COMP + 年月 + 4位随机数
        String datePart = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMM"));
        String randomPart = IdUtil.simpleUUID().substring(0, 4).toUpperCase();
        return "COMP" + datePart + randomPart;
    }
}
