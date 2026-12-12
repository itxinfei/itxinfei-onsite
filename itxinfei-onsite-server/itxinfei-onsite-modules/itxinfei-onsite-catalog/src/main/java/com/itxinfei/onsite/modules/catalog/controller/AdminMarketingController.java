/**
 * 作者：心飞为你飞
 * 主页：https://gitee.com/itxinfei
 * 仓库：https://gitee.com/itxinfei/onsite
 * 描述：运营端营销管理接口（08 §5.8，8 端点；A7 追踪矩阵行）。
 */
package com.itxinfei.onsite.modules.catalog.controller;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.itxinfei.onsite.common.web.PageResult;
import com.itxinfei.onsite.common.web.R;
import com.itxinfei.onsite.modules.catalog.dto.ActivityOnlineReq;
import com.itxinfei.onsite.modules.catalog.dto.ActivityReq;
import com.itxinfei.onsite.modules.catalog.dto.ActivityResp;
import com.itxinfei.onsite.modules.catalog.dto.CouponTemplateReq;
import com.itxinfei.onsite.modules.catalog.dto.CouponTemplateResp;
import com.itxinfei.onsite.modules.catalog.service.AdminMarketingService;

import cn.dev33.satoken.annotation.SaCheckLogin;
import cn.dev33.satoken.annotation.SaCheckPermission;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

/**
 * 运营端营销管理接口（08 §5.8，8 端点；A7 追踪矩阵行）。
 *
 * <p>GET /activity/{id}/roi 暂不施工：40 §792 要求的曝光/点击/下单/成本漏斗
 * 在 07 全库无承载表（AGENTS §3.1 缺口 → 停手登记，不得发明表与字段），
 * 待 45 §8 登记裁决后补齐。
 *
 * @author itxinfei-onsite
 * @since 1.0.0
 */
@Tag(name = "运营端-营销管理")
@RestController
@RequestMapping("/api/v1/admin")
@RequiredArgsConstructor
public class AdminMarketingController {

    private final AdminMarketingService adminMarketingService;

    /** 创建优惠券模板（08 §5.8；资金工具，需 marketing:coupon 权限）。 */
    @PostMapping("/coupon/template/create")
    @SaCheckLogin(type = "admin")
    @SaCheckPermission("marketing:coupon")
    public R<String> createCouponTemplate(@Valid @RequestBody CouponTemplateReq req) {
        return R.ok(adminMarketingService.createCouponTemplate(req));
    }

    /** 修改/上下架优惠券模板（08 §5.8；资金工具，需 marketing:coupon 权限）。 */
    @PutMapping("/coupon/template/{id}")
    @SaCheckLogin(type = "admin")
    @SaCheckPermission("marketing:coupon")
    public R<Void> updateCouponTemplate(@PathVariable Long id, @Valid @RequestBody CouponTemplateReq req) {
        adminMarketingService.updateCouponTemplate(id, req);
        return R.ok();
    }

    /** 优惠券模板列表（08 §5.8）。 */
    @GetMapping("/coupon/templates")
    @SaCheckLogin(type = "admin")
    public R<PageResult<CouponTemplateResp>> couponTemplates(@RequestParam(required = false) Integer status,
                                                            @RequestParam(defaultValue = "1") int page,
                                                            @RequestParam(defaultValue = "20") int pageSize) {
        return R.ok(adminMarketingService.couponTemplates(status, page, pageSize));
    }

    /** 创建营销活动（08 §5.8；M1 借用 marketing:coupon，M2 拆独立活动权限码）。 */
    @PostMapping("/activity/create")
    @SaCheckLogin(type = "admin")
    @SaCheckPermission("marketing:coupon")
    public R<String> createActivity(@Valid @RequestBody ActivityReq req) {
        return R.ok(adminMarketingService.createActivity(req));
    }

    /** 修改/启停营销活动（08 §5.8）。 */
    @PutMapping("/activity/{id}")
    @SaCheckLogin(type = "admin")
    public R<Void> updateActivity(@PathVariable Long id, @Valid @RequestBody ActivityReq req) {
        adminMarketingService.updateActivity(id, req);
        return R.ok();
    }

    /** 营销活动列表（08 §5.8）。 */
    @GetMapping("/activity/list")
    @SaCheckLogin(type = "admin")
    public R<PageResult<ActivityResp>> activityList(@RequestParam(required = false) Integer status,
                                                   @RequestParam(defaultValue = "1") int page,
                                                   @RequestParam(defaultValue = "20") int pageSize) {
        return R.ok(adminMarketingService.activityList(status, page, pageSize));
    }

    /** 上线活动（含定时开始，08 §5.8；M1 借用 marketing:coupon，M2 拆独立活动权限码）。 */
    @PutMapping("/activity/{id}/online")
    @SaCheckLogin(type = "admin")
    @SaCheckPermission("marketing:coupon")
    public R<Void> onlineActivity(@PathVariable Long id, @RequestBody(required = false) ActivityOnlineReq req) {
        adminMarketingService.onlineActivity(id, req);
        return R.ok();
    }

    /** 手动下线活动（08 §5.8；M1 借用 marketing:coupon，M2 拆独立活动权限码）。 */
    @PutMapping("/activity/{id}/offline")
    @SaCheckLogin(type = "admin")
    @SaCheckPermission("marketing:coupon")
    public R<Void> offlineActivity(@PathVariable Long id) {
        adminMarketingService.offlineActivity(id);
        return R.ok();
    }
}
