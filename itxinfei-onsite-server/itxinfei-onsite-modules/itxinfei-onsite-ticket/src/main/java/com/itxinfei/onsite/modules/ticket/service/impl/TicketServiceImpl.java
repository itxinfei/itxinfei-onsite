/**
 * 作者：心飞为你飞
 * 主页：https://gitee.com/itxinfei
 * 仓库：https://gitee.com/itxinfei/onsite
 * 描述：工单核心服务实现（08 §5.27 工单中心）。
 */
package com.itxinfei.onsite.modules.ticket.service.impl;

import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import org.redisson.api.RAtomicLong;
import org.redisson.api.RedissonClient;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.itxinfei.onsite.common.error.BusinessException;
import com.itxinfei.onsite.common.error.ParamException;
import com.itxinfei.onsite.modules.ticket.dto.TicketCreateReq;
import com.itxinfei.onsite.modules.ticket.dto.TicketDetailResp;
import com.itxinfei.onsite.modules.ticket.dto.TicketExecuteReq;
import com.itxinfei.onsite.modules.ticket.dto.TicketJudgeReq;
import com.itxinfei.onsite.modules.ticket.dto.TicketListResp;
import com.itxinfei.onsite.modules.ticket.entity.Ticket;
import com.itxinfei.onsite.modules.ticket.enums.TicketEvent;
import com.itxinfei.onsite.modules.ticket.enums.TicketStatus;
import com.itxinfei.onsite.modules.ticket.error.TicketErrorCode;
import com.itxinfei.onsite.modules.ticket.mapper.TicketMapper;
import com.itxinfei.onsite.modules.ticket.service.TicketService;
import com.itxinfei.onsite.modules.ticket.statemachine.TicketStateMachine;

/**
 * 工单核心服务实现（08 §5.27 工单中心）。
 *
 * <p>六态状态机流转委托 {@link TicketStateMachine}（CAS 乐观锁），
 * SLA 时间 / 裁决结果 / 执行金额等业务字段由本层在 fire 后补写。
 *
 * <p>M1 简化决策：
 * <ul>
 *   <li>SLA 截止时间：创建时按默认时长写入（首次响应 4h / 解决 72h），定时巡检 M2</li>
 *   <li>orderNo→orderId 关联：M1 仅接收暂不反查（跨模块 OrderApi 留 Week5+），orderId 置空</li>
 *   <li>时间线/附件管理：07 无独立日志表，M1 简化不做，M2 补 ticket_log/ticket_attachment</li>
 * </ul>
 *
 * @author itxinfei-onsite
 * @since 1.0.0
 */
@Service
public class TicketServiceImpl implements TicketService {

    /** SLA 首次响应时长（小时，01 §4.7 投诉 2h 内响应——M1 放宽至 4h 兜底）。 */
    private static final int SLA_FIRST_RESPONSE_HOURS = 4;

    /** SLA 解决时长（小时，01 §4.7 投诉 24h 内解决——M1 放宽至 72h 兜底）。 */
    private static final int SLA_RESOLVE_HOURS = 72;

    /** 工单默认优先级 P2（14 ticket_priority 字典）。 */
    private static final int DEFAULT_PRIORITY = 2;

    /** C 端默认来源：1=C端IM（14 ticket_source 字典）。 */
    private static final int SOURCE_USER_IM = 1;

    private final TicketMapper ticketMapper;
    private final TicketStateMachine stateMachine;
    private final RedissonClient redissonClient;

    public TicketServiceImpl(TicketMapper ticketMapper,
                             TicketStateMachine stateMachine,
                             RedissonClient redissonClient) {
        this.ticketMapper = ticketMapper;
        this.stateMachine = stateMachine;
        this.redissonClient = redissonClient;
    }

    // ==================== C 端（customer）====================

