/**
 * 作者：心飞为你飞
 * 主页：https://gitee.com/itxinfei
 * 仓库：https://gitee.com/itxinfei/onsite
 * 描述：技师入驻领域服务（08 §3.2）。
 */
package com.itxinfei.onsite.modules.therapist.service;

import com.itxinfei.onsite.modules.therapist.dto.OnboardingStatusResp;
import com.itxinfei.onsite.modules.therapist.dto.OnboardingSubmitReq;
import com.itxinfei.onsite.modules.therapist.dto.OnboardingSubmitResp;
import com.itxinfei.onsite.modules.therapist.dto.QualificationUploadReq;
import com.itxinfei.onsite.modules.therapist.dto.QualificationUploadResp;

/**
 * 技师入驻领域服务（08 §3.2）。
 *
 * <p>流程：上传资质（可多次）→ 提交入驻（补全信息+绑定资质）→ 查询进度。
 * 首次上传资质时自动创建 status=0 的草稿技师记录，submit 时补全。
 *
 * @author itxinfei-onsite
 * @since 1.0.0
 */
public interface TherapistOnboardingService {

    /**
     * 上传资质证件（08 §3.2 POST /onboarding/qualification/{qualType}）。
     *
     * @param therapistId 当前技师 ID；null=首次上传，自动创建草稿记录
     * @param qualType    资质类型：1 健康证 / 2 技能证 / 3 身份证 / 4 培训合格
     * @param req         证件信息
     * @return 资质记录 ID + 审核状态（含 therapistId 供前端保存）
     */
    QualificationUploadResp uploadQualification(Long therapistId, Integer qualType, QualificationUploadReq req);

    /**
     * 提交入驻申请（08 §3.2 POST /onboarding/submit）。
     *
     * @param therapistId 当前技师 ID；null=直接提交（新建记录），非空=补全草稿
     * @param req         入驻信息
     * @return 技师 ID + 状态（0 待审核）
     */
    OnboardingSubmitResp submit(Long therapistId, OnboardingSubmitReq req);

    /**
     * 查询入驻进度（08 §3.2 GET /onboarding/status）。
     *
     * @param therapistId 当前技师 ID
     * @return 技师信息 + 资质审核明细
     */
    OnboardingStatusResp getStatus(Long therapistId);
}