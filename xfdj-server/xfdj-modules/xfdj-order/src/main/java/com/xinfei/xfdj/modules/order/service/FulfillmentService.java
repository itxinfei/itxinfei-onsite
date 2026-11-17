/**
 * 作者：心飞为你飞
 * 主页：https://gitee.com/itxinfei
 * 仓库：https://gitee.com/itxinfei/xfdj
 * 描述：履约服务（08 §3.4 技师端履约 + §2.5 G9 验收双确认 + §4.5 轨迹查询）。
 */
package com.xinfei.xfdj.modules.order.service;

import java.util.List;

import com.xinfei.xfdj.modules.order.dto.ArriveReq;
import com.xinfei.xfdj.modules.order.dto.OrderTrackResp;
import com.xinfei.xfdj.modules.order.dto.TrackPointResp;

/**
 * 履约服务（08 §3.4 技师端履约 + §2.5 G9 验收双确认 + §4.5 轨迹查询）。
 *
 * <p>履约域状态机事件：DEPART 2→3 / ARRIVE 3→4 / START 4→5 / COMPLETE 5→6；
 * G9 验收：CONFIRM_START 6→6 自环（confirm_status 0→1）/ CONFIRM_END 6→7（confirm_status 1→2）。
 *
 * <p>M1 简化决策：
 * <ul>
 *   <li>到达 GPS≤300m 校验：M1 后置（无腾讯地图 SDK），仅记录坐标；M2 补距离计算</li>
 *   <li>验收超时 24h 默认通过（CONFIRM_TIMEOUT）：M1 无定时基建，M2 @Scheduled/XXL-Job 补</li>
 * </ul>
 *
 * @author xfdj
 * @since 1.0.0
 */
public interface FulfillmentService {

    /**
     * 技师出发（2→3，08 §3.4）。
     *
     * @param therapistId 技师 ID
     * @param orderNo     订单编号
     */
    void depart(Long therapistId, String orderNo);

    /**
     * 技师到达（3→4，GPS+拍照，08 §3.5）。
     *
     * <p>M1 仅记录坐标与凭证，距离校验 M2 补。
     *
     * @param therapistId 技师 ID
     * @param orderNo     订单编号
     * @param req         到达请求（坐标+凭证）
     */
    void arrive(Long therapistId, String orderNo, ArriveReq req);

    /**
     * 服务开始（4→5，拍照确认，08 §3.4）。
     *
     * @param therapistId 技师 ID
     * @param orderNo     订单编号
     * @param image       开始服务拍照凭证（URL）
     */
    void start(Long therapistId, String orderNo, String image);

    /**
     * 服务完成（5→6，08 §3.4）。
     *
     * <p>校验实际服务时长 ≥ max(15min, 标准时长×0.8)，不足抛 20032（24 §2）。
     *
     * @param therapistId 技师 ID
     * @param orderNo     订单编号
     */
    void complete(Long therapistId, String orderNo);

    /**
     * 用户发起验收确认（G9 · 6→6 自环，confirm_status 0→1，08 §2.5）。
     *
     * @param userId  用户 ID
     * @param orderNo 订单编号
     */
    void confirmStart(Long userId, String orderNo);

    /**
     * 用户完成验收确认（G9 · 6→7，confirm_status 1→2，08 §2.5）。
     *
     * @param userId  用户 ID
     * @param orderNo 订单编号
     */
    void confirmEnd(Long userId, String orderNo);

    /**
     * C 端履约轨迹聚合查询（08 §2.7 `GET /api/v1/user/order/{orderNo}/track`）。
     *
     * <p>用户归属校验 + 组装订单状态/技师摘要/轨迹点/当前位置。
     *
     * @param userId  当前用户 ID
     * @param orderNo 订单编号
     * @return 轨迹聚合视图
     */
    OrderTrackResp trackForUser(Long userId, String orderNo);

    /**
     * 商户端履约轨迹查询（08 §4.5 `GET /api/v1/merchant/order/{orderNo}/track`）。
     *
     * <p>商户归属校验（越权防护：仅本商户订单可查轨迹，含 GPS 坐标与拍照凭证）。
     *
     * @param merchantId 当前商户 ID（从 Session 获取）
     * @param orderNo    订单编号
     * @return 轨迹点列表（按时间升序）
     */
    List<TrackPointResp> trackForMerchant(Long merchantId, String orderNo);

    /**
     * 验收超时兜底（25 §2.1 CONFIRM_TIMEOUT：6→7 默认通过）。
     *
     * <p>巡检 status=6 且服务结束时间（fulfill_time）超过 24h 的订单，
     * 逐单 fire CONFIRM_TIMEOUT + confirm_status=3 + complete_time=now。
     * 单单失败不阻断批量（CAS 冲突=用户已确认，属正常）。
     *
     * @return 本轮超时通过订单数
     */
    int autoConfirmTimeout();
}