    @Override
    public String createByUser(Long userId, TicketCreateReq req) {
        LocalDateTime now = LocalDateTime.now();
        Ticket ticket = new Ticket();
        ticket.setTicketNo(generateTicketNo());
        ticket.setTicketType(req.ticketType());
        ticket.setPriority(req.priority() != null ? req.priority() : DEFAULT_PRIORITY);
        ticket.setSource(SOURCE_USER_IM);
        ticket.setStatus(TicketStatus.SUBMITTED.getValue());
        ticket.setUserId(userId);
        ticket.setTitle(req.title());
        ticket.setDescription(req.description());
        ticket.setSlaFirstResponseAt(now.plusHours(SLA_FIRST_RESPONSE_HOURS));
        ticket.setSlaResolveAt(now.plusHours(SLA_RESOLVE_HOURS));
        ticket.setCreatedAt(now);
        ticket.setUpdatedAt(now);
        ticket.setDeleted(0);
        ticketMapper.insert(ticket);
        return ticket.getTicketNo();
    }

    @Override
    public List<TicketListResp> listByUser(Long userId, Integer status) {
        LambdaQueryWrapper<Ticket> wrapper = new LambdaQueryWrapper<Ticket>()
                .eq(Ticket::getUserId, userId)
                .eq(status != null, Ticket::getStatus, status)
                .orderByDesc(Ticket::getCreatedAt);
        return ticketMapper.selectList(wrapper).stream()
                .map(this::toListItem)
                .collect(Collectors.toList());
    }

    @Override
    public TicketDetailResp detailByUser(Long userId, String ticketNo) {
        return toDetail(requireOwnedTicket(userId, ticketNo));
    }

    // ==================== 运营端（admin）====================

    @Override
    public List<TicketListResp> adminList(Integer status, Integer ticketType) {
        LambdaQueryWrapper<Ticket> wrapper = new LambdaQueryWrapper<Ticket>()
                .eq(status != null, Ticket::getStatus, status)
                .eq(ticketType != null, Ticket::getTicketType, ticketType)
                .orderByDesc(Ticket::getCreatedAt);
        return ticketMapper.selectList(wrapper).stream()
                .map(this::toListItem)
                .collect(Collectors.toList());
    }

