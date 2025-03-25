package com.wrl.ccc.api;

import com.fasterxml.jackson.annotation.JsonIgnore;
import lombok.Data;

@Data
public class Result<T> {

    private Integer status;

    private String msg;

    private T data;

    public Result() {
        this.status = 200;
        this.msg = "OK";
    }

    public Result(String msg) {
        this.status = 500;
        this.msg = msg;
    }

    public Result(T data) {
        this.status = 200;
        this.msg = "OK";
        this.data = data;
    }

    public Result(Integer status, String msg, T data) {
        this.status = status;
        this.msg = msg;
        this.data = data;
    }

    @JsonIgnore
    public Boolean isOK() {
        return status == 200;
    }

    public static <T> Result<T> ok() {
        return new Result<T>();
    }

    public static <T> Result<T> ok(T data) {
        return new Result<T>(data);
    }

    public static <T> Result<T> errorMsg(String msg) {
        return new Result<T>(500, msg, null);
    }

    public static <T> Result<T> errorMap(T data) {
        return new Result<T>(501, "error", data);
    }

    public static <T> Result<T> errorUserTicket(String msg) {
        return new Result<T>(557, msg, null);
    }


}
