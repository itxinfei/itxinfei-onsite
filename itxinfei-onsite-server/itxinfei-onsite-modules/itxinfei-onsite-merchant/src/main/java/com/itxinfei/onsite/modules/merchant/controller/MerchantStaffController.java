/**
 * 作者：心飞为你飞
 * 主页：https://gitee.com/itxinfei
 * 仓库：https://gitee.com/itxinfei/onsite
 * 描述：商户子账号管理接口（08 §4.7）。
 */
package com.itxinfei.onsite.modules.merchant.controller;

import java.util.List;

import cn.dev33.satoken.annotation.SaCheckLogin;
import com.itxinfei.onsite.common.web.R;
import com.itxinfei.onsite.modules.merchant.dto.StaffResp;
import com.itxinfei.onsite.modules.merchant.dto.StaffSaveReq;
import com.itxinfei.onsite.starter.satoken.StpMerchantUtil;
import com.itxinfei.onsite.modules.merchant.service.MerchantStaffService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 商户子账号管理接口（08 §4.7）。
 *
 * <p>商户端多账号体系鉴权：{@code @SaCheckLogin(type = "merchant")}。
 * merchantId 从会话 Session 取（登录时写入），不信任前端传参。
 *
 * @author itxinfei-onsite
 * @since 1.0.0
 */
@RestController
@RequestMapping("/api/v1/merchant/staff")
@RequiredArgsConstructor
@SaCheckLogin(type = "merchant")
public class MerchantStaffController {

    private final MerchantStaffService staffService;

    /** 子账号列表（08 §4.7：/staff/list，O-79 类路径对齐）。 */
    @GetMapping("/list")
    public R<List<StaffResp>> list() {
        return R.ok(staffService.list(StpMerchantUtil.getMerchantId()));
    }

    /** 新增子账号（08 §4.7：/staff/create，O-79 类路径对齐）。 */
    @PostMapping("/create")
    public R<StaffResp> create(@Valid @RequestBody StaffSaveReq req) {
        return R.ok(staffService.create(StpMerchantUtil.getMerchantId(), req));
    }

    /** 编辑子账号。 */
    @PutMapping("/{staffId}")
    public R<Void> update(@PathVariable String staffId, @Valid @RequestBody StaffSaveReq req) {
        staffService.update(StpMerchantUtil.getMerchantId(), Long.valueOf(staffId), req);
        return R.ok();
    }

    /** 删除子账号。 */
    @DeleteMapping("/{staffId}")
    public R<Void> delete(@PathVariable String staffId) {
        staffService.delete(StpMerchantUtil.getMerchantId(), Long.valueOf(staffId));
        return R.ok();
    }
}