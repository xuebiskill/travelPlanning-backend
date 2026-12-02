package com.attraction.exception;

/**
 * 通用业务异常，由 GlobalException 统一转换为 400 响应体。
 */
public class BizException extends BaseException {

    public BizException() {
    }

    public BizException(String msg) {
        super(msg);
    }
}