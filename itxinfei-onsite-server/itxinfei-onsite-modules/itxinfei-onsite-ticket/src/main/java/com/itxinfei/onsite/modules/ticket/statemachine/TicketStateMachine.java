/**
 * 作者：心飞为你飞
 * 主页：https://gitee.com/itxinfei
 * 仓库：https://gitee.com/itxinfei/onsite
 * 描述：工单状态机核心组件（25 §8.2 转换矩阵）。
 */
package com.itxinfei.onsite.modules.ticket.statemachine;

import com.itxinfei.onsite.common.error.ParamException;
import com.itxinfei.onsite.modules.ticket.entity.Ticket;
import com.itxinfei.onsite.modules.ticket.enums.TicketEvent;
import com.itxinfei.onsite.modules.ticket.enums.TicketStatus;
import com.itxinfei.onsite.modules.ticket.mapper.TicketMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.EnumMap;
import java.util.Map;

/**
 * 工单状态机核心组件（25 §8.2 转换矩阵）。
 *
 * <p>设计同 OrderStateMachine：EnumMap 双层注册（from→event→to），
 * fire 五步模板：查单→校验转换→CAS 更新→回写实体。
 * 事务边界由外层 Service 控制（本组件不加 @Transactional）。
 *
 * <p>转换矩阵（7 条边，5 个语义事件）：
 * <pre>
 * 90 SUBMITTED  --ACCEPT-->    91 ACCEPTED
 * 91 ACCEPTED   --EVIDENCE-->  92 EVIDENCING
 * 91 ACCEPTED   --JUDGE-->     93 JUDGED      （快速裁决，简单争议）
 * 92 EVIDENCING --JUDGE-->     93 JUDGED      （举证完毕裁决）
 * 93 JUDGED     --EXECUTE-->   94 EXECUTING   （退款/扣分/暂停等）
 * 93 JUDGED     --CLOSE-->     95 CLOSED      （裁决维持/撤回）
 * 94 EXECUTING  --CLOSE-->     95 CLOSED      （执行完毕归档）
 * </pre>
 *
 * @author itxinfei-onsite
 * @since 1.0.0
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class TicketStateMachine {

    private final TicketMapper ticketMapper;

    /** 转换矩阵：from → (event → to)。 */
    private static final EnumMap<TicketStatus, Map<TicketEvent, TicketStatus>> TRANSITIONS = new EnumMap<>(TicketStatus.class);

    static {
        // 25 §8.2 全量转换边注册
        register(TicketStatus.SUBMITTED, TicketEvent.ACCEPT, TicketStatus.ACCEPTED);
        register(TicketStatus.ACCEPTED, TicketEvent.EVIDENCE, TicketStatus.EVIDENCING);
        register(TicketStatus.ACCEPTED, TicketEvent.JUDGE, TicketStatus.JUDGED);
        register(TicketStatus.EVIDENCING, TicketEvent.JUDGE, TicketStatus.JUDGED);
        register(TicketStatus.JUDGED, TicketEvent.EXECUTE, TicketStatus.EXECUTING);
        register(TicketStatus.JUDGED, TicketEvent.CLOSE, TicketStatus.CLOSED);
        register(TicketStatus.EXECUTING, TicketEvent.CLOSE, TicketStatus.CLOSED);
    }

    private static void register(TicketStatus from, TicketEvent event, TicketStatus to) {
        TRANSITIONS.computeIfAbsent(from, k -> new EnumMap<>(TicketEvent.class)).put(event, to);
    }

    /**
     * 查询转换目标态，未注册返回 null。
     */
    public TicketStatus next(TicketStatus from, TicketEvent event) {
        Map<TicketEvent, TicketStatus> eventMap = TRANSITIONS.get(from);
        return eventMap == null ? null : eventMap.get(event);
    }

    /**
     * 触发状态迁移（CAS 乐观锁，以当前 status 值作 WHERE 条件）。
     *
     * @param ticketNo 工单编号
     * @param event    触发事件
     * @return 更新后的工单实体（status 已回写）
     * @throws ParamException 工单不存在 / 转换未注册 / CAS 竞争失败（24 无工单通用码，10002 兜底，待补码后切换）
     */
    public Ticket fire(String ticketNo, TicketEvent event) {
        // 1. 查单
        Ticket ticket = ticketMapper.findByNo(ticketNo);
        if (ticket == null) {
            throw new ParamException("工单不存在");
        }

        // 2. 校验转换
        TicketStatus from = TicketStatus.of(ticket.getStatus());
        TicketStatus to = next(from, event);
        if (to == null) {
            throw new ParamException("工单[" + ticketNo + "]当前状态[" + from.getLabel()
                    + "]不允许操作[" + event.getLabel() + "]");
        }

        // 3. CAS 更新（WHERE status = from）
        int rows = ticketMapper.casUpdateStatus(ticket.getId(), from.getValue(), to.getValue());
        if (rows == 0) {
            throw new ParamException("工单[" + ticketNo + "]状态已变更，请刷新后重试");
        }

        // 4. 回写实体
        ticket.setStatus(to.getValue());
        log.info("工单状态迁移: ticketNo={}, {}({}) -> {}({}), event={}",
                ticketNo, from.getLabel(), from.getValue(), to.getLabel(), to.getValue(), event);
        return ticket;
    }
}