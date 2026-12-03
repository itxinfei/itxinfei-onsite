/**
 * 作者：心飞为你飞
 * 主页：https://gitee.com/itxinfei
 * 仓库：https://gitee.com/itxinfei/xfdj
 * 描述：服务项目变更审计日志 Mapper（07 §2.4 `service_change_log` 表）。
 */
package com.itxinfei.xfdj.modules.catalog.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.itxinfei.xfdj.modules.catalog.entity.ServiceChangeLog;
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