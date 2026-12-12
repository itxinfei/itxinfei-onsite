/**
 * 作者：心飞为你飞
 * 主页：https://gitee.com/itxinfei
 * 仓库：https://gitee.com/itxinfei/onsite
 * 描述：商户端派单与订单管理接口（08 §4.4 / §4.5）。
 */
package com.itxinfei.onsite.modules.order.controller;

import java.math.BigDecimal;
import java.util.List;

import cn.dev33.satoken.annotation.SaCheckLogin;
import com.itxinfei.onsite.common.web.R;
import com.itxinfei.onsite.starter.satoken.StpMerchantUtil;
import com.itxinfei.onsite.modules.order.dto.AssignReq;
import com.itxinfei.onsite.modules.order.dto.DispatchOrderResp;
import com.itxinfei.onsite.modules.order.dto.NearbyTherapistResp;
import com.itxinfei.onsite.modules.order.dto.OrderDetailResp;
import com.itxinfei.onsite.modules.order.dto.RejectReq;
import com.itxinfei.onsite.modules.order.dto.TrackPointResp;
import com.itxinfei.onsite.modules.order.dto.UrgeResp;
import com.itxinfei.onsite.modules.therapist.api.NearbyTherapistDTO;
import com.itxinfei.onsite.modules.order.service.DispatchService;
import com.itxinfei.onsite.modules.order.service.FulfillmentService;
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
 * 商户端派单与订单管理接口（08 §4.4 / §4.5）。
 *
 * <p>商户多账号鉴权：{@code @SaCheckLogin(type = "merchant")}，
 * 商户归属经 {@link StpMerchantUtil#getMerchantId()} 从 Session 获取（免查 DB）。
 *
 * @author itxinfei-onsite
 * @since 1.0.0
 */
@Tag(name = "商户端-派单与订单")
@RestController
@RequestMapping("/api/v1/merchant/order")
public class MerchantDispatchController {

    private final DispatchService dispatchService;
    private final FulfillmentService fulfillmentService;

    public MerchantDispatchController(DispatchService dispatchService, FulfillmentService fulfillmentService) {
        this.dispatchService = dispatchService;
        this.fulfillmentService = fulfillmentService;
    }

    /** 指派技师（1→2）。 */
    @PostMapping("/{orderNo}/assign")
    @SaCheckLogin(type = "merchant")
    public R<String> assign(@PathVariable String orderNo, @Valid @RequestBody AssignReq req) {
        dispatchService.assign(StpMerchantUtil.getMerchantId(), orderNo, req);
        return R.ok("指派成功");
    }

    /** 改派技师（1→1 回池 / 2→2 改派）。 */
    @PostMapping("/{orderNo}/reassign")
    @SaCheckLogin(type = "merchant")
    public R<String> reassign(@PathVariable String orderNo, @Valid @RequestBody AssignReq req) {
        dispatchService.reassign(StpMerchantUtil.getMerchantId(), orderNo, req);
        return R.ok("改派成功");
    }

    /** 商户拒单（1→12，全款退）。 */
    @PostMapping("/{orderNo}/reject")
    @SaCheckLogin(type = "merchant")
    public R<String> reject(@PathVariable String orderNo, @Valid @RequestBody RejectReq req) {
        dispatchService.rejectByMerchant(StpMerchantUtil.getMerchantId(), orderNo, req);
        return R.ok("拒单成功");
    }

    /** 商户订单列表（按状态筛选，可选）。 */
    @GetMapping("/list")
    @SaCheckLogin(type = "merchant")
    public R<List<DispatchOrderResp>> list(@RequestParam(required = false) Integer status) {
        return R.ok(dispatchService.listByMerchant(StpMerchantUtil.getMerchantId(), status));
    }

    /** 商户待接单池（status=1，创建时间倒序，08 §4.4 派单工作台）。 */
    @GetMapping("/pending")
    @SaCheckLogin(type = "merchant")
    public R<List<DispatchOrderResp>> pending() {
        return R.ok(dispatchService.listPendingByMerchant(StpMerchantUtil.getMerchantId()));
    }

    /** 商户订单详情（08 §4.5 GET /{orderNo}/detail；越权防护：仅本商户可见）。 */
    @GetMapping("/{orderNo}/detail")
    @SaCheckLogin(type = "merchant")
    public R<OrderDetailResp> detail(@PathVariable String orderNo) {
        return R.ok(dispatchService.merchantDetail(StpMerchantUtil.getMerchantId(), orderNo));
    }

    /** 履约轨迹查询（08 §4.5；越权防护：仅本商户订单可查轨迹）。 */
    @GetMapping("/{orderNo}/track")
    @SaCheckLogin(type = "merchant")
    public R<List<TrackPointResp>> track(@PathVariable String orderNo) {
        return R.ok(fulfillmentService.trackForMerchant(StpMerchantUtil.getMerchantId(), orderNo));
    }

    /** 商户催技师（零状态迁移，status∈[2,3]，频控 key 区分主体 m:，08 §4.4）。 */
    @PostMapping("/{orderNo}/urge")
    @SaCheckLogin(type = "merchant")
    public R<UrgeResp> urge(@PathVariable String orderNo) {
        return R.ok(dispatchService.urgeByMerchant(StpMerchantUtil.getMerchantId(), orderNo));
    }

    /**
     * 附近技师搜索（Redis GEO，派单辅助）。
     *
     * <p><b>契约状态</b>：已补录 08 v1.25 §4.4「接单派单」（原未收录，45 §8 O-83 已关闭）。
     */
    @GetMapping("/nearby-therapists")
    @SaCheckLogin(type = "merchant")
    public R<List<NearbyTherapistResp>> nearbyTherapists(
            @RequestParam BigDecimal longitude,
            @RequestParam BigDecimal latitude,
            @RequestParam(defaultValue = "5") double radiusKm) {
        List<NearbyTherapistDTO> nearby = dispatchService.searchNearbyTherapists(longitude, latitude, radiusKm);
        List<NearbyTherapistResp> resp = nearby.stream().map(n -> new NearbyTherapistResp(
                n.therapistId(), n.name(), n.distance(), n.onlineStatus(), n.level())).toList();
        return R.ok(resp);
    }
}