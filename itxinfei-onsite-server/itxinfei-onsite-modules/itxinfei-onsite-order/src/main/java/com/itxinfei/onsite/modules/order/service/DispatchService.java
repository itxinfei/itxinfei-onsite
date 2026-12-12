/**
 * 作者：心飞为你飞
 * 主页：https://gitee.com/itxinfei
 * 仓库：https://gitee.com/itxinfei/onsite
 * 描述：派单服务（08 §4.4 商户派单 / §3.4 技师接单 / §5.5 运营强制指派）。
 */
package com.itxinfei.onsite.modules.order.service;

import java.math.BigDecimal;
import java.util.List;

import com.itxinfei.onsite.common.web.PageResult;
import com.itxinfei.onsite.modules.order.dto.AssignReq;
import com.itxinfei.onsite.modules.order.dto.DispatchOrderResp;
import com.itxinfei.onsite.modules.order.dto.OrderDetailResp;
import com.itxinfei.onsite.modules.order.dto.RejectReq;
import com.itxinfei.onsite.modules.order.dto.UrgeResp;
import com.itxinfei.onsite.modules.therapist.api.NearbyTherapistDTO;

/**
 * 派单服务（08 §4.4 商户派单 / §3.4 技师接单 / §5.5 运营强制指派）。
 *
 * <p>状态机派单域事件（25 §2.1，转换边已在 OrderStateMachine 全量注册）：
 * ASSIGN(1→2) / GRAB(1→2) / FORCE_ASSIGN(1→2) / REASSIGN(1→1 回池 · 2→2 改派) /
 * MERCHANT_REJECT(1→12) / THERAPIST_REJECT(2→1) / THERAPIST_ACCEPT(2→2 自环) /
 * AUTO_CANCEL_TIMEOUT(1→12 超时兜底)。
 *
 * @author itxinfei-onsite
 * @since 1.0.0
 */
public interface DispatchService {

    // ==================== 商户端（08 §4.4）====================

    /**
     * 商户指派技师（1→2）。
     *
     * @param merchantId 商户 ID
     * @param orderNo    订单编号
     * @param req        指派入参
     */
    void assign(Long merchantId, String orderNo, AssignReq req);

    /**
     * 商户改派（2→2 新技师 / 1→1 回池自环）。
     *
     * @param merchantId 商户 ID
     * @param orderNo    订单编号
     * @param req        改派入参（新技师 ID）
     */
    void reassign(Long merchantId, String orderNo, AssignReq req);

    /**
     * 商户拒单（1→12，全款退）。
     *
     * @param merchantId 商户 ID
     * @param orderNo    订单编号
     * @param req        拒单原因
     */
    void rejectByMerchant(Long merchantId, String orderNo, RejectReq req);

    /**
     * 商户催技师（08 §4.4 `POST /api/v1/merchant/order/{orderNo}/urge`；零状态迁移）。
     *
     * <p>状态域：status ∈ [2 已派单, 3 技师出发]；频控 1 次/5min，
     * key 区分主体 {@code itxinfei-onsite:order:urge:m:{orderNo}}；通知对象=技师。
     *
     * @param merchantId 商户 ID
     * @param orderNo    订单编号
     * @return 累计催单次数 + 距下次可催秒数
     */
    UrgeResp urgeByMerchant(Long merchantId, String orderNo);

    // ==================== 技师端（08 §3.4）====================

    /**
     * 技师接单确认（2→2 自环，写日志留痕）。
     *
     * @param therapistId 技师 ID
     * @param orderNo     订单编号
     */
    void acceptByTherapist(Long therapistId, String orderNo);

    /**
     * 技师抢单（1→2，CAS 竞争，失败抛 30015）。
     *
     * @param therapistId 技师 ID
     * @param orderNo     订单编号
     */
    void grab(Long therapistId, String orderNo);

    /**
     * 技师拒单（2→1 回池）。
     *
     * @param therapistId 技师 ID
     * @param orderNo     订单编号
     * @param req         拒单原因
     */
    void rejectByTherapist(Long therapistId, String orderNo, RejectReq req);

    /**
     * 技师端指派给我的订单列表（status=2 且 therapist_id 匹配）。
     *
     * @param therapistId 技师 ID
     * @return 列表项
     */
    List<DispatchOrderResp> listDispatchedByTherapist(Long therapistId);

    /**
     * 抢单池（status=1 待接单的订单）。
     *
     * @return 列表项
     */
    List<DispatchOrderResp> listGrabPool();

    /**
     * 技师端我的订单列表（按状态筛选，分页；08 §3.4 {@code GET /order/list}）。
     *
     * <p>仅返回 {@code therapist_id} = 本技师的订单；status 为空 = 全部。
     * 订单中心「进行中 / 已完成 / 已取消」三个 Tab 复用本接口，
     * 分别传 3-6 / 7·8·13 / 9-12（25 §1.1 权威态名）。
     *
     * @param therapistId 技师 ID
     * @param status      状态值（可空=全部）
     * @param page        页码（从 1 开始）
     * @param pageSize    每页条数
     * @return 分页列表项
     */
    PageResult<DispatchOrderResp> listByTherapist(Long therapistId, Integer status, int page, int pageSize);

    /**
     * Redis GEO 召回附近技师（11 Week5 任务 3，派单辅助）。
     *
     * @param longitude 中心点经度
     * @param latitude  中心点纬度
     * @param radiusKm  搜索半径（km）
     * @return 按距离升序的附近技师
     */
    List<NearbyTherapistDTO> searchNearbyTherapists(BigDecimal longitude, BigDecimal latitude, double radiusKm);

    // ==================== 运营端（08 §5.5）====================

    /**
     * 运营强制指派（1→2，派单超时/纠纷场景）。
     *
     * @param adminId 运营 ID
     * @param orderNo 订单编号
     * @param req     指派入参
     */
    void forceAssign(Long adminId, String orderNo, AssignReq req);

    // ==================== 超时兜底（11 Week5 任务 2）====================

    /**
     * 派单超时自动取消（1→12，全款退 + ¥20 赠券）。
     *
     * <p>定时巡检：status=1 且 pay_time 超过 dispatch_timeout_minutes（35 #4，默认 10 min）。
     * M1 用 @Scheduled 替代 XXL-Job，M2 切换；赠券 M3 补（M1 仅写日志 + 退款单）。
     *
     * @return 本轮自动取消的订单数
     */
    int autoCancelTimeout();

    // ==================== 商户订单管理（08 §4.5）====================

    /**
     * 商户订单列表（按状态筛选）。
     *
     * @param merchantId 商户 ID
     * @param status     状态值（可空=全部）
     * @return 列表项
     */
    List<DispatchOrderResp> listByMerchant(Long merchantId, Integer status);

    /**
     * 商户订单详情（校验商户归属，越权防护）。
     *
     * @param merchantId 商户 ID
     * @param orderNo    订单编号
     * @return 详情视图
     */
    OrderDetailResp merchantDetail(Long merchantId, String orderNo);

    /**
     * 商户待接单池（status=1 待派单，创建时间倒序，08 §4.4）。
     *
     * @param merchantId 商户 ID
     * @return 待接单列表
     */
    List<DispatchOrderResp> listPendingByMerchant(Long merchantId);
}