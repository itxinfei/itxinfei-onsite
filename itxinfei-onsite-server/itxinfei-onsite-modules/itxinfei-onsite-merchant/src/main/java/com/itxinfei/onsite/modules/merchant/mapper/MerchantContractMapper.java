/**
 * 作者：心飞为你飞
 * 主页：https://gitee.com/itxinfei
 * 仓库：https://gitee.com/itxinfei/onsite
 * 描述：商户合同快照 Mapper（07 §2B merchant_contract 表）。
 */
package com.itxinfei.onsite.modules.merchant.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.itxinfei.onsite.modules.merchant.entity.MerchantContract;
import org.apache.ibatis.annotations.Mapper;

/**
 * 商户合同快照 Mapper（07 §2B merchant_contract 表）。
 *
 * <p>归 itxinfei-onsite-merchant 模块所有；跨模块不得直接注入（AGENTS §6.1）。
 *
 * @author itxinfei-onsite
 * @since 1.0.0
 */
@Mapper
public interface MerchantContractMapper extends BaseMapper<MerchantContract> {
}
