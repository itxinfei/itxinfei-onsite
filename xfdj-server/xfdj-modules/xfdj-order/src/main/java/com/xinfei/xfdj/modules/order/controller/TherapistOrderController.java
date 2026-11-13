package com.xinfei.xfdj.modules.order.controller;

import java.util.List;

import com.xinfei.xfdj.common.web.R;
import com.xinfei.xfdj.modules.order.dto.ArriveReq;
import com.xinfei.xfdj.modules.order.dto.DispatchOrderResp;
import com.xinfei.xfdj.modules.order.dto.RejectReq;
import com.xinfei.xfdj.modules.order.service.DispatchService;
import com.xinfei.xfdj.modules.order.service.FulfillmentService;
import com.xinfei.xfdj.modules.therapist.util.TherapistContext;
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
 * <p>M1 过渡：技师端暂无 Sa-Token 鉴权，以请求头 X-Therapist-Id 标识身份
 * （{@link TherapistContext}），M2 接入 StpLogic("therapist") 后替换为会话取值。
 *
 * @author xfdj
 * @since 1.0.0
 */
@Tag(name = "技师端-接单与履约")
@RestController
@RequestMapping("/api/v1/therapist/order")
public class TherapistOrderController {

    private final DispatchService dispatchService;
    private final FulfillmentService fulfillmentService;

    public TherapistOrderController(DispatchService dispatchService, FulfillmentService fulfillmentService) {
        this.dispatchService = dispatchService;
        this.fulfillmentService = fulfillmentService;
    }

    /** 接单确认（2→2 自环，08 §3.4）。 */
    @PostMapping("/{orderNo}/accept")
    public R<String> accept(@PathVariable String orderNo) {
        dispatchService.acceptByTherapist(TherapistContext.requireTherapistId(), orderNo);
        return R.ok("接单确认成功");
    }

    /** 抢单（1→2，CAS 竞争，08 §3.4）。 */
    @PostMapping("/{orderNo}/grab")
    public R<String> grab(@PathVariable String orderNo) {
        dispatchService.grab(TherapistContext.requireTherapistId(), orderNo);
        return R.ok("抢单成功");
    }

    /** 拒单回池（2→1，08 §3.4）。 */
    @PostMapping("/{orderNo}/reject")
    public R<String> reject(@PathVariable String orderNo, @Valid @RequestBody RejectReq req) {
        dispatchService.rejectByTherapist(TherapistContext.requireTherapistId(), orderNo, req);
        return R.ok("拒单成功");
    }

    /** 我的已派单列表（status=2，08 §3.4）。 */
    @GetMapping("/dispatched")
    public R<List<DispatchOrderResp>> dispatched() {
        return R.ok(dispatchService.listDispatchedByTherapist(TherapistContext.requireTherapistId()));
    }

    /** 抢单池（status=1，08 §3.4）。 */
    @GetMapping("/grab-pool")
    public R<List<DispatchOrderResp>> grabPool() {
        return R.ok(dispatchService.listGrabPool());
    }

    /** 出发（2→3，08 §3.4）。 */
    @PostMapping("/{orderNo}/depart")
    public R<String> depart(@PathVariable String orderNo) {
        fulfillmentService.depart(TherapistContext.requireTherapistId(), orderNo);
        return R.ok("出发成功");
    }

    /** 到达（3→4，GPS+拍照，08 §3.5）。 */
    @PostMapping("/{orderNo}/arrive")
    public R<String> arrive(@PathVariable String orderNo, @Valid @RequestBody ArriveReq req) {
        fulfillmentService.arrive(TherapistContext.requireTherapistId(), orderNo, req);
        return R.ok("到达确认成功");
    }

    /** 开始服务（4→5，拍照确认，08 §3.4）。 */
    @PostMapping("/{orderNo}/start")
    public R<String> start(@PathVariable String orderNo, @RequestParam(required = false) String image) {
        fulfillmentService.start(TherapistContext.requireTherapistId(), orderNo, image);
        return R.ok("服务开始");
    }

    /** 完成服务（5→6，时长校验，08 §3.4）。 */
    @PostMapping("/{orderNo}/complete")
    public R<String> complete(@PathVariable String orderNo) {
        fulfillmentService.complete(TherapistContext.requireTherapistId(), orderNo);
        return R.ok("服务完成");
    }
}