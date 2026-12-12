/**
 * 作者：心飞为你飞
 * 主页：https://gitee.com/itxinfei
 * 仓库：https://gitee.com/itxinfei/onsite
 * 描述：PIPL 人工审核/数据导出队列 Mapper（07 v1.24 §2.1 audit_queue 表）。
 */
package com.itxinfei.onsite.modules.user.mapper;

import java.time.LocalDateTime;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.itxinfei.onsite.modules.user.entity.AuditQueue;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

/**
 * PIPL 人工审核/数据导出队列 Mapper（07 v1.24 §2.1 {@code audit_queue} 表）。
 *
 * <p>归 itxinfei-onsite-user 模块所有；append-only 审计表，跨模块不得直接注入。
 *
 * @author itxinfei-onsite
 * @since 1.0.0
 */
@Mapper
public interface AuditQueueMapper extends BaseMapper<AuditQueue> {

    /**
     * 数据导出限频原子插入（19 §7 L293：限 7 天/次）。
     *
     * <p>单条 INSERT...SELECT WHERE NOT EXISTS 完成「7 天内无导出记录」校验与插入，
     * InnoDB 对扫描范围加 next-key 锁使并发请求串行化，避免 check-then-insert 的竞态窗口。
     * 影响行数为 0 表示限频命中（7 天内已有导出记录），调用方据此抛限频提示。
     *
     * @param id           雪花 ID（应用侧生成，与 BaseMapper 的 ASSIGN_ID 同源）
     * @param userId       用户 ID
     * @param requestBody  导出请求内容 JSON
     * @param slaDeadline  链接过期点（24h，08 §2.9）
     * @param cutoff       限频窗口起点（now - 7 天）
     * @return 影响行数：1=插入成功；0=限频命中
     */
    @Insert("INSERT INTO audit_queue (id, user_id, request_type, request_body, status, sla_deadline) "
            + "SELECT #{id}, #{userId}, 4, #{requestBody}, 0, #{slaDeadline} "
            + "WHERE NOT EXISTS (SELECT 1 FROM audit_queue "
            + "WHERE user_id = #{userId} AND request_type = 4 AND created_at > #{cutoff})")
    int insertExportIfNotRateLimited(@Param("id") Long id,
                                     @Param("userId") Long userId,
                                     @Param("requestBody") String requestBody,
                                     @Param("slaDeadline") LocalDateTime slaDeadline,
                                     @Param("cutoff") LocalDateTime cutoff);
}