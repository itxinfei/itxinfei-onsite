package com.xinfei.xfdj.common.error;

import lombok.Getter;

/**
 * 异常层次基类（13 §3.1）：携带错误码字典中的 {@link ErrorCode}。
 *
 * @author xfdj
 * @since 1.0.0
 */
@Getter
public class BaseException extends RuntimeException {

    private final transient ErrorCode errorCode;

    protected BaseException(ErrorCode errorCode) {
        super(errorCode.getMessage());
        this.errorCode = errorCode;
    }

    protected BaseException(ErrorCode errorCode, String message) {
        super(message);
        this.errorCode = errorCode;
    }

    protected BaseException(ErrorCode errorCode, String message, Throwable cause) {
        super(message, cause);
        this.errorCode = errorCode;
    }
}
