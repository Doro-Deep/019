package com.university.competition.service.impl;

import cn.hutool.core.util.IdUtil;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.university.competition.common.BusinessException;
import com.university.competition.common.Constants;
import com.university.competition.entity.Competition;
import com.university.competition.entity.Work;
import com.university.competition.enums.CompetitionStatusEnum;
import com.university.competition.enums.WorkStatusEnum;
import com.university.competition.mapper.WorkMapper;
import com.university.competition.service.CompetitionService;
import com.university.competition.service.WorkService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

/**
 * 作品服务实现类
 *
 * @author competition-system
 * @version 1.0.0
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class WorkServiceImpl extends ServiceImpl<WorkMapper, Work> implements WorkService {

    private final WorkMapper workMapper;
    private final CompetitionService competitionService;

    @Override
    public Work getByWorkCode(String workCode) {
        return workMapper.selectByWorkCode(workCode);
    }

    @Override
    public List<Work> getBySubmitter(Long submitterId) {
        return workMapper.selectBySubmitter(submitterId);
    }

    @Override
    public List<Work> getByCompetition(Long competitionId) {
        return workMapper.selectByCompetition(competitionId);
    }

    @Override
    public List<Work> getWorksForReview(Long competitionId) {
        return workMapper.selectWorksForReview(competitionId);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean createWork(Work work) {
        // 验证竞赛是否存在
        Competition competition = competitionService.getById(work.getCompetitionId());
        if (competition == null) {
            throw new BusinessException("竞赛不存在");
        }

        // 验证竞赛是否可以提交作品
        if (!CompetitionStatusEnum.PUBLISHED.getCode().equals(competition.getStatus())) {
            throw new BusinessException("当前竞赛状态不允许提交作品");
        }

        // 验证是否已提交过该竞赛的作品
        if (hasSubmitted(work.getCompetitionId(), work.getSubmitterId())) {
            throw new BusinessException("您已提交过该竞赛的作品，每人只能提交一个作品");
        }

        // 生成作品编号
        work.setWorkCode(generateWorkCode(work.getCompetitionId()));

        // 设置默认值
        work.setStatus(WorkStatusEnum.DRAFT.getCode());
        work.setArchived(Constants.NO);
        work.setLastModifyTime(LocalDateTime.now());

        boolean success = save(work);
        if (success) {
            log.info("创建作品成功: workId={}, workCode={}", work.getId(), work.getWorkCode());
        }
        return success;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean submitWork(Long workId) {
        Work work = getById(workId);
        if (work == null) {
            throw new BusinessException("作品不存在");
        }

        // 只有草稿状态可以提交
        if (!WorkStatusEnum.DRAFT.getCode().equals(work.getStatus())) {
            throw new BusinessException("只有草稿状态的作品可以提交");
        }

        work.setStatus(WorkStatusEnum.SUBMITTED.getCode());
        work.setSubmitTime(LocalDateTime.now());
        work.setLastModifyTime(LocalDateTime.now());

        boolean success = updateById(work);
        if (success) {
            log.info("提交作品成功: workId={}", workId);
        }
        return success;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean updateWork(Work work) {
        Work existing = getById(work.getId());
        if (existing == null) {
            throw new BusinessException("作品不存在");
        }

        // 只有草稿状态可以修改
        if (!WorkStatusEnum.DRAFT.getCode().equals(existing.getStatus())) {
            throw new BusinessException("只有草稿状态的作品可以修改");
        }

        work.setLastModifyTime(LocalDateTime.now());
        boolean success = updateById(work);

        if (success) {
            log.info("更新作品成功: workId={}", work.getId());
        }
        return success;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean deleteWork(Long workId) {
        Work work = getById(workId);
        if (work == null) {
            throw new BusinessException("作品不存在");
        }

        // 只有草稿状态可以删除
        if (!WorkStatusEnum.DRAFT.getCode().equals(work.getStatus())) {
            throw new BusinessException("只有草稿状态的作品可以删除");
        }

        boolean success = removeById(workId);
        if (success) {
            log.info("删除作品成功: workId={}", workId);
        }
        return success;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean passCheck(Long workId) {
        Work work = getById(workId);
        if (work == null) {
            throw new BusinessException("作品不存在");
        }

        work.setStatus(WorkStatusEnum.CHECK_PASS.getCode());
        work.setCheckRemark("格式校验通过");
        boolean success = updateById(work);

        if (success) {
            log.info("作品格式校验通过: workId={}", workId);
        }
        return success;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean failCheck(Long workId, String remark) {
        Work work = getById(workId);
        if (work == null) {
            throw new BusinessException("作品不存在");
        }

        work.setStatus(WorkStatusEnum.CHECK_FAIL.getCode());
        work.setCheckRemark(remark);
        boolean success = updateById(work);

        if (success) {
            log.info("作品格式校验不通过: workId={}, remark={}", workId, remark);
        }
        return success;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean saveFinalScore(Long workId, BigDecimal finalScore) {
        Work work = getById(workId);
        if (work == null) {
            throw new BusinessException("作品不存在");
        }

        work.setFinalScore(finalScore);
        work.setStatus(WorkStatusEnum.REVIEWED.getCode());
        boolean success = updateById(work);

        if (success) {
            log.info("保存作品最终得分: workId={}, finalScore={}", workId, finalScore);
        }
        return success;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean setAwardLevel(Long workId, String awardLevel) {
        Work work = getById(workId);
        if (work == null) {
            throw new BusinessException("作品不存在");
        }

        work.setAwardLevel(awardLevel);
        work.setStatus(WorkStatusEnum.AWARDED.getCode());
        boolean success = updateById(work);

        if (success) {
            log.info("设置作品获奖等级: workId={}, awardLevel={}", workId, awardLevel);
        }
        return success;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean archiveWork(Long workId) {
        Work work = getById(workId);
        if (work == null) {
            throw new BusinessException("作品不存在");
        }

        work.setArchived(Constants.YES);
        boolean success = updateById(work);

        if (success) {
            log.info("归档作品成功: workId={}", workId);
        }
        return success;
    }

    @Override
    public boolean hasSubmitted(Long competitionId, Long submitterId) {
        return workMapper.countByCompetitionAndSubmitter(competitionId, submitterId) > 0;
    }

    @Override
    public String generateWorkCode(Long competitionId) {
        // 格式: W + 竞赛ID + 6位随机数
        String randomPart = IdUtil.simpleUUID().substring(0, 6).toUpperCase();
        return "W" + competitionId + randomPart;
    }
}
