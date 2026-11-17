/**
 * 作者：心飞为你飞
 * 主页：https://gitee.com/itxinfei
 * 仓库：https://gitee.com/itxinfei/xfdj
 * 描述：运营端订单监控服务（08 §5.6：全量订单 / 详情 / 完整轨迹 / 退款工单 / 退款审核）。
 */
package com.xinfei.xfdj.modules.order.service;

import com.xinfei.xfdj.common.web.PageResult;
import com.xinfei.xfdj.modules.order.dto.AdminFullTrackResp;
import com.xinfei.xfdj.modules.order.dto.AdminOrderListResp;
import com.xinfei.xfdj.modules.order.dto.AdminRefundResp;
import com.xinfei.xfdj.modules.order.dto.OrderDetailResp;
import com.xinfei.xfdj.modules.order.dto.RefundAuditReq;

/**
 * 运营端订单监控服务（08 §5.6：全量订单 / 详情 / 完整轨迹 / 退款工单 / 退款审核）。
 *
 * <p>仅操作 xfdj-order 本域表（AGENTS §6.1 模块所有权）；状态迁移统一走
 * {@code OrderStateMachine.fire}（25 §5.1，必写 order_status_log）。
 *
 * @author xfdj
 * @since 1.0.0
 */
public interface AdminOrderMonitorService {

    /**
     * 全量订单分页列表（status 精确、keyword 模糊匹配订单号/收件人姓名）。
     *
     * @param status   状态值（可空=全部，25 §1.1 十四态）
     * @param keyword  关键词（可空）
     * @param page     页码（从 1 开始）
     * @param pageSize 每页条数
     * @return 分页结果
     */
    PageResult<AdminOrderListResp> list(Integer status, String keyword, int page, int pageSize);

    /**
     * 订单详情（运营视角，不校验 C 端用户归属）。
     *
     * @param orderNo 订单编号
     * @return 详情视图
     * @throws com.xinfei.xfdj.modules.order.error.OrderErrorCode#ORDER_NOT_FOUND 订单不存在
     */
    OrderDetailResp detail(String orderNo);

    /**
     * 完整履约轨迹（轨迹点 + 状态变更留痕）。
     *
     * @param orderNo 订单编号
     * @return 轨迹聚合视图
     * @throws com.xinfei.xfdj.modules.order.error.OrderErrorCode#ORDER_NOT_FOUND 订单不存在
     */
    AdminFullTrackResp fullTrack(String orderNo);

    /**
     * 退款工单分页列表。
     *
     * @param status   退款单状态（可空=全部，07 §2 order_refund）
     * @param page     页码（从 1 开始）
     * @param pageSize 每页条数
     * @return 分页结果
     */
    PageResult<AdminRefundResp> refundList(Integer status, int page, int pageSize);

    /**
     * 退款审核（通过 9→10 / 驳回 9→7，25 §2.1；幂等 + order_status_log 留痕）。
     *
     * @param refundId 退款单 ID
     * @param req      审核结论与意见
     * @param adminId  当前运营账号 ID
     * @throws com.xinfei.xfdj.modules.order.error.AdminOpsErrorCode#REFUND_NOT_FOUND         退款单不存在（40003）
     * @throws com.xinfei.xfdj.modules.order.error.AdminOpsErrorCode#REFUND_ALREADY_HANDLED  已处理幂等（40004）
     * @throws com.xinfei.xfdj.modules.order.error.OrderErrorCode#ORDER_STATUS_INVALID       非法状态转换（20007）
     */
    void auditRefund(Long refundId, RefundAuditReq req, long adminId);
}
