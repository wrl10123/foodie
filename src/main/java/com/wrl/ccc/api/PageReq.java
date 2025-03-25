package com.wrl.ccc.api;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

/**
 * 通用分页请求
 */
@Data
public class PageReq<T> {

    /**
     * 当前页, 默认1
     */
    private Integer pageNo;

    /**
     * 分页大小， 默认10
     */
    private Integer pageSize;

    /**
     * 查询参数
     */
    @Valid
    @NotNull
    private T params;

    public PageReq() {
        this.pageNo = 1;
        this.pageSize = 10;
    }

    public static <T> PageReq<T> of(T t) {
        PageReq<T> p = new PageReq<>();
        p.setParams(t);
        return p;
    }

    public static <T> PageReq<T> of(T t, int pageSize) {
        PageReq<T> p = of(t);
        p.setPageSize(pageSize);
        return p;
    }

}
