/**
 * 作者：心飞为你飞
 * 主页：https://gitee.com/itxinfei
 * 仓库：https://gitee.com/itxinfei/onsite
 * 描述：C 端订单接口（08 §2.5）。
 */
package com.itxinfei.onsite.modules.order.controller;

import java.util.List;

import cn.dev33.satoken.annotation.SaCheckLogin;
import cn.dev33.satoken.stp.StpUtil;
import com.itxinfei.onsite.common.web.R;
import com.itxinfei.onsite.modules.order.dto.MockPayResp;
import com.itxinfei.onsite.modules.order.dto.OrderCalcReq;
import com.itxinfei.onsite.modules.order.dto.OrderCalcResp;
import com.itxinfei.onsite.modules.order.dto.OrderCancelReq;
import com.itxinfei.onsite.modules.order.dto.OrderCreateReq;
import com.itxinfei.onsite.modules.order.dto.OrderCreateResp;
import com.itxinfei.onsite.modules.order.dto.OrderDetailResp;
import com.itxinfei.onsite.modules.order.dto.OrderListResp;
import com.itxinfei.onsite.modules.order.dto.OrderTrackResp;
import com.itxinfei.onsite.modules.order.dto.PrivacyCallResp;
import com.itxinfei.onsite.modules.order.dto.RefundApplyReq;
import com.itxinfei.onsite.modules.order.dto.RefundApplyResp;
import com.itxinfei.onsite.modules.order.dto.UrgeResp;
import com.itxinfei.onsite.modules.order.service.FulfillmentService;
import com.itxinfei.onsite.modules.order.service.OrderService;
import com.itxinfei.onsite.modules.order.service.PayService;
import com.itxinfei.onsite.modules.order.service.PrivacyCallService;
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
 * C 端订单接口（08 §2.5）。
 *
 * <p>Controller 薄：参数校验 + 调 Service + 组装返回；均需登录态（@SaCheckLogin）。
 * M1 Mock 支付入口挂在本控制器 {@code /{orderNo}/pay}（08 行 250 业务入口 + 行 318 Mock 通道合并），
 * M2 拆分为独立 PayController + 通道下单（15 §8）。
 *
 * @author itxinfei-onsite
 * @since 1.0.0
 */
@Tag(name = "C 端-订单")
@RestController
@RequestMapping("/api/v1/user/order")
public class UserOrderController {

    private final OrderService orderService;
    private final PayService payService;
    private final FulfillmentService fulfillmentService;
    private final PrivacyCallService privacyCallService;

    public UserOrderController(OrderService orderService, PayService payService,
                               FulfillmentService fulfillmentService,
                               PrivacyCallService privacyCallService) {
        this.orderService = orderService;
        this.payService = payService;
        this.fulfillmentService = fulfillmentService;
        this.privacyCallService = privacyCallService;
    }

    /** 费用试算（不下单）。 */
    @PostMapping("/calc")
    @SaCheckLogin
    public R<OrderCalcResp> calc(@Valid @RequestBody OrderCalcReq req) {
        long userId = StpUtil.getLoginIdAsLong();
        return R.ok(orderService.calc(userId, req));
    }

    /** 创建订单（status=0 待支付）。 */
    @PostMapping("/create")
    @SaCheckLogin
    public R<OrderCreateResp> create(@Valid @RequestBody OrderCreateReq req) {
        long userId = StpUtil.getLoginIdAsLong();
        return R.ok(orderService.create(userId, req));
    }

    /** 订单详情（越权防护：仅本人可见）。 */
    @GetMapping("/{orderNo}")
    @SaCheckLogin
    public R<OrderDetailResp> detail(@PathVariable String orderNo) {
        long userId = StpUtil.getLoginIdAsLong();
        return R.ok(orderService.detail(userId, orderNo));
    }

    /** 我的订单列表（按状态筛选，可选）。 */
    @GetMapping("/list")
    @SaCheckLogin
    public R<List<OrderListResp>> list(@RequestParam(required = false) Integer status) {
        long userId = StpUtil.getLoginIdAsLong();
        return R.ok(orderService.list(userId, status));
    }

