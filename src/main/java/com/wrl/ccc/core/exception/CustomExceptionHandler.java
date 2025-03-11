package com.wrl.ccc.core.exception;

import com.wrl.ccc.api.Result;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.multipart.MaxUploadSizeExceededException;

/**
 * 助手类
 */
@RestControllerAdvice
public class CustomExceptionHandler {

    /**
     * 上传文件超过1MB
     * 捕获MaxUploadSizeExceededException 异常
     *
     * @param ex
     * @return
     */
    @ExceptionHandler(MaxUploadSizeExceededException.class)
    public Result handlerMaxUploadFile(MaxUploadSizeExceededException ex) {
        return Result.errorMsg("文件大小不能超过1MB");
    }


}
