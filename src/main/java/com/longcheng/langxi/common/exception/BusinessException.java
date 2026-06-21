package com.longcheng.langxi.common.exception;

import com.longcheng.langxi.common.result.ResultCodeEnum;
import lombok.Getter;

@Getter
public class BusinessException extends RuntimeException {

    private final ResultCodeEnum resultCode;

    public BusinessException(String message) {
        this(ResultCodeEnum.FAIL, message);
    }

    public BusinessException(ResultCodeEnum resultCode, String message) {
        super(message);
        this.resultCode = resultCode;
    }
}
