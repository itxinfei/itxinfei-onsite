/**
 * 作者：心飞为你飞
 * 主页：https://gitee.com/itxinfei
 * 仓库：https://gitee.com/itxinfei/onsite
 * 描述：运营端用户管理接口（08 §5.3，4 端点）。
 */
package com.itxinfei.onsite.modules.user.controller;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.itxinfei.onsite.common.web.PageResult;
import com.itxinfei.onsite.common.web.R;
import com.itxinfei.onsite.modules.user.dto.AdminUserDetailResp;
import com.itxinfei.onsite.modules.user.dto.AdminUserListResp;
import com.itxinfei.onsite.modules.user.service.AdminUserService;

import cn.dev33.satoken.annotation.SaCheckLogin;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;

/**
 * 运营端用户管理接口（08 §5.3，4 端点）。
 *
 * <p>就近放 itxinfei-onsite-user 模块，直接调本模块 AdminUserService（不经 UserApi）。
 * 鉴权 {@code @SaCheckLogin(type="admin")}，全局 {@code /api/v1/admin/**} 兜底拦截二次保障（O-72）。
 * 按钮级 {@code @SaCheckPermission("system:user")} M2 补（同 AdminSysController 范式）。
 *
 * @author itxinfei-onsite
 * @since 1.0.0
 */
@Tag(name = "运营端-用户管理")
@RestController
@RequestMapping("/api/v1/admin/user")
@RequiredArgsConstructor
public class AdminUserController {

    private final AdminUserService adminUserService;

    /** 用户列表（keyword 模糊手机号/昵称/实名，status 精确，分页）。 */
    @GetMapping("/list")
    @SaCheckLogin(type = "admin")
    @Operation(summary = "用户列表（08 §5.3）")
    public R<PageResult<AdminUserListResp>> list(@RequestParam(required = false) String keyword,
                                                 @RequestParam(required = false) Integer status,
                                                 @RequestParam(defaultValue = "1") int page,
                                                 @RequestParam(defaultValue = "20") int pageSize) {
        return R.ok(adminUserService.list(keyword, status, page, pageSize));
    }

    /** 用户画像（PII 脱敏）。 */
    @GetMapping("/{id}/detail")
    @SaCheckLogin(type = "admin")
    @Operation(summary = "用户画像（08 §5.3）")
    public R<AdminUserDetailResp> detail(@PathVariable Long id) {
        return R.ok(adminUserService.detail(id));
    }

    /** 冻结/解冻用户（status 0 禁用 / 1 正常）。 */
    @PostMapping("/{id}/status")
    @SaCheckLogin(type = "admin")
    @Operation(summary = "冻结/解冻用户（08 §5.3）")
    public R<Void> changeStatus(@PathVariable Long id, @RequestParam Integer status) {
        adminUserService.changeStatus(id, status);
        return R.ok();
    }

    /**
     * 用户订单历史（08 §5.3）。
     *
     * <p>依赖 OrderApi（O-68 未就绪），M1 返回空页占位，避免跨模块直连 order 表（AGENTS §6.1）。
     * OrderApi 契约就绪后改为委派 OrderApi.listUserOrders(id, page, pageSize)。
     */
    @GetMapping("/{id}/orders")
    @SaCheckLogin(type = "admin")
    @Operation(summary = "用户订单历史（08 §5.3，OrderApi 未就绪暂空）")
    public R<PageResult<Object>> orders(@PathVariable Long id,
                                        @RequestParam(defaultValue = "1") int page,
                                        @RequestParam(defaultValue = "20") int pageSize) {
        return R.ok(PageResult.of(0, page, pageSize, java.util.List.of()));
    }
}
