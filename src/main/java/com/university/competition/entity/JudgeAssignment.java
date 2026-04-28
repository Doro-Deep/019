package com.university.competition.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 评委分配实体类
 * 管理评委与作品的分配关系，实现盲审机制
 *
 * 盲审机制说明：
 * - 作品提交后，系统自动生成作品编号（workCode）
 * - 评委只能看到作品编号，看不到作者信息
 * - 评分时也只与作品编号关联
 *
 * 状态说明：
 * - PENDING: 待评审
 * - REVIEWING: 评审中
 * - COMPLETED: 已完成
 * - ABANDONED: 已放弃
 *
 * @author competition-system
 * @version 1.0.0
 */
@Data
@TableName("judge_assignment")
public class JudgeAssignment implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 主键ID
     */
    @TableId(type = IdType.AUTO)
    private Long id;

    /**
     * 竞赛ID
     */
    private Long competitionId;

    /**
     * 作品ID
     */
    private Long workId;

    /**
     * 作品编号（盲审用）
     */
    private String workCode;

    /**
     * 评委ID
     */
    private Long judgeId;

    /**
     * 分配顺序
     * 同一作品分配给多个评委时的顺序
     */
    private Integer sortOrder;

    /**
     * 状态
     * PENDING-待评审, REVIEWING-评审中, COMPLETED-已完成, ABANDONED-已放弃
     */
    private String status;

    /**
     * 得分（分项打分的加权总和）
     */
    private BigDecimal score;

    /**
     * 评分详情
     * JSON格式存储各分项打分
     * 示例: [{"itemId": 1, "itemName": "创新性", "score": 28, "maxScore": 30}, ...]
     */
    private String scoreDetails;

    /**
     * 评委评语
     */
    private String comment;

    /**
     * 评分时间
     */
    private LocalDateTime scoreTime;

    /**
     * 评分IP
     */
    private String scoreIp;

    /**
     * 是否为盲审
     * 1-是, 0-否
     */
    private Integer blindReview;

    /**
     * 逻辑删除标识
     */
    @TableLogic
    private Integer deleted;

    /**
     * 创建时间（分配时间）
     */
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;

    /**
     * 更新时间
     */
    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;
}
