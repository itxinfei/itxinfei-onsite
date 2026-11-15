package com.xinfei.xfdj.modules.user.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.xinfei.xfdj.modules.user.entity.AuditQueue;
import org.apache.ibatis.annotations.Mapper;

/**
 * PIPL 更正权人工审核队列 Mapper（07 v1.24 §2.1 {@code audit_queue} 表）。
 *
 * <p>归 xfdj-user 模块所有；append-only 审计表，跨模块不得直接注入。
 *
 * @author xfdj
 * @since 1.0.0
 */
@Mapper
public interface AuditQueueMapper extends BaseMapper<AuditQueue> {
}