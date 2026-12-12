/**
 * 作者：心飞为你飞
 * 主页：https://gitee.com/itxinfei
 * 仓库：https://gitee.com/itxinfei/onsite
 * 描述：预警中心单测（11 Week4 任务 5：规则 1 技师在线=0 → P0）。
 */
package com.itxinfei.onsite.modules.ticket.service.impl;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import com.itxinfei.onsite.modules.therapist.api.TherapistApi;
import com.itxinfei.onsite.modules.ticket.dto.AlertItemResp;

/**
 * 预警中心单测（11 Week4 任务 5：规则 1 技师在线=0 → P0）。
 *
 * <p>覆盖：技师在线=0 触发 P0 告警（字段完整性）、技师在线>0 无告警。
 * 规则 2/3 M1 无数据源，始终返回空（不测）。
 *
 * @author itxinfei-onsite
 * @since 1.0.0
 */
class AlertServiceImplTest {

    private TherapistApi therapistApi;
    private AlertServiceImpl service;

    @BeforeEach
    void setUp() {
        therapistApi = mock(TherapistApi.class);
        service = new AlertServiceImpl(therapistApi);
    }

    @Test
    void listAlertsReturnsP0WhenNoTherapistOnline() {
        when(therapistApi.countOnline()).thenReturn(0L);

        List<AlertItemResp> alerts = service.listAlerts();

        assertThat(alerts).hasSize(1);
        AlertItemResp alert = alerts.get(0);
        assertThat(alert.alertType()).isEqualTo("THERAPIST_OFFLINE");
        assertThat(alert.priority()).isZero();
        assertThat(alert.targetId()).isNull();
        assertThat(alert.targetName()).isEqualTo("全平台");
        assertThat(alert.metricValue()).isEqualTo("0");
        assertThat(alert.threshold()).isEqualTo("0");
        assertThat(alert.triggeredAt()).isNotNull();
    }

    @Test
    void listAlertsReturnsEmptyWhenTherapistsOnline() {
        when(therapistApi.countOnline()).thenReturn(5L);

        List<AlertItemResp> alerts = service.listAlerts();

        assertThat(alerts).isEmpty();
        verify(therapistApi).countOnline();
    }
}