/**
 * 作者：心飞为你飞
 * 主页：https://gitee.com/itxinfei
 * 仓库：https://gitee.com/itxinfei/onsite
 * 描述：工单域对外 API（Spring Modulith 跨模块契约，13 §16.1：api = 接口 + DTO）。
 */
package com.itxinfei.onsite.modules.ticket.api;

/**
 * 工单域对外 API（Spring Modulith 跨模块契约，13 §16.1：api = 接口 + DTO）。
 *
 * <p>归 itxinfei-onsite-ticket 模块暴露；itxinfei-onsite-safety 等其他模块须经本接口建工单，
 * 不得直接注入 {@code TicketMapper} / {@code TicketService}（AGENTS.md §6.1 模块所有权）。
 *
 * @author itxinfei-onsite
 * @since 1.0.0
 */
public interface TicketApi {

    /**
     * 创建紧急 P0 工单（sos-alert 流程③，08 §5.28：自动创建 P0 工单，SLA 5min）。
     *
     * <p>类型固定 5=紧急（14 ticket_type 字典）、优先级固定 0=P0；
     * 工单状态机 90-95 由工单域承载（25 §8.2）。
     *
     * @param userId      触发用户 ID
     * @param orderNo     关联订单编号
     * @param title       工单标题
     * @param description 工单描述（含 GPS/证据摘要）
     * @return 工单编号（TK+yyMMdd+seq）
     */
    String createEmergencyTicket(Long userId, String orderNo, String title, String description);

    /**
     * 创建安全告警工单（注册 ticket_type=5 紧急，优先级由调用方传入；08 §5.29 G21 偏离路线 P1）。
     *
     * @param userId      用户 ID（所属订单用户侧）
     * @param orderNo     订单编号
     * @param title       工单标题
     * @param description 工单描述
     * @param priority    优先级（1=P1）
     * @return 工单编号
     */
    String createSafetyAlertTicket(Long userId, String orderNo, String title, String description, int priority);
}
