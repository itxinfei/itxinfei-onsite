/**
 * 作者：心飞为你飞
 * 主页：https://gitee.com/itxinfei
 * 仓库：https://gitee.com/itxinfei/onsite
 * 描述：技师端安全中心服务（08 §5.28 sos-alert 族 3 接口 · O-115）。
 */
package com.itxinfei.onsite.modules.safety.service;

import com.itxinfei.onsite.modules.safety.dto.CurrentTripResp;
import com.itxinfei.onsite.modules.safety.dto.ShareTripReq;
import com.itxinfei.onsite.modules.safety.dto.ShareTripResp;
import com.itxinfei.onsite.modules.safety.dto.SosAlertReq;
import com.itxinfei.onsite.modules.safety.dto.SosAlertResp;

/**
 * 技师端安全中心服务（08 §5.28 sos-alert 族 3 接口，O-115 第 210 批关闭）。
 *
 * <p>与 C 端 {@link SafetyService} 同构，差异仅两处（08 v1.16 变更记录③：两端用途差异非冲突）：
 * <ul>
 *   <li>取单维度：{@code getActiveOrderByTherapist}（订单已指派该技师）；</li>
 *   <li>短信接收人：<b>默认联系人</b>（C 端为所有联系人）。</li>
 * </ul>
 *
 * <p>报警状态域 status∈[2,5] 唯一口径（05 ⑰，不扩 6+）；状态 6+ 走客服工单链路。
 *
 * @author itxinfei-onsite
 * @since 1.0.0
 */
public interface TherapistSafetyService {

    /**
     * 技师一键报警（08 §5.28 流程①-⑤：校验状态域 → 写 order_track eventType=9 → 建 P0 工单
     * → 短信通知默认联系人 → 安全事件落库；冷却 safety.sos_cooldown_seconds）。
     *
     * @param therapistId 当前技师 ID
     * @param req         报警入参（GPS 可空）
     * @return 报警结果（事件 ID + P0 工单号 + 提示文案）
     */
    SosAlertResp sosAlert(Long therapistId, SosAlertReq req);

    /**
     * 技师行程分享（当前订单轨迹推默认联系人：技师姓名+ETA+实时位置，
     * 间隔 safety.share_interval_seconds）。
     *
     * @param therapistId 当前技师 ID
     * @param req         分享入参（GPS 可空）
     * @return 分享结果
     */
    ShareTripResp shareTrip(Long therapistId, ShareTripReq req);

    /**
     * 获取技师当前进行中订单（行程分享面板用；无进行中订单返回 null，面板展示空态）。
     *
     * @param therapistId 当前技师 ID
     * @return 进行中订单视图；无则 null
     */
    CurrentTripResp currentTrip(Long therapistId);
}
