package com.anmory.mofaceswap.dto;

import com.anmory.mofaceswap.constant.ResultCode;

/**
 * @author Anmory
 * @description TODO
 * @date 2025-08-20 上午7:21
 */

public class Result<T> {
    // 状态码
    private int code;
    // 提示消息
    private String message;
    // 业务数据
    private T data;
    // 时间戳
    private long timestamp;

    // 构造方法私有化，通过静态方法创建实例
    private Result() {
        this.timestamp = System.currentTimeMillis();
    }

    // 成功响应（带数据）
    public static <T> Result<T> success(T data) {
        Result<T> result = new Result<>();
        result.code = ResultCode.SUCCESS.getCode();
        result.message = ResultCode.SUCCESS.getMessage();
        result.data = data;
        return result;
    }

    // 成功响应（无数据）
    public static <T> Result<T> success() {
        return success(null);
    }

    // 失败响应（基于ResultCode）
    public static <T> Result<T> fail(ResultCode code) {
        Result<T> result = new Result<>();
        result.code = code.getCode();
        result.message = code.getMessage();
        return result;
    }

    // 失败响应（自定义消息）
    public static <T> Result<T> fail(ResultCode code, String message) {
        Result<T> result = fail(code);
        result.message = message;
        return result;
    }

    // getters
    public int getCode() { return code; }
    public String getMessage() { return message; }
    public T getData() { return data; }
    public long getTimestamp() { return timestamp; }
}
