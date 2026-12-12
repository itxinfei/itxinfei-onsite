/**
 * 作者：心飞为你飞
 * 主页：https://gitee.com/itxinfei
 * 仓库：https://gitee.com/itxinfei/onsite
 * 描述：操作审计 Mapper（07 §2 audit_log 表）。
 */
package com.itxinfei.onsite.modules.admin.mapper;

import org.apache.ibatis.annotations.Mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.itxinfei.onsite.modules.admin.entity.AuditLog;

/**
 * 操作审计 Mapper（07 §2 {@code audit_log} 表）。
 *
 * @author itxinfei-onsite
 * @since 1.0.0
 */
@Mapper
public interface AuditLogMapper extends BaseMapper<AuditLog> {
}