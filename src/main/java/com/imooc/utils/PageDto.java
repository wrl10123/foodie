package com.imooc.utils;

import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@NoArgsConstructor
public class PageDto<T> {

    private int page;            // 当前页数
    private int total;            // 总页数
    private long records;        // 总记录数
    private List<T> rows;        // 每行显示的内容

    public PageDto(long records, List<T> rows) {
        this.records = records;
        this.rows = rows;
    }

    public static <T> PageDto<T> of() {
        return new PageDto<>(0, List.of());
    }

    public static <T> PageDto<T> of(int total, List<T> list) {
        return new PageDto<>(total, list);
    }

    public static <T> PageDto<T> of(long total, List<T> list) {
        return new PageDto<>((int) total, list);
    }
}
