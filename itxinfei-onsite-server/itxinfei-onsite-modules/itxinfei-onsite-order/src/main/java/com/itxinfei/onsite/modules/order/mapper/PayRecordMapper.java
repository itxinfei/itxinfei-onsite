/**
 * 作者：心飞为你飞
 * 主页：https://gitee.com/itxinfei
 * 仓库：https://gitee.com/itxinfei/onsite
 * 描述：支付记录 Mapper（07 §2.6 pay_record 表）。
 */
package com.itxinfei.onsite.modules.order.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.itxinfei.onsite.modules.order.entity.PayRecord;

import org.apache.ibatis.annotations.Mapper;

/**
 * 支付记录 Mapper（07 §2.6 {@code pay_record} 表）。
 *
 * <p>归 itxinfei-onsite-order 模块所有；跨模块不得直接注入（AGENTS §6.1）。
 *
 * @author itxinfei-onsite
 * @since 1.0.0
 */
@Mapper
public interface PayRecordMapper extends BaseMapper<PayRecord> {
}
