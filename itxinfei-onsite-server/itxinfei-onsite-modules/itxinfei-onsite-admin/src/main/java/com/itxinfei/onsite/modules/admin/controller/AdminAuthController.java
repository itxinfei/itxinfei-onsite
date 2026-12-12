/**
 * 作者：心飞为你飞
 * 主页：https://gitee.com/itxinfei
 * 仓库：https://gitee.com/itxinfei/onsite
 * 描述：运营认证接口（08 §5.1：登录 / 本人资料 / 权限菜单树）。
 */
package com.itxinfei.onsite.modules.admin.controller;

import java.util.List;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.itxinfei.onsite.common.web.R;
import com.itxinfei.onsite.modules.admin.dto.AdminLoginReq;
import com.itxinfei.onsite.modules.admin.dto.AdminLoginResp;
import com.itxinfei.onsite.modules.admin.dto.AdminPermissionResp;
import com.itxinfei.onsite.modules.admin.dto.AdminProfileResp;
import com.itxinfei.onsite.modules.admin.service.AdminAuthService;

import cn.dev33.satoken.annotation.SaCheckLogin;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

/**
 * 运营认证接口（08 §5.1：登录 / 本人资料 / 权限菜单树）。
 *
 * <p>login 开放；profile/permissions 需 admin 登录态（方法级 {@code @SaCheckLogin(type="admin")}，
 * 类级不加以免拦截 login）。
 *
 * @author itxinfei-onsite
 * @since 1.0.0
 */
@RestController
@RequestMapping("/api/v1/admin/auth")
@RequiredArgsConstructor
public class AdminAuthController {

    private final AdminAuthService adminAuthService;

    /** 运营账号登录（08 §5.1）。 */
    @PostMapping("/login")
    public R<AdminLoginResp> login(@Valid @RequestBody AdminLoginReq req) {
        return R.ok(adminAuthService.login(req));
    }

    /** 当前登录账号资料（08 §5.1）。 */
    @GetMapping("/profile")
    @SaCheckLogin(type = "admin")
    public R<AdminProfileResp> profile() {
        return R.ok(adminAuthService.profile());
    }

    /** 当前账号权限菜单树（08 §5.1）。 */
    @GetMapping("/permissions")
    @SaCheckLogin(type = "admin")
    public R<List<AdminPermissionResp>> permissions() {
        return R.ok(adminAuthService.permissions());
    }
}