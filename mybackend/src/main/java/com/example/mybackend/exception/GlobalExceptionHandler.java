package com.example.mybackend.exception;

import com.example.mybackend.common.Result;
import com.example.mybackend.common.ResultCode;
import lombok.extern.slf4j.Slf4j;
import org.apache.ibatis.exceptions.TooManyResultsException;
import org.apache.ibatis.binding.BindingException;
import org.springframework.validation.BindException;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.util.stream.Collectors;

@Slf4j
@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(BusinessException.class)
    public Result<Void> handleBusinessException(BusinessException ex) {
        log.warn("业务异常: code={}, message={}", ex.getCode(), ex.getMessage());
        return Result.fail(ResultCode.BUSINESS_ERROR, ex.getMessage());
    }

    @ExceptionHandler(TooManyResultsException.class)
    public Result<Void> handleTooManyResultsException(TooManyResultsException ex) {
        log.error("数据库返回结果过多", ex);
        return Result.fail(ResultCode.BUSINESS_ERROR, "系统异常: 数据查询错误，请联系管理员");
    }

    @ExceptionHandler(BindingException.class)
    public Result<Void> handleBindingException(BindingException ex) {
        log.error("MyBatis 绑定异常", ex);
        return Result.fail(ResultCode.BUSINESS_ERROR, "系统异常: " + ex.getMessage());
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public Result<Void> handleValidationException(MethodArgumentNotValidException ex) {
        String msg = ex.getBindingResult().getFieldErrors().stream()
                .map(FieldError::getDefaultMessage)
                .collect(Collectors.joining("; "));
        log.warn("参数校验异常: {}", msg);
        return Result.fail(ResultCode.BAD_REQUEST, msg);
    }

    @ExceptionHandler(BindException.class)
    public Result<Void> handleBindException(BindException ex) {
        String msg = ex.getBindingResult().getFieldErrors().stream()
                .map(FieldError::getDefaultMessage)
                .collect(Collectors.joining("; "));
        log.warn("参数绑定异常: {}", msg);
        return Result.fail(ResultCode.BAD_REQUEST, msg);
    }

    @ExceptionHandler(Exception.class)
    public Result<Void> handleException(Exception ex) {
        log.error("系统异常", ex);
        return Result.fail(ResultCode.BUSINESS_ERROR, "系统异常: " + ex.getMessage());
    }
}
