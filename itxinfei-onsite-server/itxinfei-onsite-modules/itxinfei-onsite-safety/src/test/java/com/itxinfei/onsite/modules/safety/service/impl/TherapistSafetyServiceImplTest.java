/**
 * 作者：心飞为你飞
 * 主页：https://gitee.com/itxinfei
 * 仓库：https://gitee.com/itxinfei/onsite
 * 描述：技师端安全中心服务单测（08 §5.28 sos-alert 族 · O-115）。
 */
package com.itxinfei.onsite.modules.safety.service.impl;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.math.BigDecimal;
import java.time.Duration;
import java.time.LocalDateTime;
import java.util.List;

import com.itxinfei.onsite.common.error.ParamException;
import com.itxinfei.onsite.infrastructure.config.ConfigService;
import com.itxinfei.onsite.modules.order.api.OrderApi;
import com.itxinfei.onsite.modules.order.api.dto.ActiveOrderDTO;
import com.itxinfei.onsite.modules.safety.dto.SosAlertReq;
import com.itxinfei.onsite.modules.safety.entity.SafetyEvent;
import com.itxinfei.onsite.modules.safety.mapper.SafetyEventMapper;
import com.itxinfei.onsite.modules.therapist.api.TherapistEmergencyContactApi;
import com.itxinfei.onsite.modules.therapist.api.dto.TherapistEmergencyContactDTO;
import com.itxinfei.onsite.modules.ticket.api.TicketApi;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.redisson.api.RBucket;
import org.redisson.api.RedissonClient;
import tools.jackson.databind.ObjectMapper;

/**
 * 技师端安全中心服务单测（08 §5.28 sos-alert 族，O-115 第 210 批）。
 *
 * <p>覆盖：无进行中订单 / 冷却命中 / 正常建单与承载口径（user_id=订单用户、
 * therapist_id=触发技师、工单 owner=订单用户）/ 分享间隔 / 无默认联系人 / current-trip。
 *
 * @author itxinfei-onsite
 * @since 1.0.0
 */
class TherapistSafetyServiceImplTest {

    private static final long THERAPIST_ID = 7L;
    private static final long ORDER_USER_ID = 11L;

    private SafetyEventMapper safetyEventMapper;
    private OrderApi orderApi;
    private TicketApi ticketApi;
    private TherapistEmergencyContactApi contactApi;
    private ConfigService configService;
    private RedissonClient redissonClient;
    private TherapistSafetyServiceImpl service;

    @BeforeEach
    @SuppressWarnings("unchecked")
    void setUp() {
        safetyEventMapper = mock(SafetyEventMapper.class);
        orderApi = mock(OrderApi.class);
        ticketApi = mock(TicketApi.class);
        contactApi = mock(TherapistEmergencyContactApi.class);
        configService = mock(ConfigService.class);
        redissonClient = mock(RedissonClient.class);
        RBucket<Object> bucket = mock(RBucket.class);
        when(redissonClient.getBucket(anyString())).thenReturn(bucket);
        // 默认放行（未命中冷却/间隔）；命中场景在各用例内覆写为 false
        when(bucket.setIfAbsent(anyString(), any(Duration.class))).thenReturn(true);
        when(configService.getInt(eq("safety.sos_cooldown_seconds"), anyInt())).thenReturn(120);
        when(configService.getInt(eq("safety.share_interval_seconds"), anyInt())).thenReturn(300);
        service = new TherapistSafetyServiceImpl(safetyEventMapper, orderApi, ticketApi,
                contactApi, configService, redissonClient, new ObjectMapper());
    }

    private ActiveOrderDTO activeOrder() {
        return new ActiveOrderDTO(100L, "XF20261126001", ORDER_USER_ID, 5,
                LocalDateTime.now().plusHours(1), "{\"longitude\":116.4,\"latitude\":39.9}",
                THERAPIST_ID, 200L, "全身推拿", "王技师");
    }

    @Test
    void sosAlertRejectsWhenNoActiveOrder() {
        when(orderApi.getActiveOrderByTherapist(THERAPIST_ID)).thenReturn(null);

        assertThatThrownBy(() -> service.sosAlert(THERAPIST_ID, new SosAlertReq(null, null)))
                .isInstanceOf(ParamException.class)
                .hasMessageContaining("无进行中");
        verify(safetyEventMapper, never()).insert(any(SafetyEvent.class));
        verify(ticketApi, never()).createEmergencyTicket(anyLong(), anyString(), anyString(), anyString());
    }

    @Test
    void sosAlertRejectsOnCooldown() {
        RBucket<Object> bucket = mock(RBucket.class);
        when(redissonClient.getBucket(anyString())).thenReturn(bucket);
        when(bucket.setIfAbsent(anyString(), any(Duration.class))).thenReturn(false);

        assertThatThrownBy(() -> service.sosAlert(THERAPIST_ID, new SosAlertReq(null, null)))
                .isInstanceOf(ParamException.class)
                .hasMessageContaining("冷却中");
        verify(orderApi, never()).getActiveOrderByTherapist(anyLong());
    }

