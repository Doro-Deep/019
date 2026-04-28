package com.university.competition.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 作品实体类
 * 管理参赛作品的基本信息
 *
 * 状态说明：
 * - DRAFT: 草稿
 * - SUBMITTED: 已提交
 * - CHECKING: 格式校验中
 * - CHECK_PASS: 校验通过
 * - CHECK_FAIL: 校验不通过
 * - REVIEWING: 评审中
 * - REVIEWED: 已评审
 * - AWARDED: 已获奖
 *
 * @author competition-system
 * @version 1.0.0
 */
@Data
@TableName("work")
public class Work implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 主键ID
     */
    @TableId(type = IdType.AUTO)
    private Long id;

    /**
     * 作品编号
     * 盲审时使用，隐藏作者信息
     */
    private String workCode;

    /**
     * 作品名称
     */
    private String title;

    /**
     * 作品简介
     */
    private String description;

    /**
     * 关键词
     * 多个关键词用逗号分隔
     */
    private String keywords;

    /**
     * 竞赛ID
     */
    private Long competitionId;

    /**
     * 提交人ID
     * 作品作者（队长）ID
     */
    private Long submitterId;

    /**
     * 团队成员
     * JSON格式存储团队成员信息
     * 示例: [{"name": "张三", "studentId": "2021001", "role": "队长"}, ...]
     */
    private String teamMembers;

    /**
     * 指导教师
     */
    private String advisor;

    /**
     * 状态
     * DRAFT-草稿, SUBMITTED-已提交, CHECKING-格式校验中,
     * CHECK_PASS-校验通过, CHECK_FAIL-校验不通过,
     * REVIEWING-评审中, REVIEWED-已评审, AWARDED-已获奖
     */
    private String status;

    /**
     * 最终得分
     * 加权计算后的最终得分
     */
    private BigDecimal finalScore;

    /**
     * 排名
     */
    private Integer rank;

    /**
     * 获奖等级
     * 特等奖、一等奖、二等奖、三等奖、优秀奖等
     */
    private String awardLevel;

    /**
     * 是否已归档
     * 1-已归档, 0-未归档
     */
    private Integer archived;

    /**
     * 格式校验备注
     * 校验不通过时存储原因
     */
    private String checkRemark;

    /**
     * 提交时间
     */
    private LocalDateTime submitTime;

    /**
     * 最后修改时间
     */
    private LocalDateTime lastModifyTime;

    /**
     * 逻辑删除标识
     */
    @TableLogic
    private Integer deleted;

    /**
     * 创建时间
     */
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;

    /**
     * 更新时间
     */
    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;
}
