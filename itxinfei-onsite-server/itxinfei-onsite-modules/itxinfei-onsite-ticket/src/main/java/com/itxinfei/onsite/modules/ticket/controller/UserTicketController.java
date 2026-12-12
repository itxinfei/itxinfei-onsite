/**
 * 作者：心飞为你飞
 * 主页：https://gitee.com/itxinfei
 * 仓库：https://gitee.com/itxinfei/onsite
 * 描述：C 端工单接口（08 §5.27，路径前缀 /api/v1/customer/cs/tickets 对齐 08 契约）。
 */
package com.itxinfei.onsite.modules.ticket.controller;

import java.util.List;

import cn.dev33.satoken.annotation.SaCheckLogin;
import cn.dev33.satoken.stp.StpUtil;
import com.itxinfei.onsite.common.web.R;
import com.itxinfei.onsite.modules.ticket.dto.TicketCreateReq;
import com.itxinfei.onsite.modules.ticket.dto.TicketDetailResp;
import com.itxinfei.onsite.modules.ticket.dto.TicketListResp;
import com.itxinfei.onsite.modules.ticket.service.TicketService;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * C 端工单接口（08 §5.27，路径前缀 /api/v1/customer/cs/tickets 对齐 08 契约）。
 *
 * <p>Controller 薄：参数校验 + 调 Service + 组装返回；均需登录态（@SaCheckLogin）。
 *
 * @author itxinfei-onsite
 * @since 1.0.0
 */
@Tag(name = "C 端-工单")
@RestController
@RequestMapping("/api/v1/customer/cs/tickets")
public class UserTicketController {

    private final TicketService ticketService;

    public UserTicketController(TicketService ticketService) {
        this.ticketService = ticketService;
    }

    /** C 端创建工单（status=90 投诉提交）。 */
    @PostMapping
    @SaCheckLogin
    public R<String> create(@Valid @RequestBody TicketCreateReq req) {
        long userId = StpUtil.getLoginIdAsLong();
        return R.ok(ticketService.createByUser(userId, req));
    }

    /** 我的工单列表（按状态筛选，可选）。 */
    @GetMapping
    @SaCheckLogin
    public R<List<TicketListResp>> list(@RequestParam(required = false) Integer status) {
        long userId = StpUtil.getLoginIdAsLong();
        return R.ok(ticketService.listByUser(userId, status));
    }

    /** 工单详情（越权防护：仅本人可见）。 */
    @GetMapping("/{ticketNo}")
    @SaCheckLogin
    public R<TicketDetailResp> detail(@PathVariable String ticketNo) {
        long userId = StpUtil.getLoginIdAsLong();
        return R.ok(ticketService.detailByUser(userId, ticketNo));
    }
}