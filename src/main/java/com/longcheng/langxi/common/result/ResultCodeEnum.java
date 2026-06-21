package com.longcheng.langxi.common.result;

import lombok.Getter;

@Getter
public enum ResultCodeEnum {
    SUCCESS(200, "success"),
    FAIL(400, "fail"),
    NOT_FOUND(404, "not_found"),
    FORBIDDEN(403, "forbidden"),
    INTERNAL_ERROR(500, "internal_error"),
    RATE_LIMITED(429, "rate_limited"),
    RITUAL_INTERVAL(400, "ritual_200_day_limit");

    private final int code;
    private final String message;

    ResultCodeEnum(int code, String message) {
        this.code = code;
        this.message = message;
    }
}