    @Test
    void sosAlertBuildsP0TicketWithOrderUserAsOwnerAndRecordsTriggerTherapist() {
        when(orderApi.getActiveOrderByTherapist(THERAPIST_ID)).thenReturn(activeOrder());
        when(orderApi.listRecentTracks(eq(100L), anyInt())).thenReturn(List.of());
        when(ticketApi.createEmergencyTicket(anyLong(), anyString(), anyString(), anyString()))
                .thenReturn("TK20261126001");

        var resp = service.sosAlert(THERAPIST_ID, new SosAlertReq(new BigDecimal("116.4"), new BigDecimal("39.9")));

        // 承载口径（O-115 第 210 批）：user_id = 订单用户；therapist_id = 触发技师
        ArgumentCaptor<SafetyEvent> eventCaptor = ArgumentCaptor.forClass(SafetyEvent.class);
        verify(safetyEventMapper).insert(eventCaptor.capture());
        assertThat(eventCaptor.getValue().getUserId()).isEqualTo(ORDER_USER_ID);
        assertThat(eventCaptor.getValue().getTherapistId()).isEqualTo(THERAPIST_ID);
        assertThat(eventCaptor.getValue().getEventType()).isEqualTo(0);
        assertThat(eventCaptor.getValue().getPriority()).isEqualTo(0);
        assertThat(eventCaptor.getValue().getOrderId()).isEqualTo(100L);
        // P0 工单 owner = 订单用户（与 C 端一致），不是触发技师
        verify(ticketApi).createEmergencyTicket(eq(ORDER_USER_ID), eq("XF20261126001"),
                anyString(), anyString());
        verify(orderApi).writeAlertTrack(eq(100L), any(BigDecimal.class), any(BigDecimal.class));
        assertThat(resp.eventId()).isNotBlank();
        assertThat(resp.ticketNo()).isEqualTo("TK20261126001");
        assertThat(resp.message()).contains("5分钟");
    }

    @Test
    void sosAlertStillCompletesWithoutDefaultContact() {
        when(orderApi.getActiveOrderByTherapist(THERAPIST_ID)).thenReturn(activeOrder());
        when(contactApi.getDefaultContact(THERAPIST_ID)).thenReturn(null);
        when(ticketApi.createEmergencyTicket(anyLong(), anyString(), anyString(), anyString()))
                .thenReturn("TK20261126002");

        var resp = service.sosAlert(THERAPIST_ID, new SosAlertReq(null, null));

        assertThat(resp.ticketNo()).isEqualTo("TK20261126002");
        verify(safetyEventMapper).insert(any(SafetyEvent.class));
    }

    @Test
    void sosAlertNotifiesDefaultContact() {
        when(orderApi.getActiveOrderByTherapist(THERAPIST_ID)).thenReturn(activeOrder());
        when(contactApi.getDefaultContact(THERAPIST_ID)).thenReturn(
                new TherapistEmergencyContactDTO(1L, "李四", 2, "13912345678", 1));
        when(ticketApi.createEmergencyTicket(anyLong(), anyString(), anyString(), anyString()))
                .thenReturn("TK20261126003");

        service.sosAlert(THERAPIST_ID, new SosAlertReq(null, null));

        // 技师端只通知默认联系人（08 §5.28 两端用途差异）
        verify(contactApi).getDefaultContact(THERAPIST_ID);
    }

    @Test
    void shareTripRejectsOnInterval() {
        RBucket<Object> bucket = mock(RBucket.class);
        when(redissonClient.getBucket(anyString())).thenReturn(bucket);
        when(bucket.setIfAbsent(anyString(), any(Duration.class))).thenReturn(false);

        assertThatThrownBy(() -> service.shareTrip(THERAPIST_ID, null))
                .isInstanceOf(ParamException.class)
                .hasMessageContaining("间隔未到");
        verify(orderApi, never()).getActiveOrderByTherapist(anyLong());
    }

    @Test
    void shareTripRejectsWhenNoDefaultContact() {
        when(orderApi.getActiveOrderByTherapist(THERAPIST_ID)).thenReturn(activeOrder());
        when(contactApi.getDefaultContact(THERAPIST_ID)).thenReturn(null);

        assertThatThrownBy(() -> service.shareTrip(THERAPIST_ID, null))
                .isInstanceOf(ParamException.class)
                .hasMessageContaining("默认紧急联系人");
    }

    @Test
    void shareTripSucceedsWithDefaultContact() {
        when(orderApi.getActiveOrderByTherapist(THERAPIST_ID)).thenReturn(activeOrder());
        when(contactApi.getDefaultContact(THERAPIST_ID)).thenReturn(
                new TherapistEmergencyContactDTO(1L, "李四", 2, "13912345678", 1));

        var resp = service.shareTrip(THERAPIST_ID,
                new com.itxinfei.onsite.modules.safety.dto.ShareTripReq(null, null));

        assertThat(resp.shared()).isTrue();
        assertThat(resp.intervalSeconds()).isEqualTo(300);
    }

    @Test
    void currentTripReturnsViewOrEmpty() {
        when(orderApi.getActiveOrderByTherapist(THERAPIST_ID)).thenReturn(activeOrder());

        var view = service.currentTrip(THERAPIST_ID);

        assertThat(view).isNotNull();
        assertThat(view.orderNo()).isEqualTo("XF20261126001");
        assertThat(view.statusLabel()).isEqualTo("服务中");
        assertThat(view.therapistName()).isEqualTo("王技师");

        when(orderApi.getActiveOrderByTherapist(THERAPIST_ID)).thenReturn(null);
        assertThat(service.currentTrip(THERAPIST_ID)).isNull();
    }
}
