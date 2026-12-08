package com.example.auth.shiguang.common;

import lombok.Data;

@Data
public class Result<T> {
    private Integer code;
    private String msg;
    private T data;

    // 成功 200
    public static <T> Result<T> success(T data) {
        Result<T> result = new Result<>();
        result.setCode(200);
        result.setMsg("操作成功");
        result.setData(data);
        return result;
    }

    // 成功不带数据
    public static <T> Result<T> success() {
        return success(null);
    }

    // 资源不存在 404
    public static <T> Result<T> notFound(String msg) {
        Result<T> result = new Result<>();
        result.setCode(404);
        result.setMsg(msg);
        return result;
    }
    public static <T> Result<T> notFound() {
        return notFound("资源不存在");
    }

    // 服务器异常 500
    public static <T> Result<T> error(String msg) {
        Result<T> result = new Result<>();
        result.setCode(500);
        result.setMsg(msg);
        return result;
    }
    public static <T> Result<T> error() {
        return error("服务器内部错误");
    }
}