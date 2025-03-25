package com.wrl.ccc.core.exception;

import com.wrl.ccc.api.enums.ErrorCode;
import lombok.Data;

@Data
public class BizException extends RuntimeException {

    private Integer code;

    public BizException(String message) {
        super(message, null, false, false);
        this.code = ErrorCode.UNKNOWN.getCode();
    }

    public BizException(ErrorCode errorCode) {
        super(errorCode.getValue(), null, false, false);
        this.code = ErrorCode.UNKNOWN.getCode();
    }
}

