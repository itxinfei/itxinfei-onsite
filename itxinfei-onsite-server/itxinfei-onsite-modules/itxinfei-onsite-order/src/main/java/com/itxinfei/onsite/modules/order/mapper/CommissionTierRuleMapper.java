/**
 * 作者：心飞为你飞
 * 主页：https://gitee.com/itxinfei
 * 仓库：https://gitee.com/itxinfei/onsite
 * 描述：阶梯抽佣规则 Mapper（07 §2 commission_tier_rule 表）。
 */
package com.itxinfei.onsite.modules.order.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.itxinfei.onsite.modules.order.entity.CommissionTierRule;
import org.apache.ibatis.annotations.Mapper;

/**
 * 阶梯抽佣规则 Mapper（07 §2 {@code commission_tier_rule} 表）。
 *
 * <p>归 itxinfei-onsite-order 模块所有（分账域，29 §4.1）；跨模块不得直接注入（AGENTS §6.1）。
 *
 * @author itxinfei-onsite
 * @since 1.0.0
 */
@Mapper
public interface CommissionTierRuleMapper extends BaseMapper<CommissionTierRule> {
}
