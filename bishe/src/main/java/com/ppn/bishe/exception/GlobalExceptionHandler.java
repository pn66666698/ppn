package com.ppn.bishe.exception;

import com.ppn.bishe.common.Result;
import com.ppn.bishe.common.StatusCode;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
@Slf4j
public class GlobalExceptionHandler {
    @ExceptionHandler(RuntimeException.class)
    public Result<?> handleRuntimeException(RuntimeException e) {
        log.error("系统异常：", e);
        return new Result<>(false, StatusCode.ERROR, "操作失败：" + e.getMessage());
    }

    // 处理参数校验异常（如@Positive、@Min等校验失败）
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public Result<?> handleValidationException(MethodArgumentNotValidException e) {
        String msg = e.getBindingResult().getFieldError().getDefaultMessage();
        return new Result<>(false, StatusCode.ERROR, "参数错误：" + msg);
    }


}