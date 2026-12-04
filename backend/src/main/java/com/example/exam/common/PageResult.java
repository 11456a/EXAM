package com.example.exam.common;

import com.baomidou.mybatisplus.core.metadata.IPage;
import lombok.Data;

import java.io.Serializable;
import java.util.List;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * 分页返回封装
 */
@Data
public class PageResult<T> implements Serializable {
    private long total;
    private long pages;
    private long size;
    private long current;
    private List<T> records;

    public static <E, T> PageResult<T> of(IPage<E> page, Function<E, T> converter) {
        PageResult<T> r = new PageResult<>();
        r.total = page.getTotal();
        r.pages = page.getPages();
        r.size = page.getSize();
        r.current = page.getCurrent();
        r.records = page.getRecords().stream().map(converter).collect(Collectors.toList());
        return r;
    }
}
