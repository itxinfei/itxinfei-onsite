/**
 * 作者：心飞为你飞
 * 主页：https://gitee.com/itxinfei
 * 仓库：https://gitee.com/itxinfei/onsite
 * 描述：运营端商户入驻审核服务（08 §5.2）。
 */
package com.itxinfei.onsite.modules.merchant.service;

import com.itxinfei.onsite.common.web.PageResult;
import com.itxinfei.onsite.modules.merchant.dto.AdminAuditReq;
import com.itxinfei.onsite.modules.merchant.dto.AdminMerchantAuditResp;

/**
 * 运营端商户入驻审核服务（08 §5.2）。
 *
 * @author itxinfei-onsite
 * @since 1.0.0
 */
public interface AdminMerchantAuditService {

    /** 商户审核队列（status=0 待审核，分页）。 */
    PageResult<AdminMerchantAuditResp> pendingList(int page, int pageSize);

    /** 审核商户资质（通过 status 0→1；驳回维持 0 并写备注）。 */
    void audit(Long merchantId, AdminAuditReq req);
}
