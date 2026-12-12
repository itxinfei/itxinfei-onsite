/**
 * 作者：心飞为你飞
 * 主页：https://gitee.com/itxinfei
 * 仓库：https://gitee.com/itxinfei/onsite
 * 描述：技师端错误码（24 §4 30xxx 段，仅收录本模块已用码；禁止自造码）。
 */
package com.itxinfei.onsite.modules.therapist.error;

import com.itxinfei.onsite.common.error.ErrorCode;
import lombok.Getter;
import org.springframework.http.HttpStatus;

/**
 * 技师端错误码（24 §4 30xxx 段，仅收录本模块已用码；禁止自造码）。
 *
 * <p>排班时段冲突等通用参数校验走 {@code SystemErrorCode.PARAM_INVALID}（10002），
 * 与 merchant 模块用法一致。
 *
 * @author itxinfei-onsite
 * @since 1.0.0
 */
@Getter
public enum TherapistErrorCode implements ErrorCode {

    /** 技师已存在绑定关系（30004）。 */
    ALREADY_BOUND(30004, "技师已存在绑定关系", HttpStatus.BAD_REQUEST),

    /** 技师 ID 不存在（30005）。 */
    NOT_FOUND(30005, "技师 ID 不存在", HttpStatus.NOT_FOUND),

    /** 该商户无权操作此技师（30006）。 */
    MERCHANT_PERMISSION_DENIED(30006, "该商户无权操作此技师", HttpStatus.FORBIDDEN),

    /** 短信验证码错误（20002，24；{arg}=剩余次数；技师端认证复用 C 端口径）。 */
    SMS_CODE_ERROR(20002, "验证码错误，剩余 {arg} 次", HttpStatus.BAD_REQUEST),

    /** 短信验证码发送过频繁（20003，24；技师端认证复用 C 端口径）。 */
    SMS_SEND_TOO_FREQUENT(20003, "短信验证码发送过频繁", HttpStatus.TOO_MANY_REQUESTS),

    /** 技师排班时间不能早于当前（30023）。 */
    SCHEDULE_DATE_EXPIRED(30023, "技师排班时间不能早于当前", HttpStatus.BAD_REQUEST);

    private final int code;
    private final String message;
    private final HttpStatus httpStatus;

    TherapistErrorCode(int code, String message, HttpStatus httpStatus) {
        this.code = code;
        this.message = message;
        this.httpStatus = httpStatus;
    }
}