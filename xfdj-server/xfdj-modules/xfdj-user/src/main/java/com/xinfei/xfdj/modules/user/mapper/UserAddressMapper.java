package com.xinfei.xfdj.modules.user.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.xinfei.xfdj.modules.user.entity.UserAddress;
import org.apache.ibatis.annotations.Mapper;

/**
 * 用户地址 Mapper（07 §2 {@code user_address} 表）。
 *
 * <p>归 xfdj-user 模块所有；仅本模块 Service 注入，跨模块不得直接使用（AGENTS §6.1）。
 *
 * @author xfdj
 * @since 1.0.0
 */
@Mapper
public interface UserAddressMapper extends BaseMapper<UserAddress> {
}
