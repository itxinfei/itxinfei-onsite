/**
 * 作者：心飞为你飞
 * 主页：https://gitee.com/itxinfei
 * 仓库：https://gitee.com/itxinfei/onsite
 * 描述：运营端订单监控服务（08 §5.6：全量订单 / 详情 / 完整轨迹 / 退款工单 / 退款审核）。
 */
package com.itxinfei.onsite.modules.order.service;

import java.time.LocalDateTime;

import com.itxinfei.onsite.common.web.PageResult;
import com.itxinfei.onsite.modules.order.dto.AdminFullTrackResp;
import com.itxinfei.onsite.modules.order.dto.AdminOrderListResp;
import com.itxinfei.onsite.modules.order.dto.AdminRefundResp;
import com.itxinfei.onsite.modules.order.dto.GpsTrailResp;
import com.itxinfei.onsite.modules.order.dto.OrderDetailResp;
import com.itxinfei.onsite.modules.order.dto.RefundAuditReq;

/**
 * 运营端订单监控服务（08 §5.6：全量订单 / 详情 / 完整轨迹 / 退款工单 / 退款审核）。
 *
 * <p>仅操作 itxinfei-onsite-order 本域表（AGENTS §6.1 模块所有权）；状态迁移统一走
 * {@code OrderStateMachine.fire}（25 §5.1，必写 order_status_log）。
 *
 * @author itxinfei-onsite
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
     * @throws com.itxinfei.onsite.modules.order.error.OrderErrorCode#ORDER_NOT_FOUND 订单不存在
     */
    OrderDetailResp detail(String orderNo);

    /**
     * 完整履约轨迹（轨迹点 + 状态变更留痕）。
     *
     * @param orderNo 订单编号
     * @return 轨迹聚合视图
     * @throws com.itxinfei.onsite.modules.order.error.OrderErrorCode#ORDER_NOT_FOUND 订单不存在
     */
    AdminFullTrackResp fullTrack(String orderNo);

    /**
     * GPS 轨迹回放（08 §5.29 G21：订单维度 GPS 坐标序列 + 速度 + 时间戳 + 里程，支持时间范围筛选）。
     *
     * @param orderNo 订单编号
     * @param from    起始时间（可空）
     * @param to      结束时间（可空）
     * @return 轨迹点序列 + 总里程
     */
    GpsTrailResp gpsTrail(String orderNo, LocalDateTime from, LocalDateTime to);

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
     * @throws com.itxinfei.onsite.modules.order.error.AdminOpsErrorCode#REFUND_NOT_FOUND         退款单不存在（40003）
     * @throws com.itxinfei.onsite.modules.order.error.AdminOpsErrorCode#REFUND_ALREADY_HANDLED  已处理幂等（40004）
     * @throws com.itxinfei.onsite.modules.order.error.OrderErrorCode#ORDER_STATUS_INVALID       非法状态转换（20007）
     */
    void auditRefund(Long refundId, RefundAuditReq req, long adminId);

    /**
     * 全量待派单池（08 §5.5：status=1 全量，下单时间升序）。
     *
     * @return 待派单列表项（地址快照 mobile 已脱敏）
     */
    java.util.List<com.itxinfei.onsite.modules.order.dto.AdminOrderPoolResp> pool();

    /**
     * 强制取消（08 §5.5：0/1/2→12，25 §2.1；状态机校验前置，非法状态 20007）。
     *
     * <p>退款口径：未支付（0）无退款；已支付（1/2）全额退款（M1 Mock 通道，仅记录金额）。
     *
     * @param orderNo 订单编号
     * @param req     取消原因
     * @param adminId 当前运营账号 ID
     * @return 退款金额（分，String 出参，10 §1）
     * @throws com.itxinfei.onsite.modules.order.error.OrderErrorCode#ORDER_NOT_FOUND    订单不存在
     * @throws com.itxinfei.onsite.modules.order.error.OrderErrorCode#ORDER_STATUS_INVALID 非法状态转换（20007）
     */
    String forceCancel(String orderNo, com.itxinfei.onsite.modules.order.dto.AdminOrderCancelReq req, long adminId);

    /**
     * 派单效率统计（08 §5.5）。
     *
     * @return 待派单数 / 今日新增 / 今日已派单 / 待派单平均等待时长（分钟）
     */
    com.itxinfei.onsite.modules.order.dto.AdminDispatchStatsResp dispatchStats();
}
