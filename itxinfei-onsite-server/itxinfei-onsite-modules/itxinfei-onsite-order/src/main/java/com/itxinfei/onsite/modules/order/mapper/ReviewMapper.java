/**
 * 作者：心飞为你飞
 * 主页：https://gitee.com/itxinfei
 * 仓库：https://gitee.com/itxinfei/onsite
 * 描述：订单评价 Mapper（07 §2.7 `review` 表）。
 */
package com.itxinfei.onsite.modules.order.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.itxinfei.onsite.modules.order.entity.Review;
import org.apache.ibatis.annotations.Mapper;

/**
 * 订单评价 Mapper（07 §2.7 `review` 表）。
 *
 * <p>归 itxinfei-onsite-order 模块所有；跨模块不得直接注入（AGENTS §6.1）。
 *
 * @author itxinfei-onsite
 * @since 1.0.0
 */
@Mapper
public interface ReviewMapper extends BaseMapper<Review> {
}