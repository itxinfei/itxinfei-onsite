/**
 * 作者：心飞为你飞
 * 主页：https://gitee.com/itxinfei
 * 仓库：https://gitee.com/itxinfei/onsite
 * 描述：商户端服务项目管理接口（08 §4.3）。
 */
package com.itxinfei.onsite.modules.catalog.controller;

import java.util.List;

import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.itxinfei.onsite.common.web.R;
import com.itxinfei.onsite.modules.catalog.dto.MerchantServiceCreateReq;
import com.itxinfei.onsite.modules.catalog.dto.MerchantServiceResp;
import com.itxinfei.onsite.modules.catalog.dto.MerchantServiceUpdateReq;
import com.itxinfei.onsite.modules.catalog.service.ServiceItemService;
import com.itxinfei.onsite.starter.satoken.StpMerchantUtil;

import cn.dev33.satoken.annotation.SaCheckLogin;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;

/**
 * 商户端服务项目管理接口（08 §4.3）。
 *
 * <p>商户端鉴权：{@code @SaCheckLogin(type = "merchant")}，
 * merchantId 从会话取，Service 层按归属隔离（跨商户抛 ParamException）。
 * 变更全程落 service_change_log（07 §2.4，保留 180 天）。
 *
 * @author itxinfei-onsite
 * @since 1.0.0
 */
@Tag(name = "商户端项目管理")
@RestController
@RequestMapping("/api/v1/merchant/service")
@SaCheckLogin(type = "merchant")
public class MerchantServiceController {

    private final ServiceItemService serviceItemService;

    public MerchantServiceController(ServiceItemService serviceItemService) {
        this.serviceItemService = serviceItemService;
    }

    /** 我的服务项目列表（含上架/下架）。 */
    @GetMapping("/list")
    public R<List<MerchantServiceResp>> list() {
        return R.ok(serviceItemService.listByMerchant(StpMerchantUtil.getMerchantId()));
    }

    /** 发布新服务。 */
    @PostMapping("/create")
    public R<String> create(@Valid @RequestBody MerchantServiceCreateReq req) {
        Long id = serviceItemService.create(
                StpMerchantUtil.getMerchantId(), StpMerchantUtil.getLoginIdAsLong(), req);
        return R.ok(String.valueOf(id));
    }

    /** 修改服务/上下架。 */
    @PutMapping("/{id}")
    public R<Void> update(@PathVariable Long id, @Valid @RequestBody MerchantServiceUpdateReq req) {
        serviceItemService.update(
                StpMerchantUtil.getMerchantId(), StpMerchantUtil.getLoginIdAsLong(), id, req);
        return R.ok();
    }

    /** 删除服务（软删，进行中订单原价保护）。 */
    @DeleteMapping("/{id}")
    public R<Void> delete(@PathVariable Long id) {
        serviceItemService.delete(
                StpMerchantUtil.getMerchantId(), StpMerchantUtil.getLoginIdAsLong(), id);
        return R.ok();
    }
}