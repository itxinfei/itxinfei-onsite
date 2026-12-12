/**
 * 作者：心飞为你飞
 * 主页：https://gitee.com/itxinfei
 * 仓库：https://gitee.com/itxinfei/onsite
 * 描述：商户端技师管理领域服务（08 §4.2）。
 */
package com.itxinfei.onsite.modules.therapist.service;

import java.util.List;

import com.itxinfei.onsite.modules.therapist.dto.MerchantTherapistResp;
import com.itxinfei.onsite.modules.therapist.dto.TherapistAuditReq;
import com.itxinfei.onsite.modules.therapist.dto.TherapistHireReq;

/**
 * 商户端技师管理领域服务（08 §4.2）。
 *
 * <p>所有操作以 merchantId 隔离，跨商户操作抛 30006。
 * 审核状态机：待审核(0) → 通过=上岗(1) / 驳回=下线(3)。
 *
 * @author itxinfei-onsite
 * @since 1.0.0
 */
public interface MerchantTherapistService {

    /**
     * 商户名下技师列表（08 §4.2 GET /merchant/therapist/list）。
     *
     * @param merchantId 当前商户 ID
     * @return 技师列表（按创建时间倒序）
     */
    List<MerchantTherapistResp> listByMerchant(Long merchantId);

    /**
     * 审核技师（08 §4.2 POST /merchant/therapist/{id}/audit）。
     *
     * @param merchantId  当前商户 ID（归属校验）
     * @param therapistId 被审核技师 ID
     * @param req         审核结论 + 备注
     */
    void audit(Long merchantId, Long therapistId, TherapistAuditReq req);

    /**
     * 招募/绑定技师（08 §4.2 POST /merchant/therapist/hire）。
     *
     * <p>按手机号查找技师：已绑定其他商户抛 30004；个体/未绑定则绑定本商户并置待审核(0)；
     * 不存在则新建技师记录（mobile + name + merchantId + status=0）。
     *
     * @param merchantId 当前商户 ID
     * @param req        手机号 + 姓名
     */
    void hire(Long merchantId, TherapistHireReq req);

    /**
     * 解绑技师（08 §4.2 POST /merchant/therapist/{id}/fire）。
     *
     * <p>归属校验后置空 merchantId 并置下线(3)。
     *
     * @param merchantId  当前商户 ID（归属校验）
     * @param therapistId 被解绑技师 ID
     */
    void fire(Long merchantId, Long therapistId);

    /**
     * 技师详情（08 §4.2 GET /merchant/therapist/{id}/detail）。
     *
     * @param merchantId  当前商户 ID（归属校验）
     * @param therapistId 技师 ID
     * @return 详情视图（与列表项结构一致）
     */
    MerchantTherapistResp detail(Long merchantId, Long therapistId);
}