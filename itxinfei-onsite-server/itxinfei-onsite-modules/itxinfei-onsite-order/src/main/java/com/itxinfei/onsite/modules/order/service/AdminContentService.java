/**
 * 作者：心飞为你飞
 * 主页：https://gitee.com/itxinfei
 * 仓库：https://gitee.com/itxinfei/onsite
 * 描述：运营端内容审核服务（08 §5.9：评价列表/审核 + 投诉列表/处理）。
 */
package com.itxinfei.onsite.modules.order.service;

import com.itxinfei.onsite.common.web.PageResult;
import com.itxinfei.onsite.modules.order.dto.AdminComplaintResp;
import com.itxinfei.onsite.modules.order.dto.AdminReviewResp;
import com.itxinfei.onsite.modules.order.dto.ComplaintHandleReq;
import com.itxinfei.onsite.modules.order.dto.ReviewAuditReq;

/**
 * 运营端内容审核服务（08 §5.9：评价列表/审核 + 投诉列表/处理）。
 *
 * <p>仅操作 itxinfei-onsite-order 本域表 review / review_complaint（AGENTS §6.1）；
 * 25 §8 六态工单流转属 itxinfei-onsite-ticket 域，本服务不跨域写入。
 *
 * @author itxinfei-onsite
 * @since 1.0.0
 */
public interface AdminContentService {

    /**
     * 评价分页列表。
     *
     * @param isVisible   是否可见（可空=全部，07 §2.7 review.is_visible）
     * @param therapistId 被评技师 ID（可空）
     * @param page        页码（从 1 开始）
     * @param pageSize    每页条数
     * @return 分页结果
     */
    PageResult<AdminReviewResp> reviewList(Integer isVisible, Long therapistId, int page, int pageSize);

    /**
     * 审核评价（隐藏/显示，08 §5.9；不物理删除）。
     *
     * @param id  评价 ID
     * @param req 审核结论
     */
    void auditReview(Long id, ReviewAuditReq req);

    /**
     * 投诉工单分页列表。
     *
     * @param status   状态（可空=全部，07 §2.7 review_complaint.status）
     * @param page     页码（从 1 开始）
     * @param pageSize 每页条数
     * @return 分页结果
     */
    PageResult<AdminComplaintResp> complaintList(Integer status, int page, int pageSize);

    /**
     * 处理投诉（更新 status / handler_id / handle_result / handled_at）。
     *
     * @param id      投诉单 ID
     * @param req     处理结果
     * @param adminId 当前运营账号 ID
     */
    void handleComplaint(Long id, ComplaintHandleReq req, long adminId);
}
