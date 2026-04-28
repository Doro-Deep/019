package com.university.competition.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 奖项记录实体类
 * 存储最终获奖结果
 *
 * 获奖评定规则：
 * 1. 根据所有评委的评分计算最终得分
 * 2. 按得分从高到低排序
 * 3. 根据竞赛配置的奖项比例自动评定等级
 * 4. 支持手动调整和确认
 *
 * @author competition-system
 * @version 1.0.0
 */
@Data
@TableName("award_record")
public class AwardRecord implements Serializable {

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
     * 作品名称
     */
    private String workTitle;

    /**
     * 作品编号
     */
    private String workCode;

    /**
     * 参赛团队名称
     */
    private String teamName;

    /**
     * 获奖等级
     * 特等奖、一等奖、二等奖、三等奖、优秀奖等
     */
    private String awardLevel;

    /**
     * 获奖等级代码
     * SPECIAL-特等奖, FIRST-一等奖, SECOND-二等奖, THIRD-三等奖, EXCELLENCE-优秀奖
     */
    private String awardCode;

    /**
     * 排名
     */
    private Integer rank;

    /**
     * 最终得分
     */
    private BigDecimal finalScore;

    /**
     * 评分人数
     */
    private Integer judgeCount;

    /**
     * 证书编号
     */
    private String certificateNo;

    /**
     * 证书URL
     */
    private String certificateUrl;

    /**
     * 状态
     * PENDING-待确认, CONFIRMED-已确认, PUBLISHED-已公布
     */
    private String status;

    /**
     * 是否公布
     * 1-已公布, 0-未公布
     */
    private Integer published;

    /**
     * 公布时间
     */
    private LocalDateTime publishTime;

    /**
     * 备注
     */
    private String remark;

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
}
