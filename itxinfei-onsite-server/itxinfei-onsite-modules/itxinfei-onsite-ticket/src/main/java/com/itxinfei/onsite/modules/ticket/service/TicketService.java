/**
 * 作者：心飞为你飞
 * 主页：https://gitee.com/itxinfei
 * 仓库：https://gitee.com/itxinfei/onsite
 * 描述：工单核心服务（08 §5.27 工单中心接口）。
 */
package com.itxinfei.onsite.modules.ticket.service;

import java.util.List;
import java.util.Map;

import com.itxinfei.onsite.modules.ticket.dto.TicketCreateReq;
import com.itxinfei.onsite.modules.ticket.dto.TicketDetailResp;
import com.itxinfei.onsite.modules.ticket.dto.TicketExecuteReq;
import com.itxinfei.onsite.modules.ticket.dto.TicketJudgeReq;
import com.itxinfei.onsite.modules.ticket.dto.TicketListResp;

/**
 * 工单核心服务（08 §5.27 工单中心接口）。
 *
 * <p>六态状态机 90-95（25 §8.2），C 端创建/查询 + 运营端全流程操作。
 *
 * @author itxinfei-onsite
 * @since 1.0.0
 */
public interface TicketService {

    // ==================== C 端（customer）====================

    /**
     * C 端创建工单（status=90 投诉提交）。
     *
     * @param userId 当前用户 ID
     * @param req    创建入参
     * @return 工单编号
     */
    String createByUser(Long userId, TicketCreateReq req);

    /**
     * C 端我的工单列表。
     *
     * @param userId 当前用户 ID
     * @param status 状态值（可空=全部）
     * @return 列表项
     */
    List<TicketListResp> listByUser(Long userId, Integer status);

    /**
     * C 端工单详情（校验用户归属，越权防护）。
     *
     * @param userId   当前用户 ID
     * @param ticketNo 工单编号
     * @return 详情视图
     */
    TicketDetailResp detailByUser(Long userId, String ticketNo);

    // ==================== 运营端（admin）====================

    /**
     * 运营端工单列表（多维筛选）。
     *
     * @param status     状态值（可空=全部）
     * @param ticketType 工单类型（可空=全部）
     * @return 列表项
     */
    List<TicketListResp> adminList(Integer status, Integer ticketType);

    /**
     * 运营端工单详情。
     *
     * @param ticketNo 工单编号
     * @return 详情视图
     */
    TicketDetailResp adminDetail(String ticketNo);

    /**
     * 受理（90→91，客服认领）。
     *
     * @param ticketNo 工单编号
     * @param agentId  处理人 ID
     */
    void accept(String ticketNo, Long agentId);

    /**
     * 发起举证（91→92，48h 举证期）。
     *
     * @param ticketNo 工单编号
     * @param agentId  处理人 ID
     */
    void evidence(String ticketNo, Long agentId);

    /**
     * 裁决（91/92→93，快速裁决或举证完毕裁决）。
     *
     * @param ticketNo 工单编号
     * @param agentId  处理人 ID
     * @param req      裁决入参
     */
    void judge(String ticketNo, Long agentId, TicketJudgeReq req);

    /**
     * 执行裁决（93→94，退款/扣分/暂停等）。
     *
     * @param ticketNo 工单编号
     * @param agentId  处理人 ID
     * @param req      执行入参
     */
    void execute(String ticketNo, Long agentId, TicketExecuteReq req);

    /**
     * 关闭工单（93/94→95，裁决维持/撤回或执行完毕归档）。
     *
     * @param ticketNo 工单编号
     * @param agentId  处理人 ID
     */
    void close(String ticketNo, Long agentId);

    /**
     * 工单统计看板（按状态分组计数）。
     *
     * @return key=状态值，value=数量
     */
    Map<Integer, Long> stats();
}