/**
 * 作者：心飞为你飞
 * 主页：https://gitee.com/itxinfei
 * 仓库：https://gitee.com/itxinfei/xfdj
 * 描述：安全事件 Mapper（07 序号 63 `safety_event` 表）。
 */
package com.itxinfei.xfdj.modules.safety.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.itxinfei.xfdj.modules.safety.entity.SafetyEvent;
import org.apache.ibatis.annotations.Mapper;

/**
 * 安全事件 Mapper（07 序号 63 `safety_event` 表）。
 *
 * <p>归 xfdj-safety 模块所有；跨模块不得直接注入（AGENTS §6.1）。
 *
 * @author xfdj
 * @since 1.0.0
 */
@Mapper
public interface SafetyEventMapper extends BaseMapper<SafetyEvent> {
}
