/**
 * 作者：心飞为你飞
 * 主页：https://gitee.com/itxinfei
 * 仓库：https://gitee.com/itxinfei/onsite
 * 描述：订单状态枚举（25 §1.1 十四态；6a 子态由 confirm_status 字段承载，不占 status 值）。
 */
package com.itxinfei.onsite.modules.order.enums;

import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import com.itxinfei.onsite.common.error.SystemErrorCode;
import com.itxinfei.onsite.common.error.BusinessException;

import lombok.Getter;

/**
 * 订单状态枚举（25 §1.1 十四态；6a 子态由 confirm_status 字段承载，不占 status 值）。
 *
 * <p>终态：11 已退款 / 12 已取消 / 13 已分账（25 §2.1 行 140-142）。
 *
 * @author itxinfei-onsite
 * @since 1.0.0
 */
@Getter
public enum OrderStatus {

    /** 待支付：创建后等待支付，超时 15min 自动取消。 */
    PAY_PENDING(0, "待支付"),

    /** 待接单：支付成功，等待商户指派技师。 */
    ASSIGN_PENDING(1, "待接单"),

    /** 已派单：技师接单或商户指派，待出发。 */
    ASSIGNED(2, "已派单"),

    /** 技师出发：用户可见位置。 */
    DEPARTED(3, "技师出发"),

    /** 已到达：GPS+照片确认，服务可开始。 */
    ARRIVED(4, "已到达"),

    /** 服务中：拍照确认开始，计时开始。 */
    IN_SERVICE(5, "服务中"),

    /** 待用户确认：技师完成，待用户双步骤验收（G9 · 按 order.seconds_to_auto_complete 配置超时默认通过）。 */
    CONFIRM_PENDING(6, "待用户确认"),

    /** 已完成：用户验收或配置超时通过后进入；评价与 48h 自动好评均为 7→7 附属自环。 */
    COMPLETED(7, "已完成"),

    /** 待分账：评价完成后 24h 无售后申请进入，T+1 锚点为评价完成时刻+24h。 */
    SPLIT_PENDING(8, "待分账"),

    /** 售后中：用户投诉或退款申请。 */
    AFTER_SALE(9, "售后中"),

    /** 退款中：退款审核通过，等待微信退款回调。 */
    REFUNDING(10, "退款中"),

    /** 已退款：终态。 */
    REFUNDED(11, "已退款"),

    /** 已取消：用户/系统取消，终态。 */
    CANCELED(12, "已取消"),

    /** 已分账：分账成功，终态。 */
    SPLIT_DONE(13, "已分账");

    private final int value;
    private final String label;

    private static final Map<Integer, OrderStatus> BY_VALUE = Stream.of(values())
            .collect(Collectors.toMap(OrderStatus::getValue, Function.identity()));

    OrderStatus(int value, String label) {
        this.value = value;
        this.label = label;
    }

    /** 按 status 值取枚举，非法值抛系统异常（状态值由数据库承载，不应出现未注册值）。 */
    public static OrderStatus of(int value) {
        OrderStatus status = BY_VALUE.get(value);
        if (status == null) {
            throw new BusinessException(SystemErrorCode.DB_ERROR,
                    "未注册的订单状态值: " + value);
        }
        return status;
    }

    /** 是否终态（11/12/13，只读不可迁移）。 */
    public boolean isTerminal() {
        return this == REFUNDED || this == CANCELED || this == SPLIT_DONE;
    }
}