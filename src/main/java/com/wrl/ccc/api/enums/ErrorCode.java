package com.wrl.ccc.api.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public enum ErrorCode {
    UNKNOWN(-1, "系统错误"),

    SERVLET_ERROR(1001, "api请求错误"),

    PARAMS_ERROR(1002, "参数格式错误"),

    ;

    private final int code;

    private final String value;
}
