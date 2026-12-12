/**
 * 作者：心飞为你飞
 * 主页：https://gitee.com/itxinfei
 * 仓库：https://gitee.com/itxinfei/onsite
 * 描述：运营端分账接口（08 §5.12 admin/order/{orderNo}/trigger-split + split-status）。
 */
package com.itxinfei.onsite.modules.order.controller;

import com.itxinfei.onsite.common.web.R;
import com.itxinfei.onsite.modules.order.dto.SplitStatusResp;
import com.itxinfei.onsite.modules.order.dto.SplitTriggerReq;
import com.itxinfei.onsite.modules.order.dto.SplitTriggerResp;
import com.itxinfei.onsite.modules.order.service.SplitService;
import com.itxinfei.onsite.starter.satoken.StpAdminUtil;
import cn.dev33.satoken.annotation.SaCheckLogin;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 运营端分账接口（08 §5.12 分账触发（内部 T+1 专用））。
 *
 * <p>M1 调用方：运营后台「分账重试」按钮 + 定时兜底；不暴露给 C 端/技师端（08 §5.12）。
 * 权限点 finance:split（14 RBAC 种子 id60）由网关侧菜单鉴权承载，接口层仅校验运营登录态。
 *
 * @author itxinfei-onsite
 * @since 1.0.0
 */
@Tag(name = "运营端-分账")
@RestController
@RequestMapping("/api/v1/admin/order")
@RequiredArgsConstructor
public class AdminSplitController {

    private final SplitService splitService;

    /** T+1 触发分账（成功置 order.status=13 + split_record.is_split_done=2，08 §5.12）。 */
    @PostMapping("/{orderNo}/trigger-split")
    @SaCheckLogin(type = "admin")
    public R<SplitTriggerResp> triggerSplit(@PathVariable String orderNo,
                                            @Valid @RequestBody(required = false) SplitTriggerReq req) {
        long adminId = StpAdminUtil.getLoginIdAsLong();
        return R.ok(splitService.triggerSplit(
                orderNo,
                req == null ? null : req.triggerSource(),
                req == null ? null : req.idempotencyKey(),
                adminId));
    }

    /** 查询分账进度（含通道流水号 channelSerialNo，08 §5.12）。 */
    @GetMapping("/{orderNo}/split-status")
    @SaCheckLogin(type = "admin")
    public R<SplitStatusResp> splitStatus(@PathVariable String orderNo) {
        return R.ok(splitService.splitStatus(orderNo));
    }
}
