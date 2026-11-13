package com.xinfei.xfdj.modules.admin.mapper;

import org.apache.ibatis.annotations.Mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.xinfei.xfdj.modules.admin.entity.AuditLog;

/**
 * 操作审计 Mapper（07 §2 {@code audit_log} 表）。
 *
 * @author xfdj
 * @since 1.0.0
 */
@Mapper
public interface AuditLogMapper extends BaseMapper<AuditLog> {
}