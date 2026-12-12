/**
 * 作者：心飞为你飞
 * 主页：https://gitee.com/itxinfei
 * 仓库：https://gitee.com/itxinfei/onsite
 * 描述：运营端派单接口（08 §5.5 强制指派）。
 */
package com.itxinfei.onsite.modules.order.controller;

import cn.dev33.satoken.annotation.SaCheckLogin;
import com.itxinfei.onsite.starter.satoken.StpAdminUtil;
import com.itxinfei.onsite.common.web.R;
import com.itxinfei.onsite.modules.order.dto.AssignReq;
import com.itxinfei.onsite.modules.order.service.DispatchService;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 运营端派单接口（08 §5.5 强制指派）。
 *
 * <p>M1 简化：运营角色校验 M2 补 SaCheckRole；处理人取登录态（同 AdminTicketController 范式）。
 *
 * @author itxinfei-onsite
 * @since 1.0.0
 */
@Tag(name = "运营端-派单")
@RestController
@RequestMapping("/api/v1/admin/order")
public class AdminDispatchController {

    private final DispatchService dispatchService;

    public AdminDispatchController(DispatchService dispatchService) {
        this.dispatchService = dispatchService;
    }

    /** 强制指派技师（1→2，绕过商户归属校验，08 §5.5）。 */
    @PostMapping("/{orderNo}/force-assign")
    @SaCheckLogin(type = "admin")
    public R<String> forceAssign(@PathVariable String orderNo, @Valid @RequestBody AssignReq req) {
        long adminId = StpAdminUtil.getLoginIdAsLong();
        dispatchService.forceAssign(adminId, orderNo, req);
        return R.ok("强制指派成功");
    }
}