    @Override
    public TicketDetailResp adminDetail(String ticketNo) {
        Ticket ticket = ticketMapper.findByNo(ticketNo);
        if (ticket == null) {
            throw new ParamException("工单不存在");
        }
        return toDetail(ticket);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void accept(String ticketNo, Long agentId) {
        Ticket ticket = stateMachine.fire(ticketNo, TicketEvent.ACCEPT);
        // 认领：写入处理人 + 首次响应时间（SLA 首次响应）
        ticket.setAssignedAgentId(agentId);
        if (ticket.getFirstResponseAt() == null) {
            ticket.setFirstResponseAt(LocalDateTime.now());
        }
        ticket.setUpdatedAt(LocalDateTime.now());
        ticketMapper.updateById(ticket);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void evidence(String ticketNo, Long agentId) {
        requireAssignedAgent(ticketNo, agentId);
        stateMachine.fire(ticketNo, TicketEvent.EVIDENCE);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void judge(String ticketNo, Long agentId, TicketJudgeReq req) {
        requireAssignedAgent(ticketNo, agentId);
        Ticket ticket = stateMachine.fire(ticketNo, TicketEvent.JUDGE);
        // 裁决结果回写（resolutionType 决定后续 execute/close 路径）
        ticket.setResolutionType(req.resolutionType());
        ticket.setResolutionNote(req.resolutionNote());
        ticket.setUpdatedAt(LocalDateTime.now());
        ticketMapper.updateById(ticket);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void execute(String ticketNo, Long agentId, TicketExecuteReq req) {
        requireAssignedAgent(ticketNo, agentId);
        Ticket ticket = stateMachine.fire(ticketNo, TicketEvent.EXECUTE);
        // 执行金额回写（退款/赔付，25 §8.2 执行动作）
        if (req.refundAmount() != null) {
            ticket.setRefundAmount(req.refundAmount());
        }
        if (req.compensationAmount() != null) {
            ticket.setCompensationAmount(req.compensationAmount());
        }
        ticket.setUpdatedAt(LocalDateTime.now());
        ticketMapper.updateById(ticket);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void close(String ticketNo, Long agentId) {
        requireAssignedAgent(ticketNo, agentId);
        Ticket ticket = stateMachine.fire(ticketNo, TicketEvent.CLOSE);
        // 关闭归档：关闭人 + 关闭时间 + 解决时间（SLA 解决）
        LocalDateTime now = LocalDateTime.now();
        ticket.setClosedBy(agentId);
        ticket.setClosedAt(now);
        if (ticket.getResolvedAt() == null) {
            ticket.setResolvedAt(now);
        }
        ticket.setUpdatedAt(now);
        ticketMapper.updateById(ticket);
    }

    @Override
    public Map<Integer, Long> stats() {
        Map<Integer, Long> result = new HashMap<>();
        for (Map<String, Object> row : ticketMapper.countGroupByStatus()) {
            result.put(((Number) row.get("status")).intValue(),
                    ((Number) row.get("cnt")).longValue());
        }
        return result;
    }

    // ==================== 内部方法 ====================

    /** 查工单并校验用户归属（越权防护：用户 A 不看到用户 B 工单）。 */
    private Ticket requireOwnedTicket(Long userId, String ticketNo) {
        Ticket ticket = ticketMapper.findByNo(ticketNo);
        if (ticket == null) {
            throw new ParamException("工单不存在");
        }
        if (!ticket.getUserId().equals(userId)) {
            throw new ParamException("工单不存在");
        }
        return ticket;
    }

    /** 校验当前处理人（41003：审核员不可操作非本人分配工单，24 §5.1）。 */
    private void requireAssignedAgent(String ticketNo, Long agentId) {
        Ticket ticket = ticketMapper.findByNo(ticketNo);
        if (ticket == null) {
            throw new ParamException("工单不存在");
        }
        if (ticket.getAssignedAgentId() == null || !ticket.getAssignedAgentId().equals(agentId)) {
            throw new BusinessException(TicketErrorCode.NOT_ASSIGNED_AGENT);
        }
    }

    /** 生成工单号：TK + yyMMdd + 6 位日序列（Redis INCR，TTL 48h，同 generateOrderNo 范式）。 */
    private String generateTicketNo() {
        String datePart = LocalDate.now().format(DateTimeFormatter.ofPattern("yyMMdd"));
        RAtomicLong seq = redissonClient.getAtomicLong("itxinfei-onsite:ticket:seq:" + datePart);
        long seqVal = seq.incrementAndGet();
        if (seqVal == 1) {
            seq.expire(Duration.ofHours(48));
        }
        return "TK" + datePart + String.format("%06d", seqVal);
    }

    /** 实体 → 列表项。 */
    private TicketListResp toListItem(Ticket ticket) {
        return new TicketListResp(
                ticket.getTicketNo(),
                ticket.getTicketType(),
                ticket.getPriority(),
                ticket.getStatus(),
                TicketStatus.of(ticket.getStatus()).getLabel(),
                ticket.getTitle(),
                ticket.getCreatedAt()
        );
    }

    /** 实体 → 详情。 */
    private TicketDetailResp toDetail(Ticket ticket) {
        return new TicketDetailResp(
                ticket.getTicketNo(),
                ticket.getTicketType(),
                ticketTypeLabel(ticket.getTicketType()),
                ticket.getPriority(),
                priorityLabel(ticket.getPriority()),
                ticket.getStatus(),
                TicketStatus.of(ticket.getStatus()).getLabel(),
                null, // orderNo 冗余展示 M1 暂不回填（跨模块查询留 Week5+）
                ticket.getTitle(),
                ticket.getDescription(),
                ticket.getAssignedAgentId(),
                ticket.getResolutionType(),
                ticket.getResolutionNote(),
                ticket.getCreatedAt(),
                ticket.getClosedAt()
        );
    }

    /** 工单类型中文（14 ticket_type 字典）。 */
    private String ticketTypeLabel(Integer type) {
        if (type == null) {
            return null;
        }
        return switch (type) {
            case 1 -> "投诉";
            case 2 -> "退款";
            case 3 -> "咨询";
            case 4 -> "建议";
            case 5 -> "紧急";
            case 6 -> "其他";
            default -> "未知";
        };
    }

    /** 优先级中文（14 ticket_priority 字典）。 */
    private String priorityLabel(Integer priority) {
        if (priority == null) {
            return null;
        }
        return switch (priority) {
            case 0 -> "P0";
            case 1 -> "P1";
            case 2 -> "P2";
            case 3 -> "P3";
            default -> "未知";
        };
    }
}