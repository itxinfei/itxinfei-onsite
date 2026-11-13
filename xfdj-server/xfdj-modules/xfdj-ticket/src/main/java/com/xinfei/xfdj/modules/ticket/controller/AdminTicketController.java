package com.xinfei.xfdj.modules.ticket.controller;

import java.util.List;
import java.util.Map;

import cn.dev33.satoken.annotation.SaCheckLogin;
import cn.dev33.satoken.stp.StpUtil;
import com.xinfei.xfdj.common.web.R;
import com.xinfei.xfdj.modules.ticket.dto.TicketDetailResp;
import com.xinfei.xfdj.modules.ticket.dto.TicketExecuteReq;
import com.xinfei.xfdj.modules.ticket.dto.TicketJudgeReq;
import com.xinfei.xfdj.modules.ticket.dto.TicketListResp;
import com.xinfei.xfdj.modules.ticket.service.TicketService;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * 运营端工单接口（08 §5.27 `/api/v1/admin/cs/tickets`）。
 *
 * <p>六态状态机全流程：受理(90→91) → 举证(91→92) → 裁决(91/92→93) →
 * 执行(93→94) → 关闭(93/94→95)。
 *
 * <p>M1 简化：处理人 agentId 取登录态（运营角色校验 M2 补 SaCheckRole）；
 * escalate/transfer/merge/timeline/satisfaction 等 08 扩展端点 M2 补。
 *
 * @author xfdj
 * @since 1.0.0
 */
@Tag(name = "运营端-工单")
@RestController
@RequestMapping("/api/v1/admin/cs/tickets")
public class AdminTicketController {

    private final TicketService ticketService;

    public AdminTicketController(TicketService ticketService) {
        this.ticketService = ticketService;
    }

    /** 工单列表（多维筛选：状态/类型）。 */
    @GetMapping
    @SaCheckLogin
    public R<List<TicketListResp>> list(@RequestParam(required = false) Integer status,
                                        @RequestParam(required = false) Integer ticketType) {
        return R.ok(ticketService.adminList(status, ticketType));
    }

    /** 工单详情。 */
    @GetMapping("/{ticketNo}")
    @SaCheckLogin
    public R<TicketDetailResp> detail(@PathVariable String ticketNo) {
        return R.ok(ticketService.adminDetail(ticketNo));
    }

    /** 受理（90→91，客服认领）。 */
    @PutMapping("/{ticketNo}/accept")
    @SaCheckLogin
    public R<Void> accept(@PathVariable String ticketNo) {
        long agentId = StpUtil.getLoginIdAsLong();
        ticketService.accept(ticketNo, agentId);
        return R.ok();
    }

    /** 发起举证（91→92，48h 举证期）。 */
    @PutMapping("/{ticketNo}/evidence")
    @SaCheckLogin
    public R<Void> evidence(@PathVariable String ticketNo) {
        long agentId = StpUtil.getLoginIdAsLong();
        ticketService.evidence(ticketNo, agentId);
        return R.ok();
    }

    /** 裁决（91/92→93）。 */
    @PutMapping("/{ticketNo}/judge")
    @SaCheckLogin
    public R<Void> judge(@PathVariable String ticketNo, @Valid @RequestBody TicketJudgeReq req) {
        long agentId = StpUtil.getLoginIdAsLong();
        ticketService.judge(ticketNo, agentId, req);
        return R.ok();
    }

    /** 执行裁决（93→94，退款/赔付等）。 */
    @PutMapping("/{ticketNo}/execute")
    @SaCheckLogin
    public R<Void> execute(@PathVariable String ticketNo, @Valid @RequestBody TicketExecuteReq req) {
        long agentId = StpUtil.getLoginIdAsLong();
        ticketService.execute(ticketNo, agentId, req);
        return R.ok();
    }

    /** 关闭工单（93/94→95，归档）。 */
    @PutMapping("/{ticketNo}/close")
    @SaCheckLogin
    public R<Void> close(@PathVariable String ticketNo) {
        long agentId = StpUtil.getLoginIdAsLong();
        ticketService.close(ticketNo, agentId);
        return R.ok();
    }

    /** 工单统计看板（按状态分组计数）。 */
    @GetMapping("/stats")
    @SaCheckLogin
    public R<Map<Integer, Long>> stats() {
        return R.ok(ticketService.stats());
    }
}