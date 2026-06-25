package com.example.mybackend.common;

import lombok.AllArgsConstructor;
import lombok.Data;

import java.io.Serializable;

@Data
@AllArgsConstructor
public class ApiResponse<T> implements Serializable {

    private Integer code;
    private String message;
    private T data;
    private Long timestamp;

}
