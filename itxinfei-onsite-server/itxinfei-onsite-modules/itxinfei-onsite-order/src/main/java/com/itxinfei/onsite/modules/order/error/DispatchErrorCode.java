/**
 * 作者：心飞为你飞
 * 主页：https://gitee.com/itxinfei
 * 仓库：https://gitee.com/itxinfei/onsite
 * 描述：派单/履约错误码枚举（24 §3 30xxx 段，仅收录本模块已用码；禁止自造码）。
 */
package com.itxinfei.onsite.modules.order.error;

import org.springframework.http.HttpStatus;

import com.itxinfei.onsite.common.error.ErrorCode;

import lombok.Getter;

/**
 * 派单/履约错误码枚举（24 §3 30xxx 段，仅收录本模块已用码；禁止自造码）。
 *
 * <p>30xxx 段为商户/技师域错误码（24 §1.2），派单/履约操作虽归 order 模块实现，
 * 但按段位独立成枚举（同 OrderErrorCode 20xxx 段并列）。
 *
 * @author itxinfei-onsite
 * @since 1.0.0
 */
@Getter
public enum DispatchErrorCode implements ErrorCode {

    /** 技师 ID 不存在（30005，24 §3）。 */
    THERAPIST_NOT_FOUND(30005, "技师 ID 不存在", HttpStatus.NOT_FOUND),

    /** 该商户无权操作此技师（30006，24 §3）。 */
    MERCHANT_NO_PERMISSION(30006, "该商户无权操作此技师", HttpStatus.FORBIDDEN),

    /** 技师审核未通过，不可派单（30007，24 §3）。 */
    THERAPIST_NOT_APPROVED(30007, "技师审核未通过，不可派单", HttpStatus.BAD_REQUEST),

    /** 派单失败：该技师正在服务中（30012，24 §3）。 */
    THERAPIST_IN_SERVICE(30012, "派单失败：该技师正在服务中", HttpStatus.BAD_REQUEST),

    /** 派单失败：技师超出服务半径（30013，24 §3）。 */
    THERAPIST_OUT_OF_RADIUS(30013, "派单失败：技师超出服务半径", HttpStatus.BAD_REQUEST),

    /** 派单失败：技师已离线（30014，24 §3）。 */
    THERAPIST_OFFLINE(30014, "派单失败：技师已离线", HttpStatus.BAD_REQUEST),

    /** 接单失败：该单已被他人接单（30015，24 §3）。 */
    ORDER_ALREADY_TAKEN(30015, "接单失败：该单已被他人接单", HttpStatus.BAD_REQUEST),

    /** 接单失败：技师当日接单已达上限（30016，24 §3）。 */
    THERAPIST_DAILY_LIMIT(30016, "接单失败：技师当日接单已达上限", HttpStatus.BAD_REQUEST),

    /** 服务完成校验失败：实际服务时长不足（20032，24 §2 · 段位豁免冻结在 20xxx，24 §2 注）。 */
    SERVICE_DURATION_INSUFFICIENT(20032, "服务完成校验失败：实际服务时长不足", HttpStatus.BAD_REQUEST);

    private final int code;
    private final String message;
    private final HttpStatus httpStatus;

    DispatchErrorCode(int code, String message, HttpStatus httpStatus) {
        this.code = code;
        this.message = message;
        this.httpStatus = httpStatus;
    }

    @Override
    public HttpStatus httpStatus() {
        return httpStatus;
    }
}