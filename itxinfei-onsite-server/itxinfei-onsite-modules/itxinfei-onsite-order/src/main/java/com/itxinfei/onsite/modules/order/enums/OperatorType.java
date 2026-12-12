/**
 * 作者：心飞为你飞
 * 主页：https://gitee.com/itxinfei
 * 仓库：https://gitee.com/itxinfei/onsite
 * 描述：状态变更操作方类型（07 §2 order_status_log.operator_type，25 附录 A）。
 */
package com.itxinfei.onsite.modules.order.enums;

import lombok.Getter;

/**
 * 状态变更操作方类型（07 §2 order_status_log.operator_type，25 附录 A）。
 *
 * @author itxinfei-onsite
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
    SYSTEM(5, "系统"),

    /** 商户代操作（08 §3 M1 双主体：商户 token 代技师履约，operator_id = 商户 ID）。 */
    MERCHANT_DELEGATE(6, "商户代操作");

    private final int value;
    private final String label;

    OperatorType(int value, String label) {
        this.value = value;
        this.label = label;
    }
}