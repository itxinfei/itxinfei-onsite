/**
 * 作者：心飞为你飞
 * 主页：https://gitee.com/itxinfei
 * 仓库：https://gitee.com/itxinfei/onsite
 * 描述：运营端订单监控接口（08 §5.6，5 端点；A5 追踪矩阵行）。
 */
package com.itxinfei.onsite.modules.order.controller;

import java.time.LocalDateTime;
import java.util.List;

import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.itxinfei.onsite.common.web.PageResult;
import com.itxinfei.onsite.common.web.R;
import com.itxinfei.onsite.modules.order.dto.AdminDispatchStatsResp;
import com.itxinfei.onsite.modules.order.dto.AdminFullTrackResp;
import com.itxinfei.onsite.modules.order.dto.AdminOrderCancelReq;
import com.itxinfei.onsite.modules.order.dto.AdminOrderListResp;
import com.itxinfei.onsite.modules.order.dto.AdminOrderPoolResp;
import com.itxinfei.onsite.modules.order.dto.AdminRefundResp;
import com.itxinfei.onsite.modules.order.dto.GpsTrailResp;
import com.itxinfei.onsite.modules.order.dto.OrderDetailResp;
import com.itxinfei.onsite.modules.order.dto.RefundAuditReq;
import com.itxinfei.onsite.modules.order.service.AdminOrderMonitorService;

import cn.dev33.satoken.annotation.SaCheckLogin;
import com.itxinfei.onsite.starter.satoken.StpAdminUtil;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

/**
 * 运营端订单监控接口（08 §5.6，5 端点；A5 追踪矩阵行）。
 *
 * <p>类级前缀 /api/v1/admin，方法级区分 order / refund 资源；
 * 登录态 {@code @SaCheckLogin(type = "admin")}（同 AdminDispatchController /
 * AdminTicketController），操作人取 {@link com.itxinfei.onsite.starter.satoken.StpAdminUtil}；
 * 按钮级 @SaCheckPermission 随 M2 RBAC 统一补齐。
 *
 * @author itxinfei-onsite
 * @since 1.0.0
 */
@Tag(name = "运营端-订单监控")
@RestController
@RequestMapping("/api/v1/admin")
@RequiredArgsConstructor
public class AdminOrderMonitorController {

    private final AdminOrderMonitorService adminOrderMonitorService;

    /** 全量订单分页列表（08 §5.6，status 精确 + keyword 模糊订单号/收件人）。 */
    @GetMapping("/order/list")
    @SaCheckLogin(type = "admin")
    public R<PageResult<AdminOrderListResp>> orderList(@RequestParam(required = false) Integer status,
                                                      @RequestParam(required = false) String keyword,
                                                      @RequestParam(defaultValue = "1") int page,
                                                      @RequestParam(defaultValue = "20") int pageSize) {
        return R.ok(adminOrderMonitorService.list(status, keyword, page, pageSize));
    }

    /** 订单详情（运营视角，不校验 C 端归属）。 */
    @GetMapping("/order/{orderNo}/detail")
    @SaCheckLogin(type = "admin")
    public R<OrderDetailResp> detail(@PathVariable String orderNo) {
        return R.ok(adminOrderMonitorService.detail(orderNo));
    }

    /** 完整履约轨迹（轨迹点 + 状态变更留痕，08 §5.6）。 */
    @GetMapping("/order/{orderNo}/full-track")
    @SaCheckLogin(type = "admin")
    public R<AdminFullTrackResp> fullTrack(@PathVariable String orderNo) {
        return R.ok(adminOrderMonitorService.fullTrack(orderNo));
    }

    /** GPS 轨迹回放（08 §5.29 G21：坐标序列 + 速度 + 里程，from/to 时间筛选可空）。 */
    @GetMapping("/order/{orderNo}/gps-trail")
    @SaCheckLogin(type = "admin")
    public R<GpsTrailResp> gpsTrail(@PathVariable String orderNo,
                                    @RequestParam(required = false)
                                    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss") LocalDateTime from,
                                    @RequestParam(required = false)
                                    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss") LocalDateTime to) {
        return R.ok(adminOrderMonitorService.gpsTrail(orderNo, from, to));
    }

    /** 退款工单分页列表（08 §5.6）。 */
    @GetMapping("/refund/list")
    @SaCheckLogin(type = "admin")
    public R<PageResult<AdminRefundResp>> refundList(@RequestParam(required = false) Integer status,
                                                    @RequestParam(defaultValue = "1") int page,
                                                    @RequestParam(defaultValue = "20") int pageSize) {
        return R.ok(adminOrderMonitorService.refundList(status, page, pageSize));
    }

    /** 退款审核（通过 9→10 / 驳回 9→7，25 §2.1；幂等 40004、非法状态 20007）。 */
    @PostMapping("/refund/{id}/audit")
    @SaCheckLogin(type = "admin")
    public R<Void> auditRefund(@PathVariable Long id, @Valid @RequestBody RefundAuditReq req) {
        adminOrderMonitorService.auditRefund(id, req, StpAdminUtil.getLoginIdAsLong());
        return R.ok();
    }

    // ==================== 派单调度（08 §5.5：pool / 强制取消 / stats） ====================

    /** 全量待派单池（08 §5.5，status=1 下单时间升序）。 */
    @GetMapping("/order/pool")
    @SaCheckLogin(type = "admin")
    public R<List<AdminOrderPoolResp>> pool() {
        return R.ok(adminOrderMonitorService.pool());
    }

    /** 强制取消（0/1/2→12，08 §5.5；已支付全额退款，M1 Mock 通道）。 */
    @PostMapping("/order/{orderNo}/cancel")
    @SaCheckLogin(type = "admin")
    public R<String> cancel(@PathVariable String orderNo, @Valid @RequestBody AdminOrderCancelReq req) {
        return R.ok(adminOrderMonitorService.forceCancel(orderNo, req, StpAdminUtil.getLoginIdAsLong()));
    }

    /** 派单效率统计（08 §5.5）。 */
    @GetMapping("/order/stats")
    @SaCheckLogin(type = "admin")
    public R<AdminDispatchStatsResp> stats() {
        return R.ok(adminOrderMonitorService.dispatchStats());
    }
}
