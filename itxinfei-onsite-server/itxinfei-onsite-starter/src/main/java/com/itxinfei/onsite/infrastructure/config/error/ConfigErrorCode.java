/**
 * 作者：心飞为你飞
 * 主页：https://gitee.com/itxinfei
 * 仓库：https://gitee.com/itxinfei/onsite
 * 描述：配置中心错误码（24 §6 已注册 90024/90025，35 §7）。
 */
package com.itxinfei.onsite.infrastructure.config.error;

import com.itxinfei.onsite.common.error.ErrorCode;
import org.springframework.http.HttpStatus;

/**
 * 配置中心错误码（24 §6 已注册 90024/90025，35 §7）。
 *
 * <p>90xxx 段为 ConfigService 内部校验码，不进 24 §7.4 网关第三方映射矩阵（35 §7）。
 *
 * @author itxinfei-onsite
 * @since 1.0.0
 */
public enum ConfigErrorCode implements ErrorCode {

    /** 配置参数值不合法（未通过 allowed_range 校验，24 90024）。 */
    CONFIG_VALUE_INVALID(90024, "配置参数值不合法（未通过 allowed_range 校验）", HttpStatus.BAD_REQUEST),

    /** 配置参数键不存在（24 90025）。 */
    CONFIG_KEY_NOT_FOUND(90025, "配置参数键不存在", HttpStatus.BAD_REQUEST);

    private final int code;

    private final String message;

    private final HttpStatus httpStatus;

    ConfigErrorCode(int code, String message, HttpStatus httpStatus) {
        this.code = code;
        this.message = message;
        this.httpStatus = httpStatus;
    }

    @Override
    public int getCode() {
        return code;
    }

    @Override
    public String getMessage() {
        return message;
    }

    @Override
    public HttpStatus httpStatus() {
        return httpStatus;
    }
}
