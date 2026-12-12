/**
 * 作者：心飞为你飞
 * 主页：https://gitee.com/itxinfei
 * 仓库：https://gitee.com/itxinfei/onsite
 * 描述：商户端错误码（24 §4 30xxx 段，仅收录本模块已用码；禁止自造码）。
 */
package com.itxinfei.onsite.modules.merchant.error;

import com.itxinfei.onsite.common.error.ErrorCode;
import lombok.Getter;
import org.springframework.http.HttpStatus;

/**
 * 商户端错误码（24 §4 30xxx 段，仅收录本模块已用码；禁止自造码）。
 *
 * @author itxinfei-onsite
 * @since 1.0.0
 */
@Getter
public enum MerchantErrorCode implements ErrorCode {

    /** 商户未入驻或入驻审核未通过（30001）。 */
    NOT_REGISTERED(30001, "商户未入驻或入驻审核未通过", HttpStatus.FORBIDDEN),

    /** 商户账户已被冻结（30002）。 */
    FROZEN(30002, "商户账户已被冻结", HttpStatus.FORBIDDEN),

    /** 子账号权限不足（30009）。 */
    STAFF_PERMISSION_DENIED(30009, "子账号权限不足", HttpStatus.FORBIDDEN);

    private final int code;
    private final String message;
    private final HttpStatus httpStatus;

    MerchantErrorCode(int code, String message, HttpStatus httpStatus) {
        this.code = code;
        this.message = message;
        this.httpStatus = httpStatus;
    }
}