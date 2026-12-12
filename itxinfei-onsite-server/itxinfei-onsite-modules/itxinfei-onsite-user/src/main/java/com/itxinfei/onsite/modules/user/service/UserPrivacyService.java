/**
 * 作者：心飞为你飞
 * 主页：https://gitee.com/itxinfei
 * 仓库：https://gitee.com/itxinfei/onsite
 * 描述：PIPL 隐私权利服务（08 §2.9 privacy · 19 §7 六权利，O-65 M1 全六接口）。
 */
package com.itxinfei.onsite.modules.user.service;

import java.util.List;

import com.itxinfei.onsite.modules.user.dto.AccountDeactivateResp;
import com.itxinfei.onsite.modules.user.dto.ConsentRevokeReq;
import com.itxinfei.onsite.modules.user.dto.ConsentStatusResp;
import com.itxinfei.onsite.modules.user.dto.DataExportResp;
import com.itxinfei.onsite.modules.user.dto.DataSummaryResp;
import com.itxinfei.onsite.modules.user.dto.DeleteDataResp;
import com.itxinfei.onsite.modules.user.dto.ProfileEditReq;
import com.itxinfei.onsite.modules.user.dto.ProfileEditResp;

/**
 * PIPL 隐私权利服务（08 §2.9 privacy · 19 §7 六权利，O-65 M1 全六接口）。
 *
 * <p>M1 先行（仅依赖 user 域）：consent-revoke / profile-edit-request / delete-data；
 * M1 后行（O-65 裁决，OrderStatsPort 端口反转就绪）：data-summary / data-export / account-deactivate。
 *
 * @author itxinfei-onsite
 * @since 1.0.0
 */
public interface UserPrivacyService {

    /**
     * 撤回同意（08 §2.9 consent-revoke · 19 §7 撤回同意权）。
     *
     * <p>即时生效：标记 {@code user.consent_status} 对应项为 0 + 写 {@code consent_log} 审计；
     * 不影响基础服务，已发生处理不溯及既往。
     *
     * @param userId 用户 ID
     * @param req    撤回请求（consentTypes：1 营销/2 画像/3 位置）
     * @param ip     操作 IP
     * @return 更新后的授权状态
     */
    ConsentStatusResp consentRevoke(Long userId, ConsentRevokeReq req, String ip);

    /**
     * 删除权（08 §2.9 delete-data · 19 §7 删除权）。
     *
     * <p>按范围删除个人数据（1 浏览/2 地址/3 IM），写 {@code deletion_log} 审计；
     * 不影响已进行订单的法律保留。M1：浏览/地址即时物理删（表无 deleted 列），
     * IM 记录 M2 接入后补（M1 跳过不报错）。
     *
     * @param userId 用户 ID
     * @param scopes 删除范围列表：1=浏览记录 / 2=地址 / 3=IM记录
     * @return 删除结果（requestId + 已删除范围）
     */
    DeleteDataResp deleteData(Long userId, List<Integer> scopes);

    /**
     * 更正权（08 §2.9 profile-edit-request · 19 §7 更正权）。
     *
     * <p>写 {@code audit_queue} 人工审核，3 工作日处置；
     * 手机号/姓名变更需重新人脸核（M1 Mock 通道，token 非空即放行）。
     *
     * @param userId 用户 ID
     * @param req    更正请求
     * @return 审核请求 ID + SLA 截止时间
     */
    ProfileEditResp profileEditRequest(Long userId, ProfileEditReq req);

    /**
     * 个人信息查阅权（08 §2.9 data-summary · 19 §7 查阅权）。
     *
     * <p>返回用户持有的全部个人信息摘要（实名+手机+地址数+订单数+浏览记录数+IM 会话数），
     * 可查阅副本、非批量导出（19 §7 L292）；实名/手机按 C 端脱敏惯例返回（30 §9.7）。
     *
     * @param userId 用户 ID
     * @return 个人信息摘要（脱敏实名/手机 + 各类数据计数）
     */
    DataSummaryResp dataSummary(Long userId);

    /**
     * 数据可携权（08 §2.9 data-export · 19 §7 数据可携权）。
     *
     * <p>异步导出全量数据包（订单+地址+浏览+IM 快照）→ ZIP 加密链接推送至用户消息中心，
     * 24h 内有效、限 7 天/次（19 §7 L293）；写 {@code audit_queue}（request_type=4 数据导出，
     * 08 v1.20 · 07 v1.24）。M1 Mock 通道：受理即生成 Mock 链接推送通知、状态置 1 可下载。
     *
     * @param userId 用户 ID
     * @return 导出请求 ID + 状态（0 处理中 / 1 可下载 / 2 过期）
     */
    DataExportResp dataExport(Long userId);

    /**
     * 账户注销权（08 §2.9 account-deactivate · 19 §7 注销权）。
     *
     * <p>校验无进行中订单/无售后/无余额 → 进入 14 天冷静期（期内登录即恢复），
     * 期满后 30 天内完成全量物理删除或匿名化（个保法 §47）；写 {@code user.deactivate_at}/
     * {@code cancel_status}（19 §7 L297 · 07 v1.24）。已在冷静期则幂等返回当前冷静期信息。
     *
     * @param userId 用户 ID
     * @return 注销状态 + 冷静期起点 + 截止时间
     */
    AccountDeactivateResp accountDeactivate(Long userId);
}