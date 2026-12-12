/**
 * 作者：心飞为你飞
 * 主页：https://gitee.com/itxinfei
 * 仓库：https://gitee.com/itxinfei/onsite
 * 描述：技师端接单与履约接口（08 §3.4 / §3.5）。
 */
package com.itxinfei.onsite.modules.order.controller;

import java.util.List;

import com.itxinfei.onsite.common.web.R;
import com.itxinfei.onsite.common.web.PageResult;
import com.itxinfei.onsite.modules.order.dto.ArriveReq;
import com.itxinfei.onsite.modules.order.dto.DispatchOrderResp;
import com.itxinfei.onsite.modules.order.dto.ExtendReq;
import com.itxinfei.onsite.modules.order.dto.ExtendResp;
import com.itxinfei.onsite.modules.order.dto.RejectReq;
import com.itxinfei.onsite.modules.order.service.DispatchService;
import com.itxinfei.onsite.modules.order.service.FulfillmentService;
import com.itxinfei.onsite.starter.satoken.TherapistContext;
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
 * 技师端接单与履约接口（08 §3.4 / §3.5）。
 *
 * <p>鉴权：全局拦截器对 {@code /api/v1/therapist/**} 做双主体登录态兜底（08 §3），
 * 身份经 {@link TherapistContext} 从会话取（不再信任请求头裸值，O-78）。
 *
 * @author itxinfei-onsite
 * @since 1.0.0
 */
@Tag(name = "技师端-接单与履约")
@RestController
@RequestMapping("/api/v1/therapist/order")
public class TherapistOrderController {

    private final DispatchService dispatchService;
    private final FulfillmentService fulfillmentService;
    private final TherapistContext therapistContext;

    public TherapistOrderController(DispatchService dispatchService, FulfillmentService fulfillmentService,
                                    TherapistContext therapistContext) {
        this.dispatchService = dispatchService;
        this.fulfillmentService = fulfillmentService;
        this.therapistContext = therapistContext;
    }

    /** 接单确认（2→2 自环，08 §3.4）。 */
    @PostMapping("/{orderNo}/accept")
    public R<String> accept(@PathVariable String orderNo) {
        dispatchService.acceptByTherapist(therapistContext.requireTherapistId(), orderNo);
        return R.ok("接单确认成功");
    }

    /** 抢单（1→2，CAS 竞争，08 §3.4）。 */
    @PostMapping("/{orderNo}/grab")
    public R<String> grab(@PathVariable String orderNo) {
        dispatchService.grab(therapistContext.requireTherapistId(), orderNo);
        return R.ok("抢单成功");
    }

    /** 拒单回池（2→1，08 §3.4）。 */
    @PostMapping("/{orderNo}/reject")
    public R<String> reject(@PathVariable String orderNo, @Valid @RequestBody RejectReq req) {
        dispatchService.rejectByTherapist(therapistContext.requireTherapistId(), orderNo, req);
        return R.ok("拒单成功");
    }

    /** 我的已派单列表（status=2，08 §3.4 GET /order/dispatch-list）。 */
    @GetMapping("/dispatch-list")
    public R<List<DispatchOrderResp>> dispatched() {
        return R.ok(dispatchService.listDispatchedByTherapist(therapistContext.requireTherapistId()));
    }

    /** 新单抢单池（status=1，08 §3.4 GET /order/new-pool）。 */
    @GetMapping("/new-pool")
    public R<List<DispatchOrderResp>> grabPool() {
        return R.ok(dispatchService.listGrabPool());
    }

    /** 我的订单列表（按状态筛选，分页；08 §3.4 GET /order/list）。 */
    @GetMapping("/list")
    public R<PageResult<DispatchOrderResp>> list(
            @RequestParam(required = false) Integer status,
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "20") int pageSize) {
        return R.ok(dispatchService.listByTherapist(
                therapistContext.requireTherapistId(), status, page, pageSize));
    }

    /** 出发（2→3，08 §3.4）。 */
    @PostMapping("/{orderNo}/depart")
    public R<String> depart(@PathVariable String orderNo) {
        fulfillmentService.depart(therapistContext.requireTherapistId(), orderNo);
        return R.ok("出发成功");
    }

    /** 到达（3→4，GPS+拍照，08 §3.5）。 */
    @PostMapping("/{orderNo}/arrive")
    public R<String> arrive(@PathVariable String orderNo, @Valid @RequestBody ArriveReq req) {
        fulfillmentService.arrive(therapistContext.requireTherapistId(), orderNo, req);
        return R.ok("到达确认成功");
    }

    /** 开始服务（4→5，拍照确认，08 §3.4）。 */
    @PostMapping("/{orderNo}/start")
    public R<String> start(@PathVariable String orderNo, @RequestParam(required = false) String image) {
        fulfillmentService.start(therapistContext.requireTherapistId(), orderNo, image);
        return R.ok("服务开始");
    }

    /** 完成服务（5→6，时长校验，08 §3.4）。 */
    @PostMapping("/{orderNo}/complete")
    public R<String> complete(@PathVariable String orderNo) {
        fulfillmentService.complete(therapistContext.requireTherapistId(), orderNo);
        return R.ok("服务完成");
    }

    /** 技师端代用户完成验收确认（G9 透传，08 §3.5）。 */
    @PostMapping("/{orderNo}/user-confirm-end")
    public R<String> userConfirmEnd(@PathVariable String orderNo) {
        fulfillmentService.confirmEndAsTherapist(therapistContext.requireTherapistId(), orderNo);
        return R.ok("用户验收确认成功");
    }

    /** 发起加钟（生成补差价单，待用户 extend-confirm 支付后生效，08 §3.5）。 */
    @PostMapping("/{orderNo}/extend")
    public R<ExtendResp> extend(@PathVariable String orderNo, @Valid @RequestBody ExtendReq req) {
        return R.ok(fulfillmentService.extend(therapistContext.requireTherapistId(), orderNo, req));
    }
}