    /** 取消订单（返回可退金额试算）。 */
    @PostMapping("/{orderNo}/cancel")
    @SaCheckLogin
    public R<String> cancel(@PathVariable String orderNo, @Valid @RequestBody OrderCancelReq req) {
        long userId = StpUtil.getLoginIdAsLong();
        return R.ok(orderService.cancel(userId, orderNo, req));
    }

    /**
     * 发起支付（M1 Mock 通道：返回 Mock 收银台跳转参数）。
     * M2 切换真实微信 JSAPI 下单（08 §2.6，15 §8）。
     */
    @PostMapping("/{orderNo}/pay")
    @SaCheckLogin
    public R<MockPayResp> pay(@PathVariable String orderNo) {
        long userId = StpUtil.getLoginIdAsLong();
        return R.ok(payService.mockPay(userId, orderNo));
    }

    /** G9 发起验收确认（6→6 自环，confirm_status 0→1，08 §2.5）。 */
    @PostMapping("/{orderNo}/confirm-start")
    @SaCheckLogin
    public R<String> confirmStart(@PathVariable String orderNo) {
        long userId = StpUtil.getLoginIdAsLong();
        fulfillmentService.confirmStart(userId, orderNo);
        return R.ok("验收确认已发起");
    }

    /** G9 完成验收确认（6→7，confirm_status 1→2，08 §2.5）。 */
    @PostMapping("/{orderNo}/confirm-end")
    @SaCheckLogin
    public R<String> confirmEnd(@PathVariable String orderNo) {
        long userId = StpUtil.getLoginIdAsLong();
        fulfillmentService.confirmEnd(userId, orderNo);
        return R.ok("验收确认完成");
    }

    /** 确认服务完成（6→6 确认自环·仅留痕，不迁移状态，08 §2.5 / 25 §2.1 行126）。 */
    @PostMapping("/{orderNo}/confirm-complete")
    @SaCheckLogin
    public R<String> confirmComplete(@PathVariable String orderNo) {
        long userId = StpUtil.getLoginIdAsLong();
        fulfillmentService.confirmComplete(userId, orderNo);
        return R.ok("服务完成已确认");
    }

    /** 虚拟号拨打（隐私号 AXB，写 privacy_number_bind，返回临时中转号，08 §2.5 / 24 90013）。 */
    @PostMapping("/{orderNo}/privacy-call")
    @SaCheckLogin
    public R<PrivacyCallResp> privacyCall(@PathVariable String orderNo) {
        long userId = StpUtil.getLoginIdAsLong();
        return R.ok(privacyCallService.privacyCall(userId, orderNo));
    }

    /** 确认加时/加项补差价（5→5 自环，08 §2.5）。 */
    @PostMapping("/{orderNo}/extend-confirm")
    @SaCheckLogin
    public R<String> extendConfirm(@PathVariable String orderNo) {
        long userId = StpUtil.getLoginIdAsLong();
        fulfillmentService.extendConfirm(userId, orderNo);
        return R.ok("加钟已确认");
    }

    /** 催单（零状态迁移，仅 Redis 频控留痕 + 通知，08 §2.7）。 */
    @PostMapping("/{orderNo}/urge")
    @SaCheckLogin
    public R<UrgeResp> urge(@PathVariable String orderNo) {
        long userId = StpUtil.getLoginIdAsLong();
        return R.ok(orderService.urge(userId, orderNo));
    }

    /** 履约轨迹（含 GPS + 技师摘要 + 当前位置，08 §2.7）。 */
    @GetMapping("/{orderNo}/track")
    @SaCheckLogin
    public R<OrderTrackResp> track(@PathVariable String orderNo) {
        long userId = StpUtil.getLoginIdAsLong();
        return R.ok(fulfillmentService.trackForUser(userId, orderNo));
    }

    /** 退款申请（6/7/8 → 9 售后中，写退款申请单，08 §2.5）。 */
    @PostMapping("/{orderNo}/refund-apply")
    @SaCheckLogin
    public R<RefundApplyResp> refundApply(@PathVariable String orderNo,
                                          @Valid @RequestBody RefundApplyReq req) {
        long userId = StpUtil.getLoginIdAsLong();
        return R.ok(orderService.refundApply(userId, orderNo, req));
    }
}