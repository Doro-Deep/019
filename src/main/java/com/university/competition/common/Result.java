package com.university.competition.common;

import lombok.Data;

import java.io.Serializable;

/**
 * 通用响应结果类
 * 用于统一封装API返回结果
 *
 * @param <T> 数据类型
 * @author competition-system
 * @version 1.0.0
 */
@Data
public class Result<T> implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 状态码
     * 200-成功, 400-客户端错误, 401-未授权, 403-禁止访问, 500-服务器错误
     */
    private Integer code;

    /**
     * 消息
     */
    private String message;

    /**
     * 数据
     */
    private T data;

    /**
     * 时间戳
     */
    private Long timestamp;

    public Result() {
        this.timestamp = System.currentTimeMillis();
    }

    /**
     * 成功返回结果
     * @param data 数据
     * @return 响应结果
     */
    public static <T> Result<T> success(T data) {
        Result<T> result = new Result<>();
        result.setCode(200);
        result.setMessage("操作成功");
        result.setData(data);
        return result;
    }

    /**
     * 成功返回结果（无数据）
     * @return 响应结果
     */
    public static <T> Result<T> success() {
        return success(null);
    }

    /**
     * 成功返回结果（自定义消息）
     * @param message 消息
     * @param data 数据
     * @return 响应结果
     */
    public static <T> Result<T> success(String message, T data) {
        Result<T> result = new Result<>();
        result.setCode(200);
        result.setMessage(message);
        result.setData(data);
        return result;
    }

    /**
     * 错误返回结果
     * @param code 状态码
     * @param message 消息
     * @return 响应结果
     */
    public static <T> Result<T> error(Integer code, String message) {
        Result<T> result = new Result<>();
        result.setCode(code);
        result.setMessage(message);
        return result;
    }

    /**
     * 错误返回结果（默认状态码500）
     * @param message 消息
     * @return 响应结果
     */
    public static <T> Result<T> error(String message) {
        return error(500, message);
    }

    /**
     * 未授权返回
     * @param message 消息
     * @return 响应结果
     */
    public static <T> Result<T> unauthorized(String message) {
        return error(401, message);
    }

    /**
     * 禁止访问返回
     * @param message 消息
     * @return 响应结果
     */
    public static <T> Result<T> forbidden(String message) {
        return error(403, message);
    }
}
