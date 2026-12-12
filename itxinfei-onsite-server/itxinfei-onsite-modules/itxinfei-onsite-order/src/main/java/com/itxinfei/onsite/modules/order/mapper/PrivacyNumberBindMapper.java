/**
 * 作者：心飞为你飞
 * 主页：https://gitee.com/itxinfei
 * 仓库：https://gitee.com/itxinfei/onsite
 * 描述：虚拟号绑定 Mapper（07 序号 44 `privacy_number_bind` 表）。
 */
package com.itxinfei.onsite.modules.order.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.itxinfei.onsite.modules.order.entity.PrivacyNumberBind;
import org.apache.ibatis.annotations.Mapper;

/**
 * 虚拟号绑定 Mapper（07 序号 44 `privacy_number_bind` 表）。
 *
 * <p>归 itxinfei-onsite-order 模块所有；跨模块不得直接注入（AGENTS §6.1）。
 *
 * @author itxinfei-onsite
 * @since 1.0.0
 */
@Mapper
public interface PrivacyNumberBindMapper extends BaseMapper<PrivacyNumberBind> {
}
