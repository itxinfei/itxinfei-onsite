/**
 * 作者：心飞为你飞
 * 主页：https://gitee.com/itxinfei
 * 仓库：https://gitee.com/itxinfei/onsite
 * 描述：技师收入隔离单测（11 Week5 行 131 场景 4：技师 A 仅可见本人收入，不可见技师 B）。
 */
package com.itxinfei.onsite.modules.order.service.impl;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.baomidou.mybatisplus.core.MybatisConfiguration;
import com.baomidou.mybatisplus.core.conditions.Wrapper;
import com.baomidou.mybatisplus.core.metadata.TableInfoHelper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.itxinfei.onsite.modules.order.dto.IncomeSummaryResp;
import com.itxinfei.onsite.modules.order.entity.Order;
import com.itxinfei.onsite.modules.order.mapper.OrderMapper;

import org.apache.ibatis.builder.MapperBuilderAssistant;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

/**
 * 技师收入隔离单测（11 Week5 行 131 场景 4：技师 A 仅可见本人收入，不可见技师 B）。
 *
 * <p>核心断言：所有收入查询均以当前认证技师 ID 为过滤参数，天然隔离他人数据。
 *
 * @author itxinfei-onsite
 * @since 1.0.0
 */
class TherapistIncomeServiceImplTest {

    private static final Long THERAPIST_A = 300L;
    private static final Long THERAPIST_B = 400L;

    private OrderMapper orderMapper;
    private TherapistIncomeServiceImpl service;

    @BeforeEach
    void setUp() {
        orderMapper = mock(OrderMapper.class);
        service = new TherapistIncomeServiceImpl(orderMapper);
    }

    /** MP Lambda 缓存初始化：纯单测不启动 Spring，LambdaWrapper 取列名需实体 TableInfo。 */
    @BeforeAll
    static void initTableInfo() {
        MapperBuilderAssistant assistant = new MapperBuilderAssistant(new MybatisConfiguration(), "");
        TableInfoHelper.initTableInfo(assistant, Order.class);
    }

    @Test
    void summaryScopedToOwnTherapistId() {
        when(orderMapper.sumCompletedPayAmount(eq(THERAPIST_A), any())).thenReturn(10000L);
        when(orderMapper.sumAllCompletedPayAmount(THERAPIST_A)).thenReturn(50000L);
        when(orderMapper.sumPendingSettlePayAmount(THERAPIST_A)).thenReturn(20000L);

        IncomeSummaryResp resp = service.getSummary(THERAPIST_A);

        assertThat(resp.monthIncome()).isEqualTo("10000");
        assertThat(resp.totalIncome()).isEqualTo("50000");
        assertThat(resp.pendingSettle()).isEqualTo("20000");
        // 三个聚合 SQL 均以当前技师 ID 为参数，天然隔离他人工单
        verify(orderMapper).sumCompletedPayAmount(eq(THERAPIST_A), any());
        verify(orderMapper).sumAllCompletedPayAmount(THERAPIST_A);
        verify(orderMapper).sumPendingSettlePayAmount(THERAPIST_A);
        // 绝不以他人 ID 查询
        verify(orderMapper, never()).sumAllCompletedPayAmount(THERAPIST_B);
        verify(orderMapper, never()).sumPendingSettlePayAmount(THERAPIST_B);
    }

    @Test
    @SuppressWarnings("unchecked")
    void entriesScopedToOwnTherapistId() {
        when(orderMapper.selectPage(any(), any())).thenReturn(new Page<Order>(0, 10));

        service.getEntries(THERAPIST_A, 1, 10);

        ArgumentCaptor<Wrapper<Order>> captor = ArgumentCaptor.forClass(Wrapper.class);
        verify(orderMapper).selectPage(any(), captor.capture());
        // 查询条件必须含 therapist_id 列（越权防护：仅查本人已完成订单）
        String sqlSegment = captor.getValue().getSqlSegment();
        assertThat(sqlSegment).contains("therapist_id");
    }
}