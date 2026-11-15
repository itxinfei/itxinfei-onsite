package com.xinfei.xfdj.modules.catalog.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.xinfei.xfdj.modules.catalog.entity.ServiceItem;
import org.apache.ibatis.annotations.Mapper;

/**
 * 服务项目 Mapper（07 §2.4 `service` 表）。
 *
 * @author xfdj
 * @since 1.0.0
 */
@Mapper
public interface ServiceItemMapper extends BaseMapper<ServiceItem> {
}