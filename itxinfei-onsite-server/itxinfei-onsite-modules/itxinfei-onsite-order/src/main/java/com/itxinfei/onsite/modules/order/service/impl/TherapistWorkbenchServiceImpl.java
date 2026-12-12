/**
 * 作者：心飞为你飞
 * 主页：https://gitee.com/itxinfei
 * 仓库：https://gitee.com/itxinfei/onsite
 * 描述：技师工作台服务实现（08 §3.3）。
 */
package com.itxinfei.onsite.modules.order.service.impl;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

import org.springframework.stereotype.Service;

import com.itxinfei.onsite.common.error.BusinessException;
import com.itxinfei.onsite.modules.order.dto.WorkbenchResp;
import com.itxinfei.onsite.modules.order.mapper.OrderMapper;
import com.itxinfei.onsite.modules.order.service.TherapistWorkbenchService;
import com.itxinfei.onsite.modules.therapist.api.TherapistApi;
import com.itxinfei.onsite.modules.therapist.api.dto.TherapistDTO;
import com.itxinfei.onsite.modules.order.error.DispatchErrorCode;

/**
 * 技师工作台服务实现（08 §3.3）。
 *
 * <p>收入口径 M1 简化：按已完成订单（status IN 7/8/13）实付金额合计，
 * 未扣平台抽佣（M1 无分账实体 split_record；M2 接分账流水后改为技师实收，留痕）。
 *
 * @author itxinfei-onsite
 * @since 1.0.0
 */
@Service
public class TherapistWorkbenchServiceImpl implements TherapistWorkbenchService {

    private final OrderMapper orderMapper;
    private final TherapistApi therapistApi;

    public TherapistWorkbenchServiceImpl(OrderMapper orderMapper, TherapistApi therapistApi) {
        this.orderMapper = orderMapper;
        this.therapistApi = therapistApi;
    }

    @Override
    public WorkbenchResp getWorkbench(Long therapistId) {
        TherapistDTO therapist = therapistApi.getById(therapistId);
        if (therapist == null) {
            throw new BusinessException(DispatchErrorCode.THERAPIST_NOT_FOUND);
        }

        LocalDateTime todayStart = LocalDate.now().atStartOfDay();
        LocalDateTime monthStart = LocalDate.now().withDayOfMonth(1).atStartOfDay();

        long todayOrders = orderMapper.countCompleted(therapistId, todayStart);
        long todayIncome = orderMapper.sumCompletedPayAmount(therapistId, todayStart);
        long pendingOrders = orderMapper.countPending(therapistId);
        long monthIncome = orderMapper.sumCompletedPayAmount(therapistId, monthStart);

        return new WorkbenchResp(
                todayOrders,
                String.valueOf(todayIncome),
                pendingOrders,
                therapist.getMonthOrders() != null ? therapist.getMonthOrders() : 0,
                String.valueOf(monthIncome),
                therapist.getGradeScore(),
                // M1 简化：待处理消息返回空数组，M2 接消息中心（08 §3.3 notifications）
                List.of()
        );
    }
}