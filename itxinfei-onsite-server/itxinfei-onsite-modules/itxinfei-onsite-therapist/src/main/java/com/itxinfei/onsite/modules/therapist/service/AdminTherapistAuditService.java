/**
 * 作者：心飞为你飞
 * 主页：https://gitee.com/itxinfei
 * 仓库：https://gitee.com/itxinfei/onsite
 * 描述：运营端技师入驻审核服务（08 §5.2）。
 */
package com.itxinfei.onsite.modules.therapist.service;

import com.itxinfei.onsite.common.web.PageResult;
import com.itxinfei.onsite.modules.therapist.dto.AdminAuditReq;
import com.itxinfei.onsite.modules.therapist.dto.AdminTherapistAuditResp;

/**
 * 运营端技师入驻审核服务（08 §5.2）。
 *
 * @author itxinfei-onsite
 * @since 1.0.0
 */
public interface AdminTherapistAuditService {

    /** 技师审核队列（status=0 待审核，分页）。 */
    PageResult<AdminTherapistAuditResp> pendingList(int page, int pageSize);

    /** 审核技师资质（通过 status 0→1 上岗；驳回维持 0）。 */
    void audit(Long therapistId, AdminAuditReq req);
}
