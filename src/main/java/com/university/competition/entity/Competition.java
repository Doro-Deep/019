package com.university.competition.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 竞赛项目实体类
 * 管理所有竞赛项目的基本信息和配置
 *
 * 状态说明：
 * - DRAFT: 草稿
 * - PUBLISHED: 已发布（报名中）
 * - REGISTRATION_CLOSED: 报名截止
 * - REVIEWING: 评审中
 * - COMPLETED: 已完成
 * - CANCELLED: 已取消
 *
 * @author competition-system
 * @version 1.0.0
 */
@Data
@TableName("competition")
public class Competition implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 主键ID
     */
    @TableId(type = IdType.AUTO)
    private Long id;

    /**
     * 竞赛名称
     */
    private String name;

    /**
     * 竞赛编号
     * 唯一标识，系统自动生成
     */
    private String code;

    /**
     * 竞赛简介
     */
    private String description;

    /**
     * 竞赛详情/规则说明
     */
    private String detail;

    /**
     * 竞赛类型
     * TECHNOLOGY-科技类, DESIGN-设计类, BUSINESS-创业类, ART-艺术类
     */
    private String type;

    /**
     * 竞赛级别
     * SCHOOL-校级, PROVINCIAL-省级, NATIONAL-国家级, INTERNATIONAL-国际级
     */
    private String level;

    /**
     * 封面图片URL
     */
    private String coverImage;

    /**
     * 报名开始时间
     */
    private LocalDateTime registrationStartTime;

    /**
     * 报名截止时间
     */
    private LocalDateTime registrationEndTime;

    /**
     * 作品提交开始时间
     */
    private LocalDateTime submissionStartTime;

    /**
     * 作品提交截止时间
     */
    private LocalDateTime submissionEndTime;

    /**
     * 评审开始时间
     */
    private LocalDateTime reviewStartTime;

    /**
     * 评审截止时间
     */
    private LocalDateTime reviewEndTime;

    /**
     * 结果公布时间
     */
    private LocalDateTime publishTime;

    /**
     * 状态
     * DRAFT-草稿, PUBLISHED-已发布, REGISTRATION_CLOSED-报名截止,
     * REVIEWING-评审中, COMPLETED-已完成, CANCELLED-已取消
     */
    private String status;

    /**
     * 作品要求
     * JSON格式存储，包括格式要求、大小限制等
     * 示例: {"fileTypes": ["pdf", "doc", "docx"], "maxSize": 100, "maxFiles": 5}
     */
    private String workRequirements;

    /**
     * 评分标准
     * JSON格式存储，包括各评分项及权重
     * 示例: [{"name": "创新性", "weight": 0.3, "maxScore": 30}, {"name": "实用性", "weight": 0.3, "maxScore": 30}]
     */
    private String scoringCriteria;

    /**
     * 奖项设置
     * JSON格式存储，包括各奖项等级、比例或数量
     * 示例: [{"level": "特等奖", "ratio": 0.02}, {"level": "一等奖", "ratio": 0.08}]
     */
    private String awardSettings;

    /**
     * 最大参赛人数
     * -1表示不限制
     */
    private Integer maxParticipants;

    /**
     * 已报名人数
     */
    private Integer participantCount;

    /**
     * 是否已归档
     * 1-已归档, 0-未归档
     */
    private Integer archived;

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

    /**
     * 创建人ID
     */
    private Long createBy;

    /**
     * 更新人ID
     */
    private Long updateBy;
}
