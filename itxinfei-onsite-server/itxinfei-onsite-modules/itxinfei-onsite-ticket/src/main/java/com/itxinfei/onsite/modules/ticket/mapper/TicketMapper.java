/**
 * 作者：心飞为你飞
 * 主页：https://gitee.com/itxinfei
 * 仓库：https://gitee.com/itxinfei/onsite
 * 描述：客服工单 Mapper（07 §2.14 `ticket` 表）。
 */
package com.itxinfei.onsite.modules.ticket.mapper;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.itxinfei.onsite.modules.ticket.entity.Ticket;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

import java.util.List;
import java.util.Map;

/**
 * 客服工单 Mapper（07 §2.14 `ticket` 表）。
 *
 * <p>归 itxinfei-onsite-ticket 模块所有；跨模块不得直接注入（AGENTS §6.1）。
 *
 * @author itxinfei-onsite
 * @since 1.0.0
 */
@Mapper
public interface TicketMapper extends BaseMapper<Ticket> {

    /** 按工单编号查询（uk_ticket_no 唯一）。 */
    default Ticket findByNo(String ticketNo) {
        return selectOne(new LambdaQueryWrapper<Ticket>().eq(Ticket::getTicketNo, ticketNo));
    }

    /**
     * CAS 更新状态（同 OrderStateMachine 乐观锁范式：WHERE status = 期望当前值）。
     *
     * <p>ticket 表无 version 列（07 §2.14），以当前状态值作 CAS 条件；
     * 返回 0 表示并发冲突或状态已被其他线程迁移。
     *
     * @param id         工单 ID
     * @param fromStatus 期望当前状态值
     * @param toStatus   目标状态值
     * @return 受影响行数（1=成功，0=冲突）
     */
    @Update("UPDATE ticket SET status = #{toStatus} WHERE id = #{id} AND status = #{fromStatus}")
    int casUpdateStatus(@Param("id") Long id,
                        @Param("fromStatus") Integer fromStatus,
                        @Param("toStatus") Integer toStatus);

    /**
     * 按状态分组计数（工单统计看板，原生 SQL 需手动过滤逻辑删除）。
     *
     * @return 每行 key=[status, cnt]
     */
    @Select("SELECT status, COUNT(*) AS cnt FROM ticket WHERE deleted = 0 GROUP BY status")
    List<Map<String, Object>> countGroupByStatus();
}