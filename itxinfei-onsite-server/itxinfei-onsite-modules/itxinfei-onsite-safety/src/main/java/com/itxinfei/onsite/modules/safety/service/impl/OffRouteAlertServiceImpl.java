/**
 * 作者：心飞为你飞
 * 主页：https://gitee.com/itxinfei
 * 仓库：https://gitee.com/itxinfei/onsite
 * 描述：偏离路线巡检服务实现（08 §5.29 G21）。
 */
package com.itxinfei.onsite.modules.safety.service.impl;

import java.util.ArrayList;
import java.util.List;

import org.springframework.stereotype.Service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.itxinfei.onsite.infrastructure.config.ConfigService;
import com.itxinfei.onsite.modules.order.api.OrderApi;
import com.itxinfei.onsite.modules.order.api.dto.ActiveOrderDTO;
import com.itxinfei.onsite.modules.safety.dto.OffRouteAlertResp;
import com.itxinfei.onsite.modules.safety.entity.SafetyEvent;
import com.itxinfei.onsite.modules.safety.mapper.SafetyEventMapper;
import com.itxinfei.onsite.modules.safety.service.OffRouteAlertService;
import com.itxinfei.onsite.modules.therapist.api.TherapistApi;
import com.itxinfei.onsite.modules.therapist.api.dto.LocationPointDTO;
import com.itxinfei.onsite.modules.ticket.api.TicketApi;
import lombok.extern.slf4j.Slf4j;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;
import tools.jackson.databind.node.ObjectNode;

/**
 * 偏离路线巡检服务实现（08 §5.29 G21）。
 *
 * <p>巡检范围：服务期订单（status 4 已到达 / 5 服务中；25 状态机 G21 注在服务中节点，
 * 在途阶段无路线基线）。告警条件：技师最新 GPS（Redis GEO）距服务地址（addressSnapshot）
 * 超过 {@code safety.off_route_threshold_m}（35 #37=2000）→
 * safety_event(event_type=2 GPS偏离, P1) + 紧急工单 P1（注册 ticket_type=5）。
 *
 * <p>去重：① 同单存在待处理/处理中偏离事件（status 0/1）跳过；② 当前位置距上次
 * 偏离事件快照 {@code safety.auto_alert_radius_m}（35 #36=500）内 → GPS 抖动不重报。
 * WS cs_sla_alert 推送报警工作台 = M2（M1 无真通道，41 呼叫中心组网），M1 日志留痕。
 *
 * @author itxinfei-onsite
 * @since 1.0.0
 */
@Slf4j
@Service
public class OffRouteAlertServiceImpl implements OffRouteAlertService {

    /** 安全事件类型：2 GPS偏离>2000m（07 safety_event.event_type）。 */
    private static final int EVENT_TYPE_OFF_ROUTE = 2;

    /** 优先级：1=P1（07 safety_event.priority）。 */
    private static final int PRIORITY_P1 = 1;

    /** 处置状态：0 待处理 / 1 处理中（07 safety_event.status）。 */
    private static final List<Integer> ACTIVE_EVENT_STATUS = List.of(0, 1);

    private final OrderApi orderApi;
    private final TherapistApi therapistApi;
    private final TicketApi ticketApi;
    private final SafetyEventMapper safetyEventMapper;
    private final ConfigService configService;
    private final ObjectMapper objectMapper;

    public OffRouteAlertServiceImpl(OrderApi orderApi, TherapistApi therapistApi, TicketApi ticketApi,
                                    SafetyEventMapper safetyEventMapper, ConfigService configService,
                                    ObjectMapper objectMapper) {
        this.orderApi = orderApi;
        this.therapistApi = therapistApi;
        this.ticketApi = ticketApi;
        this.safetyEventMapper = safetyEventMapper;
        this.configService = configService;
        this.objectMapper = objectMapper;
    }

    @Override
    public OffRouteAlertResp scanAndAlert() {
        int thresholdM = configService.getInt("safety.off_route_threshold_m", 2000);
        int driftRadiusM = configService.getInt("safety.auto_alert_radius_m", 500);
        List<ActiveOrderDTO> orders = orderApi.listInServiceOrders();
        List<String> alerted = new ArrayList<>();
        for (ActiveOrderDTO order : orders) {
            if (alertOffRoute(order, thresholdM, driftRadiusM)) {
                alerted.add(order.orderNo());
            }
        }
        return new OffRouteAlertResp(orders.size(), alerted.size(), alerted);
    }

