package com.xinfei.xfdj.modules.order.controller;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.xinfei.xfdj.common.web.PageResult;
import com.xinfei.xfdj.common.web.R;
import com.xinfei.xfdj.modules.order.dto.AdminComplaintResp;
import com.xinfei.xfdj.modules.order.dto.AdminReviewResp;
import com.xinfei.xfdj.modules.order.dto.ComplaintHandleReq;
import com.xinfei.xfdj.modules.order.dto.ReviewAuditReq;
import com.xinfei.xfdj.modules.order.service.AdminContentService;

import cn.dev33.satoken.annotation.SaCheckLogin;
import cn.dev33.satoken.stp.StpUtil;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

/**
 * 运营端内容审核接口（08 §5.9，4 端点；A8 追踪矩阵行）。
 *
 * <p>登录态沿用既有运营侧范式 {@code @SaCheckLogin}（同 AdminDispatchController）。
 *
 * @author xfdj
 * @since 1.0.0
 */
@Tag(name = "运营端-内容审核")
@RestController
@RequestMapping("/api/v1/admin")
@RequiredArgsConstructor
public class AdminContentController {

    private final AdminContentService adminContentService;

    /** 评价列表（筛选 isVisible / therapistId，08 §5.9）。 */
    @GetMapping("/review/list")
    @SaCheckLogin
    public R<PageResult<AdminReviewResp>> reviewList(@RequestParam(required = false) Integer isVisible,
                                                    @RequestParam(required = false) Long therapistId,
                                                    @RequestParam(defaultValue = "1") int page,
                                                    @RequestParam(defaultValue = "20") int pageSize) {
        return R.ok(adminContentService.reviewList(isVisible, therapistId, page, pageSize));
    }

    /** 审核评价（隐藏/显示，不物理删除，08 §5.9）。 */
    @PostMapping("/review/{id}/audit")
    @SaCheckLogin
    public R<Void> auditReview(@PathVariable Long id, @Valid @RequestBody ReviewAuditReq req) {
        adminContentService.auditReview(id, req);
        return R.ok();
    }

    /** 投诉工单列表（08 §5.9）。 */
    @GetMapping("/complaint/list")
    @SaCheckLogin
    public R<PageResult<AdminComplaintResp>> complaintList(@RequestParam(required = false) Integer status,
                                                          @RequestParam(defaultValue = "1") int page,
                                                          @RequestParam(defaultValue = "20") int pageSize) {
        return R.ok(adminContentService.complaintList(status, page, pageSize));
    }

    /** 处理投诉（08 §5.9；六态工单流转归 xfdj-ticket 域，本接口只更新投诉单）。 */
    @PostMapping("/complaint/{id}/handle")
    @SaCheckLogin
    public R<Void> handleComplaint(@PathVariable Long id, @Valid @RequestBody ComplaintHandleReq req) {
        adminContentService.handleComplaint(id, req, StpUtil.getLoginIdAsLong());
        return R.ok();
    }
}
