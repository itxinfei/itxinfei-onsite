/**
 * 作者：心飞为你飞
 * 主页：https://gitee.com/itxinfei
 * 仓库：https://gitee.com/itxinfei/onsite
 * 描述：运营端订单监控错误码（24 §5 40xxx 段，仅收录本模块已用码；禁止自造码）。
 */
package com.itxinfei.onsite.modules.order.error;

import org.springframework.http.HttpStatus;

import com.itxinfei.onsite.common.error.ErrorCode;

import lombok.Getter;

/**
 * 运营端订单监控错误码（24 §5 40xxx 段，仅收录本模块已用码；禁止自造码）。
 *
 * @author itxinfei-onsite
 * @since 1.0.0
 */
@Getter
public enum AdminOpsErrorCode implements ErrorCode {

    /** 审核流程冲突：同一资源并发审核中（40002，24）。 */
    AUDIT_CONFLICT(40002, "审核流程冲突：同一资源并发审核中", HttpStatus.BAD_REQUEST),

    /** 退款审核单不存在（40003，24）。 */
    REFUND_NOT_FOUND(40003, "退款审核单不存在", HttpStatus.NOT_FOUND),

    /** 退款审核单已处理（幂等）（40004，24）。 */
    REFUND_ALREADY_HANDLED(40004, "退款审核单已处理（幂等）", HttpStatus.BAD_REQUEST);

    private final int code;
    private final String message;
    private final HttpStatus httpStatus;

    AdminOpsErrorCode(int code, String message, HttpStatus httpStatus) {
        this.code = code;
        this.message = message;
        this.httpStatus = httpStatus;
    }

    @Override
    public HttpStatus httpStatus() {
        return httpStatus;
    }
}
