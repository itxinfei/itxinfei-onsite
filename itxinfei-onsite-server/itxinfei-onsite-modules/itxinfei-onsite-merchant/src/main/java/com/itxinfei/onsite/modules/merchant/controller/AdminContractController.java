/**
 * 作者：心飞为你飞
 * 主页：https://gitee.com/itxinfei
 * 仓库：https://gitee.com/itxinfei/onsite
 * 描述：运营端商户合同接口（08 §5.30 B11 五接口）。
 */
package com.itxinfei.onsite.modules.merchant.controller;

import java.util.List;

import com.itxinfei.onsite.common.web.R;
import com.itxinfei.onsite.modules.merchant.dto.ContractDetailResp;
import com.itxinfei.onsite.modules.merchant.dto.ContractDraftReq;
import com.itxinfei.onsite.modules.merchant.dto.ContractPdfResp;
import com.itxinfei.onsite.modules.merchant.dto.ContractVersionItem;
import com.itxinfei.onsite.modules.merchant.service.AdminContractService;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import cn.dev33.satoken.annotation.SaCheckLogin;
import lombok.RequiredArgsConstructor;

/**
 * 运营端商户合同接口（08 §5.30 B11：详情/草稿/电子签/PDF/版本历史）。
 *
 * <p>快照不可变原则（08 §5.30）：status=1 生效后修改走续签（新合同号 + version+1）；
 * M1 Mock 电子签/MSS 通道（15 §8），draft/sign 均 audit_log 留痕。
 * admin 登录态由 /api/v1/admin 前缀拦截器 + 注解双保险。
 *
 * @author itxinfei-onsite
 * @since 1.0.0
 */
@Tag(name = "运营端-商户合同")
@RestController
@RequestMapping("/api/v1/admin/merchant")
@RequiredArgsConstructor
public class AdminContractController {

    private final AdminContractService adminContractService;

    /** 商户合同详情（B11：最新版本快照，PII 不出参）。 */
    @GetMapping("/{merchantId}/contract")
    @SaCheckLogin(type = "admin")
    public R<ContractDetailResp> contract(@PathVariable String merchantId) {
        return R.ok(adminContractService.detail(Long.valueOf(merchantId)));
    }

    /** 生成签约草稿（B11：XF-CT-YYYYMMDD-NNN + PII 加密 + audit_log + status=0；已有草稿幂等）。 */
    @PostMapping("/{merchantId}/contract/draft")
    @SaCheckLogin(type = "admin")
    public R<ContractDetailResp> draft(@PathVariable String merchantId,
                                       @RequestBody(required = false) ContractDraftReq req) {
        return R.ok(adminContractService.draft(Long.valueOf(merchantId), req));
    }

    /** 发起电子签署（B11：M1 Mock 通道 status=1 + mock 签章 URL + audit_log；真实电子签 = M2）。 */
    @PostMapping("/{merchantId}/contract/sign")
    @SaCheckLogin(type = "admin")
    public R<ContractDetailResp> sign(@PathVariable String merchantId) {
        return R.ok(adminContractService.sign(Long.valueOf(merchantId)));
    }

    /** 合同 PDF 下载（B11：MSS CDN URL 30min 有效期；M1 返回 Mock URL）。 */
    @GetMapping("/{merchantId}/contract/pdf")
    @SaCheckLogin(type = "admin")
    public R<ContractPdfResp> pdf(@PathVariable String merchantId) {
        return R.ok(adminContractService.pdf(Long.valueOf(merchantId)));
    }

    /** 合同版本历史（B11：全量版本快照，版本号降序，每版本不可变）。 */
    @GetMapping("/{merchantId}/contract/versions")
    @SaCheckLogin(type = "admin")
    public R<List<ContractVersionItem>> versions(@PathVariable String merchantId) {
        return R.ok(adminContractService.versions(Long.valueOf(merchantId)));
    }
}
