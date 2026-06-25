package com.example.mybackend.common;

import lombok.Data;

import java.io.Serializable;

@Data
public class ResultCode implements Serializable {

    private final Integer code;
    private final String message;

    public static final ResultCode SUCCESS = new ResultCode(200, "success");
    public static final ResultCode BAD_REQUEST = new ResultCode(400, "请求参数不合法");
    public static final ResultCode UNAUTHORIZED = new ResultCode(401, "未登录或登录已过期");
    public static final ResultCode FORBIDDEN = new ResultCode(403, "权限不足");
    public static final ResultCode NOT_FOUND = new ResultCode(404, "资源不存在");
    public static final ResultCode BUSINESS_ERROR = new ResultCode(500, "业务处理失败");

    protected ResultCode(Integer code, String message) {
        this.code = code;
        this.message = message;
    }
}
