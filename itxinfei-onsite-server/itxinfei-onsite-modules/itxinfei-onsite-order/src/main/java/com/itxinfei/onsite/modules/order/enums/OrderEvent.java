/**
 * 作者：心飞为你飞
 * 主页：https://gitee.com/itxinfei
 * 仓库：https://gitee.com/itxinfei/onsite
 * 描述：订单状态机转换事件（25 §2.1 完整转换矩阵）。
 */
package com.itxinfei.onsite.modules.order.enums;

import lombok.Getter;

/**
 * 订单状态机转换事件（25 §2.1 完整转换矩阵）。
 *
 * <p>事件名与 order_status_log.event 列对齐（07 §2），
 * 命名规则：动词原型 + 名词，全大写下划线分隔。
 *
 * <p>G9 子态说明：CONFIRM_START 主状态 6→6 自环（confirm_status 0→1 由业务层承载，
 * 25 §1.2 注：6a 不占 status 值）；CONFIRM_END / CONFIRM_TIMEOUT 由 6→7。
 *
 * @author itxinfei-onsite
 * @since 1.0.0
 */
@Getter
public enum OrderEvent {

    /* ---- 支付域（0→1 / 0→12） ---- */

    /** 支付成功回调（0→1，由回调驱动，08 §6.1）。 */
    PAY_SUCCESS("pay"),

    /** 用户取消（0/1/2→12，按 refund_rule 分档退款）。 */
    USER_CANCEL("user_cancel"),

    /** 支付超时 15min 自动取消（0→12）。 */
    PAY_TIMEOUT("pay_timeout"),

    /* ---- 派单域（1→2 / 1→12 / 自环） ---- */

    /** 商户指派技师（1→2）。 */
    ASSIGN("assign"),

    /** 技师抢单（1→2）。 */
    GRAB("grab"),

    /** 运营强制指派（1→2，08 §5.5）。 */
    FORCE_ASSIGN("force_assign"),

    /** 商户拒单（1→12，全款退）。 */
    MERCHANT_REJECT("merchant_reject"),

    /** 接单超时 10min 自动取消（1→12，全款退+¥20 赠券，01 §4.1）。 */
    AUTO_CANCEL_TIMEOUT("auto_cancel_timeout"),

    /** 改派/回池自环（1→1 回池 / 2→2 改派）。 */
    REASSIGN("reassign"),

    /** 运营强制取消（0/1/2→12，08 §5.5；25 §2.1 行 107/438-440，24 码 40013）。 */
    ADMIN_CANCEL("admin_cancel"),

    /* ---- 履约域（2→3→4→5→6） ---- */

    /** 技师接单确认自环（2→2，08 §3.4）。 */
    THERAPIST_ACCEPT("accept"),

    /** 技师拒单回池（2→1）。 */
    THERAPIST_REJECT("therapist_reject"),

    /** 技师出发（2→3）。 */
    DEPART("depart"),

    /** 技师到达（3→4，GPS≤300m+拍照）。 */
    ARRIVE("arrive"),

    /** 到达超时 60min 转售后（3→9）。 */
    ARRIVE_TIMEOUT("arrive_timeout"),

    /** 服务开始（4→5，拍照确认）。 */
    START("start"),

    /** 服务结束（5→6，时长≥max(15min,标准×0.8)）。 */
    COMPLETE("complete"),

    /** 加时/加项自环（5→5，生成补差价单）。 */
    EXTEND("extend"),

    /** 补差价支付确认自环（5→5）。 */
    EXTEND_CONFIRM("extend_confirm"),

    /* ---- G9 验收域（6→7） ---- */

    /** 用户发起验收确认（6→6 自环，confirm_status 0→1）。 */
    CONFIRM_START("confirm_start"),

    /** 用户完成验收确认（6→7，confirm_status 1→2）。 */
    CONFIRM_END("confirm_end"),

    /** 验收配置超时默认通过（6→7，confirm_status 0/1→3；25 §2.1）。 */
    CONFIRM_TIMEOUT("confirm_timeout"),

    /** 用户确认服务完成自环（6→6，不迁移状态，25 §2.1 行 126）。 */
    CONFIRM_COMPLETE("confirm_complete"),

    /* ---- 评价/分账域（7→8→13） ---- */

    /** 评价附属自环（7→7，不迁移状态）。 */
    REVIEW("review"),

    /** 入 7 后 48h 未评自动好评（7→7，status 不迁移，25 §2.1 行 128）。 */
    AUTO_REVIEW_TIMEOUT("auto_review_timeout"),

    /** T+1 分账触发（7→8）。 */
    TRIGGER_SETTLE("settle"),

    /** 分账成功（8→13）。 */
    SPLIT_SUCCESS("split_success"),

    /* ---- 售后域（→9→10→11 / 回退） ---- */

    /** 退款申请（6/7/8→9）。 */
    REFUND_APPLY("refund_apply"),

    /** 运营强制终止（5/6→9）。 */
    FORCE_STOP("force_stop"),

    /** 退款审核通过（9→10）。 */
    APPROVE_REFUND("approve_refund"),

    /** 退款驳回恢复（9→7）。 */
    REJECT_REFUND("reject_refund"),

    /** 部分退款后重新分账（9→8）。 */
    PARTIAL_REFUND_SETTLE("partial_refund_settle"),

    /** 投诉后改派（9→2）。 */
    REASSIGN_AFTER_COMPLAINT("reassign_after_complaint"),

    /** 退款回调成功（10→11）。 */
    REFUND_CALLBACK("refund_callback"),

    /** 已分账售后冲正（13→9）。 */
    COMPLAINT_ROLLBACK("rollback");

    /** 事件名（写入 order_status_log.event 列）。 */
    private final String logName;

    OrderEvent(String logName) {
        this.logName = logName;
    }
}