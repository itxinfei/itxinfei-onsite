package com.xinfei.xfdj.modules.user.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.xinfei.xfdj.modules.user.entity.EmergencyContact;
import org.apache.ibatis.annotations.Mapper;

/**
 * 紧急联系人 Mapper（07 v1.23 §2.14.4 {@code emergency_contact} 表）。
 *
 * <p>归 xfdj-user 模块所有；仅本模块 Service 注入，跨模块不得直接使用（AGENTS §6.1）。
 *
 * @author xfdj
 * @since 1.0.0
 */
@Mapper
public interface EmergencyContactMapper extends BaseMapper<EmergencyContact> {
}
