package com.xinfei.xfdj.modules.order.enums;

import lombok.Getter;

/**
 * 状态变更操作方类型（07 §2 order_status_log.operator_type，25 附录 A）。
 *
 * @author xfdj
 * @since 1.0.0
 */
@Getter
public enum OperatorType {

    /** C 端用户。 */
    USER(1, "用户"),

    /** 商户。 */
    MERCHANT(2, "商户"),

    /** 技师。 */
    THERAPIST(3, "技师"),

    /** 运营后台。 */
    ADMIN(4, "运营"),

    /** 系统（定时任务/回调/MQ 消费）。 */
    SYSTEM(5, "系统");

    private final int value;
    private final String label;

    OperatorType(int value, String label) {
        this.value = value;
        this.label = label;
    }
}