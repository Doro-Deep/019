package com.university.competition.vo;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;

/**
 * 系统统计VO
 * 封装系统的统计数据，用于仪表盘展示
 *
 * @author competition-system
 * @version 1.0.0
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@ApiModel(description = "系统统计信息")
public class SystemStatsVO implements Serializable {

    private static final long serialVersionUID = 1L;

    @ApiModelProperty(value = "竞赛项目总数", example = "15")
    private Long competitionCount;

    @ApiModelProperty(value = "进行中竞赛数", example = "5")
    private Long activeCompetitionCount;

    @ApiModelProperty(value = "已完成竞赛数", example = "10")
    private Long completedCompetitionCount;

    @ApiModelProperty(value = "作品总数", example = "156")
    private Long workCount;

    @ApiModelProperty(value = "待评审作品数", example = "23")
    private Long pendingReviewCount;

    @ApiModelProperty(value = "用户总数", example = "580")
    private Long userCount;

    @ApiModelProperty(value = "评委人数", example = "25")
    private Long judgeCount;

    @ApiModelProperty(value = "参赛者人数", example = "520")
    private Long studentCount;

    @ApiModelProperty(value = "今日新增作品数", example = "12")
    private Long todayNewWorkCount;

    @ApiModelProperty(value = "今日新增用户数", example = "8")
    private Long todayNewUserCount;
}
