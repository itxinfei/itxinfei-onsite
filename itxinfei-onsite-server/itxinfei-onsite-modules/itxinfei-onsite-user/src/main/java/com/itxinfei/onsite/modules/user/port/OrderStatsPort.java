/**
 * 作者：心飞为你飞
 * 主页：https://gitee.com/itxinfei
 * 仓库：https://gitee.com/itxinfei/onsite
 * 描述：订单统计消费端口（PIPL 后三接口依赖，O-65 M1 后行批次）。
 */
package com.itxinfei.onsite.modules.user.port;

/**
 * 订单统计消费端口（PIPL 后三接口依赖，O-65 M1 后行批次）。
 *
 * <p>依赖倒置解循环：itxinfei-onsite-order 已依赖 itxinfei-onsite-user（UserApi），user 不可反向依赖 order，
 * 故由消费方（user）定义端口、提供方（order）实现（同 {@code TherapistOwnershipVerifier}
 * 下沉 starter 的端口反转先例，O-77）。Spring DI 自动注入 order 侧实现。
 *
 * <p>消费场景（08 §2.9 · 19 §7）：
 * <ul>
 *   <li>data-summary：{@link #countByUserId} 返回订单数摘要项</li>
 *   <li>account-deactivate：{@link #hasActiveByUserId} + {@link #hasProcessingRefundByUserId}
 *       校验"无进行中的订单/无售后"前置条件</li>
 * </ul>
 *
 * @author itxinfei-onsite
 * @since 1.0.0
 */
public interface OrderStatsPort {

    /**
     * 统计用户订单总数（全部状态，含已取消/已退款，data-summary 摘要项）。
     *
     * @param userId 用户 ID
     * @return 订单总数
     */
    long countByUserId(Long userId);

    /**
     * 是否存在进行中的订单（非终态：status NOT IN 11 已退款 / 12 已取消 / 13 已分账，
     * 25 §1.1 十四态；含待支付 0——有待支付订单亦不可注销）。
     *
     * @param userId 用户 ID
     * @return true=存在进行中订单
     */
    boolean hasActiveByUserId(Long userId);

    /**
     * 是否存在处理中的退款/售后单（order_refund.status IN 0 申请 / 1 审核通过 / 2 打款中；
     * 3 已成功 / 4 已驳回不计，07 §2 order_refund）。
     *
     * @param userId 用户 ID
     * @return true=存在处理中退款
     */
    boolean hasProcessingRefundByUserId(Long userId);
}