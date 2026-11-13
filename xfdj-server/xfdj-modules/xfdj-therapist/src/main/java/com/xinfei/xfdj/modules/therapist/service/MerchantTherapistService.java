package com.xinfei.xfdj.modules.therapist.service;

import java.util.List;

import com.xinfei.xfdj.modules.therapist.dto.MerchantTherapistResp;
import com.xinfei.xfdj.modules.therapist.dto.TherapistAuditReq;

/**
 * 商户端技师管理领域服务（08 §4.2）。
 *
 * <p>所有操作以 merchantId 隔离，跨商户操作抛 30006。
 * 审核状态机：待审核(0) → 通过=上岗(1) / 驳回=下线(3)。
 *
 * @author xfdj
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
}