    private boolean alertOffRoute(ActiveOrderDTO order, int thresholdM, int driftRadiusM) {
        LocationPointDTO loc = therapistApi.getLatestLocation(order.therapistId());
        if (loc == null) {
            return false;
        }
        double[] addr = parseLatLng(order.addressSnapshot());
        if (addr == null) {
            return false;
        }
        double distM = haversineMeters(loc.longitude().doubleValue(), loc.latitude().doubleValue(), addr[0], addr[1]);
        if (distM <= thresholdM) {
            return false;
        }

        // 去重①：同单存在待处理/处理中偏离事件（处置中不重复告警）
        Long activeCount = safetyEventMapper.selectCount(new LambdaQueryWrapper<SafetyEvent>()
                .eq(SafetyEvent::getOrderId, order.orderId())
                .eq(SafetyEvent::getEventType, EVENT_TYPE_OFF_ROUTE)
                .in(SafetyEvent::getStatus, ACTIVE_EVENT_STATUS));
        if (activeCount != null && activeCount > 0) {
            return false;
        }

        // 去重②（35 #36）：当前位置距上次偏离快照在漂移半径内 → GPS 抖动，不重报
        SafetyEvent last = safetyEventMapper.selectOne(new LambdaQueryWrapper<SafetyEvent>()
                .eq(SafetyEvent::getOrderId, order.orderId())
                .eq(SafetyEvent::getEventType, EVENT_TYPE_OFF_ROUTE)
                .orderByDesc(SafetyEvent::getCreatedAt)
                .last("LIMIT 1"));
        if (last != null) {
            double[] lastPos = parseLatLng(last.getGpsSnapshot());
            if (lastPos != null
                    && haversineMeters(loc.longitude().doubleValue(), loc.latitude().doubleValue(),
                            lastPos[0], lastPos[1]) < driftRadiusM) {
                return false;
            }
        }

        // 落 safety_event（event_type=2 GPS偏离，P1）+ 建 P1 紧急工单
        ObjectNode snap = objectMapper.createObjectNode();
        snap.put("longitude", loc.longitude().doubleValue());
        snap.put("latitude", loc.latitude().doubleValue());
        snap.put("distanceM", Math.round(distM));

        SafetyEvent event = new SafetyEvent();
        event.setOrderId(order.orderId());
        event.setUserId(order.userId());
        event.setTherapistId(order.therapistId());
        event.setEventType(EVENT_TYPE_OFF_ROUTE);
        event.setPriority(PRIORITY_P1);
        event.setGpsSnapshot(snap.toString());
        event.setStatus(0);
        safetyEventMapper.insert(event);

        String ticketNo = ticketApi.createSafetyAlertTicket(order.userId(), order.orderNo(),
                "偏离路线预警：" + order.orderNo() + " 偏离服务地址 " + (long) distM + "m",
                "订单 " + order.orderNo() + "（状态 " + order.status() + "）技师最新 GPS 距服务地址 " + (long) distM
                        + "m，超阈值 " + thresholdM + "m，坐标（" + loc.longitude() + "," + loc.latitude() + "）。",
                PRIORITY_P1);
        // M1 无 WS 真通道：cs_sla_alert 推送报警工作台 M2 随呼叫中心组网补（41），本日志为 M1 口径
        log.warn("[OffRouteAlert] 偏离预警 order={} 偏离={}m safetyEvent={} ticket={}",
                order.orderNo(), (long) distM, event.getId(), ticketNo);
        return true;
    }

    /** 解析 {longitude, latitude} JSON（addressSnapshot / gpsSnapshot），缺失或格式异常返回 null。 */
    private double[] parseLatLng(String json) {
        if (json == null || json.isBlank()) {
            return null;
        }
        try {
            JsonNode node = objectMapper.readTree(json);
            JsonNode lng = node.get("longitude");
            JsonNode lat = node.get("latitude");
            if (lng == null || lat == null || !lng.isNumber() || !lat.isNumber()) {
                return null;
            }
            return new double[]{lng.asDouble(), lat.asDouble()};
        } catch (Exception e) {
            return null;
        }
    }

    /** Haversine 大圆距离（米，地球半径 6371km）。 */
    private static double haversineMeters(double lng1, double lat1, double lng2, double lat2) {
        final double earthRadiusM = 6_371_000.0;
        double dLat = Math.toRadians(lat2 - lat1);
        double dLng = Math.toRadians(lng2 - lng1);
        double a = Math.sin(dLat / 2) * Math.sin(dLat / 2)
                + Math.cos(Math.toRadians(lat1)) * Math.cos(Math.toRadians(lat2))
                * Math.sin(dLng / 2) * Math.sin(dLng / 2);
        return 2 * earthRadiusM * Math.asin(Math.min(1.0, Math.sqrt(a)));
    }
}
