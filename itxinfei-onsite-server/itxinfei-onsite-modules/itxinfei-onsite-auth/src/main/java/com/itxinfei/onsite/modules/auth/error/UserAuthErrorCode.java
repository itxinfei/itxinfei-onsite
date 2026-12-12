/**
 * 作者：心飞为你飞
 * 主页：https://gitee.com/itxinfei
 * 仓库：https://gitee.com/itxinfei/onsite
 * 描述：认证模块错误码枚举（24 §8.1：实现 ErrorCode 接口，新增码须先补 24 号字典）。
 */
package com.itxinfei.onsite.modules.auth.error;

import com.itxinfei.onsite.common.error.ErrorCode;
import org.springframework.http.HttpStatus;

/**
 * 认证模块错误码枚举（24 §8.1：实现 ErrorCode 接口，新增码须先补 24 号字典）。
 *
 * <p>码值取自 24 已注册码，不发明新码（AGENTS §3.4）。
 *
 * @author itxinfei-onsite
 * @since 1.0.0
 */
public enum UserAuthErrorCode implements ErrorCode {

    /** 通用参数校验失败（10002，24）。 */
    PARAM_INVALID(10002, "参数校验失败", HttpStatus.BAD_REQUEST),

    /** 用户未登录或 token 已失效（20001，24）。 */
    TOKEN_INVALID(20001, "用户未登录或 token 已失效", HttpStatus.UNAUTHORIZED),

    /** 短信验证码错误（20002，24；{arg}=剩余次数）。 */
    SMS_CODE_ERROR(20002, "验证码错误，剩余 {arg} 次", HttpStatus.BAD_REQUEST),

    /** 短信验证码发送过频繁（20003，24）。 */
    SMS_SEND_TOO_FREQUENT(20003, "短信验证码发送过频繁", HttpStatus.TOO_MANY_REQUESTS),

    /** 身份证实名信息不匹配（20026，24）。 */
    REAL_NAME_MISMATCH(20026, "身份证实名信息不匹配", HttpStatus.BAD_REQUEST),

    /** 公安实名二要素验证失败（90017，24）。 */
    ID_CARD_VERIFY_FAIL(90017, "公安实名二要素验证失败", HttpStatus.BAD_REQUEST);

    private final int code;
    private final String message;
    private final HttpStatus httpStatus;

    UserAuthErrorCode(int code, String message, HttpStatus httpStatus) {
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
