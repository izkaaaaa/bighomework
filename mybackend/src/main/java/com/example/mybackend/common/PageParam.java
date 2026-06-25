package com.example.mybackend.common;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class PageParam {

    @NotNull(message = "页码不能为空")
    @Min(value = 1, message = "页码必须大于等于 1")
    private Integer pageNum = 1;

    @NotNull(message = "每页条数不能为空")
    @Min(value = 1, message = "每页条数必须大于等于 1")
    @Max(value = 50, message = "每页条数不能超过 50")
    private Integer pageSize = 10;

    public long getOffset() {
        return ((long) pageNum - 1) * pageSize;
    }

    public long offset() {
        return ((long) pageNum - 1) * pageSize;
    }
}
