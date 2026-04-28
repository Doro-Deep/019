package com.university.competition.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 评分记录实体类
 * 存储详细的分项打分记录
 *
 * 评分流程：
 * 1. 系统根据竞赛配置的评分标准生成分项
 * 2. 评委对每个分项进行打分
 * 3. 系统根据权重计算加权总分
 * 4. 同一作品多个评委评分后，计算平均分或去掉高低分后取平均
 *
 * @author competition-system
 * @version 1.0.0
 */
@Data
@TableName("score_record")
public class ScoreRecord implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 主键ID
     */
    @TableId(type = IdType.AUTO)
    private Long id;

    /**
     * 评委分配ID
     */
    private Long assignmentId;

    /**
     * 作品ID
     */
    private Long workId;

    /**
     * 评委ID
     */
    private Long judgeId;

    /**
     * 竞赛ID
     */
    private Long competitionId;

    /**
     * 评分项名称
     */
    private String itemName;

    /**
     * 评分项代码
     */
    private String itemCode;

    /**
     * 评分项权重
     * 如 0.3 表示占总分的30%
     */
    private BigDecimal weight;

    /**
     * 该项满分
     */
    private BigDecimal maxScore;

    /**
     * 评委打分
     */
    private BigDecimal score;

    /**
     * 加权得分
     * score * weight 或 按比例计算
     */
    private BigDecimal weightedScore;

    /**
     * 评分项说明
     */
    private String description;

    /**
     * 评分顺序
     */
    private Integer sortOrder;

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
