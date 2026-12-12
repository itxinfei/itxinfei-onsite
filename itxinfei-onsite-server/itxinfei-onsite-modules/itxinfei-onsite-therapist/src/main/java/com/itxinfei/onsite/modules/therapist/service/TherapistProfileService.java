/**
 * 作者：心飞为你飞
 * 主页：https://gitee.com/itxinfei
 * 仓库：https://gitee.com/itxinfei/onsite
 * 描述：技师资料管理领域服务（08 §3.8）。
 */
package com.itxinfei.onsite.modules.therapist.service;

import com.itxinfei.onsite.modules.therapist.dto.TherapistProfileResp;
import com.itxinfei.onsite.modules.therapist.dto.TherapistProfileUpdateReq;

/**
 * 技师资料管理领域服务（08 §3.8）。
 *
 * <p>仅开放可自维护字段（服务半径、简介、专长标签）；
 * 姓名/身份证/认证状态等敏感字段走入驻审核流程（TherapistOnboardingService）。
 *
 * @author itxinfei-onsite
 * @since 1.0.0
 */
public interface TherapistProfileService {

    /**
     * 我的资料（08 §3.8 GET /api/v1/therapist/profile）。
     *
     * @param therapistId 技师 ID
     * @return 资料出参（PIPL 最小化，不含身份证号）
     */
    TherapistProfileResp getProfile(Long therapistId);

    /**
     * 修改资料（08 §3.8 PUT /api/v1/therapist/profile）。
     *
     * @param therapistId 技师 ID
     * @param req         可自维护字段（服务半径/简介/专长标签）
     */
    void updateProfile(Long therapistId, TherapistProfileUpdateReq req);
}