package com.xinfei.xfdj.modules.catalog.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.xinfei.xfdj.modules.catalog.entity.ServiceChangeLog;
import org.apache.ibatis.annotations.Mapper;

/**
 * 服务项目变更审计日志 Mapper（07 §2.4 `service_change_log` 表）。
 *
 * @author xfdj
 * @since 1.0.0
 */
@Mapper
public interface ServiceChangeLogMapper extends BaseMapper<ServiceChangeLog> {
}