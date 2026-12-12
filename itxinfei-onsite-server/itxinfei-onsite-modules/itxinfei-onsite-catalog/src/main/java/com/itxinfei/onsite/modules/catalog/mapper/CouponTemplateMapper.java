/**
 * 作者：心飞为你飞
 * 主页：https://gitee.com/itxinfei
 * 仓库：https://gitee.com/itxinfei/onsite
 * 描述：优惠券模板 Mapper（07 §2.8 coupon_template 表）。
 */
package com.itxinfei.onsite.modules.catalog.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.itxinfei.onsite.modules.catalog.entity.CouponTemplate;

import org.apache.ibatis.annotations.Mapper;

/**
 * 优惠券模板 Mapper（07 §2.8 {@code coupon_template} 表）。
 *
 * <p>归 itxinfei-onsite-catalog 模块所有；跨模块不得直接注入（AGENTS §6.1）。
 *
 * @author itxinfei-onsite
 * @since 1.0.0
 */
@Mapper
public interface CouponTemplateMapper extends BaseMapper<CouponTemplate> {
}
