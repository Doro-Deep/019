package com.university.competition.vo;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 系统信息VO
 * 封装系统的基本信息，从配置文件动态读取
 *
 * @author competition-system
 * @version 1.0.0
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@ApiModel(description = "系统信息")
public class SystemInfoVO implements Serializable {

    private static final long serialVersionUID = 1L;

    @ApiModelProperty(value = "应用名称", example = "高校竞赛作品提交与评审打分系统")
    private String appName;

    @ApiModelProperty(value = "应用版本", example = "1.0.0")
    private String version;

    @ApiModelProperty(value = "应用描述")
    private String description;

    @ApiModelProperty(value = "系统时间戳")
    private Long systemTime;

    @ApiModelProperty(value = "系统当前时间")
    private LocalDateTime currentTime;

    @ApiModelProperty(value = "服务器启动时间")
    private LocalDateTime startupTime;

    @ApiModelProperty(value = "运行环境", example = "dev/prod")
    private String environment;

    @ApiModelProperty(value = "文件上传路径")
    private String uploadPath;

    @ApiModelProperty(value = "最大上传文件大小(MB)")
    private Integer maxFileSize;
}
