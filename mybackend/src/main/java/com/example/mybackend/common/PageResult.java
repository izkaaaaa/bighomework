package com.example.mybackend.common;

import lombok.Data;

import java.io.Serializable;
import java.util.List;

@Data
public class PageResult<T> implements Serializable {

    private List<T> list;
    private Long total;
    private Integer pageNum;
    private Integer pageSize;
    private Integer pages;

    public static <T> PageResult<T> build(List<T> list, Long total, Integer pageNum, Integer pageSize) {
        PageResult<T> result = new PageResult<>();
        result.setList(list);
        result.setTotal(total);
        result.setPageNum(pageNum);
        result.setPageSize(pageSize);
        int p = (int) Math.ceil(
                (total == null ? 0L : total) * 1.0
                / (pageSize == null || pageSize <= 0 ? 10 : pageSize));
        result.setPages(Math.max(1, p));
        return result;
    }
}
