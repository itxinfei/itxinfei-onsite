package com.xinfei.xfdj.modules.user.error;

import com.xinfei.xfdj.common.error.ErrorCode;
import org.springframework.http.HttpStatus;

/**
 * 用户模块错误码枚举（24 §8.1：实现 ErrorCode 接口，新增码须先补 24 号字典）。
 *
 * <p>码值取自 24 已注册码，不发明新码（AGENTS §3.4）。
 *
 * @author xfdj
 * @since 1.0.0
 */
public enum UserErrorCode implements ErrorCode {

    /** 用户未登录或 token 已失效（20001，24）。 */
    TOKEN_INVALID(20001, "用户未登录或 token 已失效", HttpStatus.UNAUTHORIZED),

    /** 人脸核身失败（20004，24）。 */
    FACE_VERIFY_FAILED(20004, "人脸核身失败", HttpStatus.BAD_REQUEST),

    /** 地址簿已达上限（20023，24；{max}=上限条数）。 */
    ADDRESS_LIMIT_EXCEEDED(20023, "地址簿已达上限（{max} 条）", HttpStatus.BAD_REQUEST),

    /**
     * 地址不存在或不属于当前用户（暂用 20033「订单不存在」404 兜底）。
     * 24 暂无 C 端「地址不存在」专用码，待补码后切换（45 §8 O-60 待裁，AGENTS §3.4 禁发明码）。
     */
    ADDRESS_NOT_FOUND(20033, "地址不存在", HttpStatus.NOT_FOUND);

    private final int code;
    private final String message;
    private final HttpStatus httpStatus;

    UserErrorCode(int code, String message, HttpStatus httpStatus) {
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
