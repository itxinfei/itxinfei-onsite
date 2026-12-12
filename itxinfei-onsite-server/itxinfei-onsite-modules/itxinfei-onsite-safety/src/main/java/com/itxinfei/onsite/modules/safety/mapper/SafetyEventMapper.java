/**
 * 作者：心飞为你飞
 * 主页：https://gitee.com/itxinfei
 * 仓库：https://gitee.com/itxinfei/onsite
 * 描述：安全事件 Mapper（07 序号 63 `safety_event` 表）。
 */
package com.itxinfei.onsite.modules.safety.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.itxinfei.onsite.modules.safety.entity.SafetyEvent;
import org.apache.ibatis.annotations.Mapper;

/**
 * 安全事件 Mapper（07 序号 63 `safety_event` 表）。
 *
 * <p>归 itxinfei-onsite-safety 模块所有；跨模块不得直接注入（AGENTS §6.1）。
 *
 * @author itxinfei-onsite
 * @since 1.0.0
 */
@Mapper
public interface SafetyEventMapper extends BaseMapper<SafetyEvent> {
}
