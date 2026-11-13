package com.xinfei.xfdj.modules.user.service;

import java.util.List;

import com.xinfei.xfdj.modules.user.dto.ConsentRevokeReq;
import com.xinfei.xfdj.modules.user.dto.ConsentStatusResp;
import com.xinfei.xfdj.modules.user.dto.DeleteDataResp;
import com.xinfei.xfdj.modules.user.dto.ProfileEditReq;
import com.xinfei.xfdj.modules.user.dto.ProfileEditResp;

/**
 * PIPL 隐私权利服务（08 §2.9 privacy · 19 §7 六权利，O-65 M1 先行三接口）。
 *
 * <p>M1 先行（仅依赖 user 域）：consent-revoke / profile-edit-request / delete-data；
 * 后行（依赖 OrderApi/IM api，O-65 裁决）：data-summary / data-export / account-deactivate。
 *
 * @author xfdj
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
}