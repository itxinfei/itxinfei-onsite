/**
 * 作者：心飞为你飞
 * 主页：https://gitee.com/itxinfei
 * 仓库：https://gitee.com/itxinfei/xfdj
 * 描述：订单模块错误码枚举（24 §2 20xxx 段，仅收录本模块已用码；禁止自造码）。
 */
package com.xinfei.xfdj.modules.order.error;

import org.springframework.http.HttpStatus;

import com.xinfei.xfdj.common.error.ErrorCode;

import lombok.Getter;

/**
 * 订单模块错误码枚举（24 §2 20xxx 段，仅收录本模块已用码；禁止自造码）。
 *
 * <p>优惠券已使用/已冻结等场景暂无专用码，走 {@code ParamException}（10002）兜底，
 * 待 24 补码后切换（同 catalog 模块越权处理模式）。
 *
 * @author xfdj
 * @since 1.0.0
 */
@Getter
public enum OrderErrorCode implements ErrorCode {

    /** 订单状态不允许该操作（20007，24）。 */
    ORDER_STATUS_INVALID(20007, "订单状态不允许该操作", HttpStatus.BAD_REQUEST),

    /** 重复支付，请勿重复提交（20008，24）。 */
    DUPLICATE_PAY(20008, "重复支付，请勿重复提交", HttpStatus.BAD_REQUEST),

    /** 优惠券不可用：已过有效期（20010，24）。 */
    COUPON_EXPIRED(20010, "优惠券不可用：已过有效期", HttpStatus.BAD_REQUEST),

    /** 优惠券不可用：未达到门槛金额（20011，24）。 */
    COUPON_BELOW_THRESHOLD(20011, "优惠券不可用：未达到门槛金额", HttpStatus.BAD_REQUEST),

    /** 优惠券不可用：服务范围不符（20012，24）。 */
    COUPON_SCOPE_MISMATCH(20012, "优惠券不可用：服务范围不符", HttpStatus.BAD_REQUEST),

    /** 订单金额与试算结果不一致（20014，24）。 */
    AMOUNT_MISMATCH(20014, "订单金额与试算结果不一致", HttpStatus.BAD_REQUEST),

    /** 取消订单失败：已超时不可取消（20018，24）。 */
    CANCEL_TIMEOUT(20018, "取消订单失败：已超时不可取消", HttpStatus.BAD_REQUEST),

    /** 服务中不可取消订单（20029，24）。 */
    IN_SERVICE_CANNOT_CANCEL(20029, "服务中不可取消订单", HttpStatus.BAD_REQUEST),

    /** 服务尚未开始，不可提前评价（20019，24）。 */
    REVIEW_NOT_ALLOWED(20019, "服务尚未开始，不可提前评价", HttpStatus.BAD_REQUEST),

    /** 已经评价过该订单（20020，24）。 */
    REVIEW_DUPLICATE(20020, "已经评价过该订单", HttpStatus.BAD_REQUEST),

    /** 订单不存在（20033，24）。 */
    ORDER_NOT_FOUND(20033, "订单不存在", HttpStatus.NOT_FOUND);

    private final int code;
    private final String message;
    private final HttpStatus httpStatus;

    OrderErrorCode(int code, String message, HttpStatus httpStatus) {
        this.code = code;
        this.message = message;
        this.httpStatus = httpStatus;
    }

    @Override
    public HttpStatus httpStatus() {
        return httpStatus;
    }
}