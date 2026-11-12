package com.xinfei.xfdj.infrastructure.config.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.xinfei.xfdj.infrastructure.config.entity.SysConfig;
import org.apache.ibatis.annotations.Mapper;

/**
 * 系统配置 Mapper（07 §6.2 {@code sys_config} 表）。
 *
 * <p>仅供 {@code ConfigService} 基础设施层使用；业务模块不得直接注入（AGENTS §6.1 模块所有权）。
 *
 * @author xfdj
 * @since 1.0.0
 */
@Mapper
public interface SysConfigMapper extends BaseMapper<SysConfig> {
}
