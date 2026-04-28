package com.university.competition.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 操作日志实体类
 * 记录系统中的关键操作日志
 *
 * @author competition-system
 * @version 1.0.0
 */
@Data
@TableName("operation_log")
public class OperationLog implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 主键ID
     */
    @TableId(type = IdType.AUTO)
    private Long id;

    /**
     * 操作模块
     */
    private String module;

    /**
     * 操作类型
     * ADD-新增, EDIT-修改, DELETE-删除, QUERY-查询, LOGIN-登录, LOGOUT-登出, UPLOAD-上传, DOWNLOAD-下载
     */
    private String operationType;

    /**
     * 操作描述
     */
    private String description;

    /**
     * 请求方法
     */
    private String method;

    /**
     * 请求方式
     */
    private String requestMethod;

    /**
     * 操作人ID
     */
    private Long userId;

    /**
     * 操作人姓名
     */
    private String userName;

    /**
     * 操作人角色
     */
    private String userRole;

    /**
     * 请求URL
     */
    private String requestUrl;

    /**
     * 请求IP
     */
    private String requestIp;

    /**
     * 请求地点
     */
    private String location;

    /**
     * 请求参数
     */
    private String requestParam;

    /**
     * 返回结果
     */
    private String responseResult;

    /**
     * 操作状态
     * 1-成功, 0-失败
     */
    private Integer status;

    /**
     * 错误消息
     */
    private String errorMsg;

    /**
     * 消耗时间（毫秒）
     */
    private Long costTime;

    /**
     * 操作时间
     */
    private LocalDateTime operationTime;
}
