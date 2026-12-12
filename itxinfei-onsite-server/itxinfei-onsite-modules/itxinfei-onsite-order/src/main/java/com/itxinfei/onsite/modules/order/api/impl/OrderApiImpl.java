/**
 * 作者：心飞为你飞
 * 主页：https://gitee.com/itxinfei
 * 仓库：https://gitee.com/itxinfei/onsite
 * 描述：订单域对外 API 实现（O-64：sos-alert 族跨模块契约）。
 */
package com.itxinfei.onsite.modules.order.api.impl;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.itxinfei.onsite.modules.catalog.api.CatalogApi;
import com.itxinfei.onsite.modules.catalog.api.dto.ServiceItemDTO;
import com.itxinfei.onsite.modules.order.api.OrderApi;
import com.itxinfei.onsite.modules.order.api.dto.ActiveOrderDTO;
import com.itxinfei.onsite.modules.order.api.dto.TrackPointDTO;
import com.itxinfei.onsite.modules.order.entity.Order;
import com.itxinfei.onsite.modules.order.entity.OrderTrack;
import com.itxinfei.onsite.modules.order.enums.OrderStatus;
import com.itxinfei.onsite.modules.order.mapper.OrderMapper;
import com.itxinfei.onsite.modules.order.mapper.OrderTrackMapper;
import com.itxinfei.onsite.modules.therapist.api.TherapistApi;
import com.itxinfei.onsite.modules.therapist.api.dto.TherapistDTO;
import org.springframework.stereotype.Service;

/**
 * 订单域对外 API 实现（O-64：sos-alert 族跨模块契约）。
 *
 * <p>归 itxinfei-onsite-order 模块所有，直接注入本域 Mapper（AGENTS §6.1）；
 * 服务项/技师名称富化经 CatalogApi / TherapistApi（13 §16.1 跨模块契约）。
 *
 * @author itxinfei-onsite
 * @since 1.0.0
 */
@Service
public class OrderApiImpl implements OrderApi {

    /** 报警状态域（05 ⑰：status∈[2,5] 唯一口径，不扩 6+）。 */
    private static final List<Integer> ACTIVE_STATUS = List.of(
            OrderStatus.ASSIGNED.getValue(),
            OrderStatus.DEPARTED.getValue(),
            OrderStatus.ARRIVED.getValue(),
            OrderStatus.IN_SERVICE.getValue());

    /** G21 偏离巡检目标状态：4 已到达 / 5 服务中（25 状态机 G21 注在服务中节点；在途阶段无路线基线）。 */
    private static final List<Integer> SERVICE_PHASE_STATUS = List.of(
            OrderStatus.ARRIVED.getValue(),
            OrderStatus.IN_SERVICE.getValue());

    /** 巡检结果上限（M1 单轮巡检规模）。 */
    private static final int PATROL_LIMIT = 500;

    /** order_track.event_type=9 报警态（08 L351 事件枚举）。 */
    private static final int TRACK_EVENT_ALERT = 9;

    private final OrderMapper orderMapper;
    private final OrderTrackMapper orderTrackMapper;
    private final CatalogApi catalogApi;
    private final TherapistApi therapistApi;

    public OrderApiImpl(OrderMapper orderMapper, OrderTrackMapper orderTrackMapper,
                        CatalogApi catalogApi, TherapistApi therapistApi) {
        this.orderMapper = orderMapper;
        this.orderTrackMapper = orderTrackMapper;
        this.catalogApi = catalogApi;
        this.therapistApi = therapistApi;
    }

    @Override
    public ActiveOrderDTO getActiveOrderByUser(Long userId) {
        Order order = orderMapper.selectOne(new LambdaQueryWrapper<Order>()
                .eq(Order::getUserId, userId)
                .in(Order::getStatus, ACTIVE_STATUS)
                .orderByDesc(Order::getCreatedAt)
                .last("LIMIT 1"));
        return order == null ? null : toActiveDTO(order);
    }

    @Override
    public ActiveOrderDTO getActiveOrderByTherapist(Long therapistId) {
        // 技师端 sos-alert/share-trip 前置校验（08 §5.28 · O-115）：归属维度为 therapist_id
        Order order = orderMapper.selectOne(new LambdaQueryWrapper<Order>()
                .eq(Order::getTherapistId, therapistId)
                .in(Order::getStatus, ACTIVE_STATUS)
                .orderByDesc(Order::getCreatedAt)
                .last("LIMIT 1"));
        return order == null ? null : toActiveDTO(order);
    }

    /** 进行中订单 → 富化 DTO（服务项/技师名称经 CatalogApi / TherapistApi，13 §16.1）。 */
    private ActiveOrderDTO toActiveDTO(Order order) {
        String serviceName = null;
        if (order.getServiceId() != null) {
            ServiceItemDTO item = catalogApi.getById(order.getServiceId());
            serviceName = item == null ? null : item.getName();
        }
        String therapistName = null;
        if (order.getTherapistId() != null) {
            TherapistDTO therapist = therapistApi.getById(order.getTherapistId());
            therapistName = therapist == null ? null : therapist.getName();
        }
        return new ActiveOrderDTO(order.getId(), order.getOrderNo(), order.getUserId(), order.getStatus(),
                order.getAppointTime(), order.getAddressSnapshot(), order.getTherapistId(),
                order.getServiceId(), serviceName, therapistName);
    }

    @Override
    public void writeAlertTrack(Long orderId, BigDecimal longitude, BigDecimal latitude) {
        OrderTrack track = new OrderTrack();
        track.setOrderId(orderId);
        track.setEventType(TRACK_EVENT_ALERT);
        track.setLongitude(longitude);
        track.setLatitude(latitude);
        orderTrackMapper.insert(track);
    }

    @Override
    public List<TrackPointDTO> listRecentTracks(Long orderId, int minutes) {
        LocalDateTime since = LocalDateTime.now().minusMinutes(minutes);
        List<OrderTrack> tracks = orderTrackMapper.selectList(new LambdaQueryWrapper<OrderTrack>()
                .eq(OrderTrack::getOrderId, orderId)
                .ge(OrderTrack::getCreatedAt, since)
                .orderByAsc(OrderTrack::getCreatedAt));
        return tracks.stream()
                .map(t -> new TrackPointDTO(t.getLongitude(), t.getLatitude(), t.getCreatedAt()))
                .toList();
    }

    @Override
    public List<ActiveOrderDTO> listInServiceOrders() {
        List<Order> orders = orderMapper.selectList(new LambdaQueryWrapper<Order>()
                .in(Order::getStatus, SERVICE_PHASE_STATUS)
                .isNotNull(Order::getTherapistId)
                .gt(Order::getTherapistId, 0)
                .orderByAsc(Order::getStatus)
                .last("LIMIT " + PATROL_LIMIT));
        return orders.stream()
                .map(o -> new ActiveOrderDTO(o.getId(), o.getOrderNo(), o.getUserId(), o.getStatus(),
                        o.getAppointTime(), o.getAddressSnapshot(), o.getTherapistId(),
                        o.getServiceId(), null, null))
                .toList();
    }
}
