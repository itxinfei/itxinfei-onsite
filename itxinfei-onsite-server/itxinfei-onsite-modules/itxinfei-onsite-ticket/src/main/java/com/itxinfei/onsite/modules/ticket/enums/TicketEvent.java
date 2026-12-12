/**
 * 作者：心飞为你飞
 * 主页：https://gitee.com/itxinfei
 * 仓库：https://gitee.com/itxinfei/onsite
 * 描述：工单状态机事件枚举（25 §8.2 转换边）。
 */
package com.itxinfei.onsite.modules.ticket.enums;

/**
 * 工单状态机事件枚举（25 §8.2 转换边）。
 *
 * <p>5 个语义事件覆盖 7 条转换边：
 * <ul>
 *   <li>ACCEPT — 90→91 客服认领</li>
 *   <li>EVIDENCE — 91→92 发起举证（48h 举证期）</li>
 *   <li>JUDGE — 91→93 快速裁决 / 92→93 举证完毕裁决</li>
 *   <li>EXECUTE — 93→94 裁决确定执行动作（退款/扣分/暂停等）</li>
 *   <li>CLOSE — 93→95 裁决维持/撤回 / 94→95 执行完毕归档</li>
 * </ul>
 *
 * @author itxinfei-onsite
 * @since 1.0.0
 */
public enum TicketEvent {

    ACCEPT("客服受理"),
    EVIDENCE("发起举证"),
    JUDGE("运营裁决"),
    EXECUTE("执行裁决"),
    CLOSE("关闭工单");

    private final String label;

    TicketEvent(String label) {
        this.label = label;
    }

    public String getLabel() {
        return label;
    }
}