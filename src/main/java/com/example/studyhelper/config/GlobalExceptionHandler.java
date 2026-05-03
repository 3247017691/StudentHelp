package com.example.studyhelper.config;

import com.example.studyhelper.common.BusinessException;
import com.example.studyhelper.common.ResultCode;
import com.example.studyhelper.utils.Result;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.validation.BindException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import javax.validation.ConstraintViolationException;
import java.util.Optional;

@RestControllerAdvice
public class GlobalExceptionHandler {

    private static final Logger log = LoggerFactory.getLogger(GlobalExceptionHandler.class);

    @ExceptionHandler(BusinessException.class)
    public Result<Void> handleBusinessException(BusinessException ex) {
        log.warn("业务异常: code={}, message={}", ex.getCode(), ex.getMessage());
        return Result.fail(ex.getCode(), ex.getMessage());
    }

    @ExceptionHandler({MethodArgumentNotValidException.class, BindException.class, ConstraintViolationException.class})
    public Result<Void> handleValidationException(Exception ex) {
        String message = extractValidationMessage(ex);
        log.warn("参数校验失败: {}", message);
        return Result.fail(ResultCode.BAD_REQUEST, message);
    }

    @ExceptionHandler(HttpMessageNotReadableException.class)
    public Result<Void> handleHttpMessageNotReadable(HttpMessageNotReadableException ex) {
        log.warn("请求体解析失败: {}", ex.getMessage());
        return Result.fail(ResultCode.BAD_REQUEST, "请求格式不正确，请检查参数类型");
    }

    @ExceptionHandler(Exception.class)
    public Result<Void> handleException(Exception ex) {
        log.error("未预期的服务器异常", ex);
        return Result.fail(ResultCode.ERROR, "服务器内部错误，请稍后重试");
    }

    private String extractValidationMessage(Exception ex) {
        return Optional.of(ex)
                .filter(MethodArgumentNotValidException.class::isInstance)
                .map(MethodArgumentNotValidException.class::cast)
                .map(e -> e.getBindingResult().getFieldError())
                .map(error -> "字段[" + error.getField() + "] " + error.getDefaultMessage())
                .orElseGet(() ->
                        ex instanceof BindException
                                ? Optional.ofNullable(((BindException) ex).getBindingResult().getFieldError())
                                        .map(e -> e.getDefaultMessage()).orElse("请求参数错误")
                                : ex instanceof ConstraintViolationException
                                        ? ((ConstraintViolationException) ex).getMessage()
                                        : "请求参数错误"
                );
    }
}