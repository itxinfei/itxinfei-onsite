/**
 * 作者：心飞为你飞
 * 主页：https://gitee.com/itxinfei
 * 仓库：https://gitee.com/itxinfei/onsite
 * 描述：商户 Mapper。
 */
package com.itxinfei.onsite.modules.merchant.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.itxinfei.onsite.modules.merchant.entity.Merchant;
import org.apache.ibatis.annotations.Mapper;

/**
 * 商户 Mapper。
 *
 * @author itxinfei-onsite
 * @since 1.0.0
 */
@Mapper
public interface MerchantMapper extends BaseMapper<Merchant> {
}