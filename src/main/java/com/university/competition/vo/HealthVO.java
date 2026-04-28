package com.university.competition.vo;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.Map;

/**
 * 健康检查VO
 * 封装系统健康状态，包括数据库、内存等组件的健康状态
 *
 * @author competition-system
 * @version 1.0.0
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@ApiModel(description = "健康检查结果")
public class HealthVO implements Serializable {

    private static final long serialVersionUID = 1L;

    @ApiModelProperty(value = "整体状态", example = "UP/DOWN/UNKNOWN")
    private String status;

    @ApiModelProperty(value = "时间戳")
    private Long timestamp;

    @ApiModelProperty(value = "检查时间")
    private LocalDateTime checkTime;

    @ApiModelProperty(value = "响应时间(ms)")
    private Long responseTime;

    @ApiModelProperty(value = "各组件健康状态详情")
    private Map<String, ComponentHealth> components;

    /**
     * 组件健康状态内部类
     */
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class ComponentHealth {
        @ApiModelProperty(value = "状态", example = "UP")
        private String status;

        @ApiModelProperty(value = "详情")
        private String details;

        @ApiModelProperty(value = "响应时间(ms)")
        private Long responseTime;
    }

    /**
     * 状态常量
     */
    public static final String STATUS_UP = "UP";
    public static final String STATUS_DOWN = "DOWN";
    public static final String STATUS_UNKNOWN = "UNKNOWN";
}
