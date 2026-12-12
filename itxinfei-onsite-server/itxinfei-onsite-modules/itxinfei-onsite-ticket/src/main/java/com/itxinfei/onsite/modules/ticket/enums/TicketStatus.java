/**
 * 作者：心飞为你飞
 * 主页：https://gitee.com/itxinfei
 * 仓库：https://gitee.com/itxinfei/onsite
 * 描述：工单状态枚举（六态机 90-95，25 §8.1 / 01 §4.7）。
 */
package com.itxinfei.onsite.modules.ticket.enums;

import com.itxinfei.onsite.common.error.SystemErrorCode;
import com.itxinfei.onsite.common.error.BusinessException;

import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;
import java.util.stream.Stream;

/**
 * 工单状态枚举（六态机 90-95，25 §8.1 / 01 §4.7）。
 *
 * <p>独立于主订单状态机，投诉工单不占 order.status 值域。
 *
 * @author itxinfei-onsite
 * @since 1.0.0
 */
public enum TicketStatus {

    SUBMITTED(90, "投诉提交"),
    ACCEPTED(91, "客服受理"),
    EVIDENCING(92, "双方举证"),
    JUDGED(93, "运营裁决"),
    EXECUTING(94, "执行中"),
    CLOSED(95, "已关闭");

    private final int value;
    private final String label;

    private static final Map<Integer, TicketStatus> BY_VALUE =
            Stream.of(values()).collect(Collectors.toMap(TicketStatus::getValue, Function.identity()));

    TicketStatus(int value, String label) {
        this.value = value;
        this.label = label;
    }

    public int getValue() {
        return value;
    }

    public String getLabel() {
        return label;
    }

    /** 按 status 值取枚举，非法值抛系统异常。 */
    public static TicketStatus of(int value) {
        TicketStatus status = BY_VALUE.get(value);
        if (status == null) {
            throw new BusinessException(SystemErrorCode.DB_ERROR,
                    "未注册的工单状态值: " + value);
        }
        return status;
    }

    /** 是否终态（95，只读不可迁移）。 */
    public boolean isTerminal() {
        return this == CLOSED;
    }
}