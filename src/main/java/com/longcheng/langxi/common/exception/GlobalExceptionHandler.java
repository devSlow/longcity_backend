package com.longcheng.langxi.common.exception;

import com.longcheng.langxi.common.result.Result;
import com.longcheng.langxi.common.result.ResultCodeEnum;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import javax.servlet.http.HttpServletResponse;

@Slf4j
@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(BusinessException.class)
    public Result<Void> handleBusinessException(BusinessException e, HttpServletResponse response) {
        if (response.isCommitted()) {
            return null;
        }
        ResultCodeEnum code = e.getResultCode() != null ? e.getResultCode() : ResultCodeEnum.FAIL;
        response.setStatus(code.getCode());
        return Result.fail(code, e.getMessage());
    }

    @ExceptionHandler(IllegalArgumentException.class)
    public Result<Void> handleIllegalArgument(IllegalArgumentException e, HttpServletResponse response) {
        if (response.isCommitted()) {
            return null;
        }
        response.setStatus(HttpStatus.BAD_REQUEST.value());
        return Result.fail(e.getMessage());
    }

    @ExceptionHandler(RuntimeException.class)
    public Result<Void> handleRuntime(RuntimeException e, HttpServletResponse response) {
        if (response.isCommitted()) {
            return null;
        }
        log.error("服务器内部错误", e);
        response.setStatus(HttpStatus.INTERNAL_SERVER_ERROR.value());
        return Result.fail("服务器内部错误");
    }
}
