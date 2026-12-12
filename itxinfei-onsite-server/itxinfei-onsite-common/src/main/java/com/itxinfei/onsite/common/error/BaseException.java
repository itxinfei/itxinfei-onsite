/**
 * 作者：心飞为你飞
 * 主页：https://gitee.com/itxinfei
 * 仓库：https://gitee.com/itxinfei/onsite
 * 描述：异常层次基类（13 §3.1）：携带错误码字典中的 ErrorCode。
 */
package com.itxinfei.onsite.common.error;

import lombok.Getter;

/**
 * 异常层次基类（13 §3.1）：携带错误码字典中的 {@link ErrorCode}。
 *
 * @author itxinfei-onsite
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
