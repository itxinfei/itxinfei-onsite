/**
 * 作者：心飞为你飞
 * 主页：https://gitee.com/itxinfei
 * 仓库：https://gitee.com/itxinfei/onsite
 * 描述：运营端商户入驻审核接口（08 §5.2，2 端点）。
 */
package com.itxinfei.onsite.modules.merchant.controller;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.itxinfei.onsite.common.web.PageResult;
import com.itxinfei.onsite.common.web.R;
import com.itxinfei.onsite.modules.merchant.dto.AdminAuditReq;
import com.itxinfei.onsite.modules.merchant.dto.AdminMerchantAuditResp;
import com.itxinfei.onsite.modules.merchant.service.AdminMerchantAuditService;

import cn.dev33.satoken.annotation.SaCheckLogin;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

/**
 * 运营端商户入驻审核接口（08 §5.2，2 端点）。
 *
 * <p>就近放 itxinfei-onsite-merchant 模块，鉴权 {@code @SaCheckLogin(type="admin")}。
 *
 * @author itxinfei-onsite
 * @since 1.0.0
 */
@Tag(name = "运营端-商户入驻审核")
@RestController
@RequestMapping("/api/v1/admin")
@RequiredArgsConstructor
public class AdminMerchantAuditController {

    private final AdminMerchantAuditService adminMerchantAuditService;

    /** 商户审核队列（status=0 待审核，分页）。 */
    @GetMapping("/audit/merchants")
    @SaCheckLogin(type = "admin")
    @Operation(summary = "商户审核队列（08 §5.2）")
    public R<PageResult<AdminMerchantAuditResp>> pendingList(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "20") int pageSize) {
        return R.ok(adminMerchantAuditService.pendingList(page, pageSize));
    }

    /** 商户审核通过/驳回。 */
    @PostMapping("/merchant/{id}/audit")
    @SaCheckLogin(type = "admin")
    @Operation(summary = "商户审核通过/驳回（08 §5.2）")
    public R<Void> audit(@PathVariable Long id, @Valid @RequestBody AdminAuditReq req) {
        adminMerchantAuditService.audit(id, req);
        return R.ok();
    }
}
