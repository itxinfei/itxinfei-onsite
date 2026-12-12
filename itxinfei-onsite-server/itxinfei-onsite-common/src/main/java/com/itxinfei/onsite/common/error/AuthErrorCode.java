/**
 * 作者：心飞为你飞
 * 主页：https://gitee.com/itxinfei
 * 仓库：https://gitee.com/itxinfei/onsite
 * 描述：鉴权类错误码（跨端通用，24 §3）。
 */
package com.itxinfei.onsite.common.error;

import java.util.Arrays;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

import lombok.Getter;
import org.springframework.http.HttpStatus;

/**
 * 鉴权类错误码（跨端通用，24 §3）。
 *
 * <p>承载 Sa-Token 未登录/令牌失效语义，由 {@code GlobalExceptionHandler} 统一映射 HTTP 401。
 * 24 未按端分设未登录码（30xxx/40xxx 无对应项），全端复用 20001（24 §1：20xxx 含「未登录」）。
 *
 * @author itxinfei-onsite
 * @since 1.0.0
 */
@Getter
public enum AuthErrorCode implements ErrorCode {

    /** 未登录或 token 已失效（24 §3，HTTP 401，前端清登录态跳登录页）。 */
    NOT_LOGIN(20001, "用户未登录或 token 已失效", HttpStatus.UNAUTHORIZED);

    private final int code;

    private final String message;

    private final HttpStatus httpStatus;

    AuthErrorCode(int code, String message, HttpStatus httpStatus) {
        this.code = code;
        this.message = message;
        this.httpStatus = httpStatus;
    }

    private static final Map<Integer, AuthErrorCode> REGISTRY = Arrays.stream(values())
            .collect(Collectors.toMap(AuthErrorCode::getCode, Function.identity()));

    /**
     * 按 code 反查枚举。
     */
    public static AuthErrorCode of(int code) {
        return REGISTRY.get(code);
    }
}
