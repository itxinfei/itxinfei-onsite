/**
 * 作者：心飞为你飞
 * 主页：https://gitee.com/itxinfei
 * 仓库：https://gitee.com/itxinfei/onsite
 * 描述：订单域对外 API（Spring Modulith 跨模块契约，13 §16.1：api = 接口 + DTO）。
 */
package com.itxinfei.onsite.modules.order.api;

import java.math.BigDecimal;
import java.util.List;

import com.itxinfei.onsite.modules.order.api.dto.ActiveOrderDTO;
import com.itxinfei.onsite.modules.order.api.dto.TrackPointDTO;

/**
 * 订单域对外 API（Spring Modulith 跨模块契约，13 §16.1：api = 接口 + DTO）。
 *
 * <p>归 itxinfei-onsite-order 模块暴露；itxinfei-onsite-safety 等其他模块须经本接口访问订单，
 * 不得直接注入 {@code OrderMapper}（AGENTS.md §6.1 模块所有权），
 * 亦不得依赖 {@code order.entity.*} 实体（O-77：契约仅暴露 DTO）。
 *
 * <p>O-64 第 68 批裁决：C 端 sos-alert 族 3 接口（08 §5.28）归 itxinfei-onsite-safety 模块，
 * 跨模块取单/写报警轨迹/取轨迹快照一律经本接口。
 *
 * @author itxinfei-onsite
 * @since 1.0.0
 */
public interface OrderApi {

    /**
     * 查询用户当前进行中订单（sos-alert 族前置校验，08 §5.28 报警状态域 status∈[2,5]）。
     *
     * <p>状态域：2 已派单 / 3 技师出发 / 4 已到达 / 5 服务中（05 ⑰ 唯一口径，不扩 6+）。
     *
     * @param userId 用户 ID
     * @return 进行中订单 DTO（含服务项/技师名称富化）；无进行中订单返回 null
     */
    ActiveOrderDTO getActiveOrderByUser(Long userId);

    /**
     * 查询技师当前进行中订单（技师端 sos-alert/share-trip 前置校验，08 §5.28 · O-115 第 210 批新增）。
     *
     * <p>状态域与 {@link #getActiveOrderByUser} 一致（status∈[2,5]），
     * 仅归属维度由 user_id 改为 therapist_id（订单已指派该技师）。
     *
     * @param therapistId 技师 ID
     * @return 进行中订单 DTO（含服务项/技师名称富化）；无进行中订单返回 null
     */
    ActiveOrderDTO getActiveOrderByTherapist(Long therapistId);

    /**
     * 写报警轨迹（sos-alert 流程②，08 §5.28：写 {@code order_track} eventType=9 报警态）。
     *
     * @param orderId   订单 ID
     * @param longitude 经度（可空）
     * @param latitude  纬度（可空）
     */
    void writeAlertTrack(Long orderId, BigDecimal longitude, BigDecimal latitude);

    /**
     * 查询订单最近 N 分钟轨迹点（sos-alert 证据包 track_snapshot，44 §8.3 最近 5min 轨迹）。
     *
     * @param orderId 订单 ID
     * @param minutes 时间窗口（分钟）
     * @return 轨迹点列表（时间升序），空返回空列表
     */
    List<TrackPointDTO> listRecentTracks(Long orderId, int minutes);

    /**
     * 服务期订单列表（G21 偏离巡检用，08 §5.29：status 4 已到达 / 5 服务中，已指派技师）。
     *
     * <p>巡检契约不富化名称（serviceName/therapistName 为 null），上限 500 单。
     *
     * @return 服务期订单列表
     */
    List<ActiveOrderDTO> listInServiceOrders();
}
