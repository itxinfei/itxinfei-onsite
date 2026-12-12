/**
 * 作者：心飞为你飞
 * 主页：https://gitee.com/itxinfei
 * 仓库：https://gitee.com/itxinfei/onsite
 * 描述：分账记录 Mapper（07 §2.5 split_record 表）。
 */
package com.itxinfei.onsite.modules.order.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.itxinfei.onsite.modules.order.entity.SplitRecord;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

/**
 * 分账记录 Mapper（07 §2.5 {@code split_record} 表）。
 *
 * <p>归 itxinfei-onsite-order 模块所有；跨模块不得直接注入（AGENTS §6.1）。
 *
 * @author itxinfei-onsite
 * @since 1.0.0
 */
@Mapper
public interface SplitRecordMapper extends BaseMapper<SplitRecord> {

    /**
     * 商户已结算金额合计（分，is_split_done=2，经 order_no 关联 order 过滤 merchant_id）。
     *
     * <p>DB 侧聚合替代 Java 侧全量拉取求和（M1 审查修复：防大结果集 + 金额正确性）；
     * 走 split_record.uk_order + order.uk_order_no 索引。
     */
    @Select("SELECT COALESCE(SUM(sr.merchant_amount), 0) FROM split_record sr "
            + "JOIN `order` o ON o.order_no = sr.order_no "
            + "WHERE o.merchant_id = #{merchantId} AND sr.is_split_done = 2")
    long sumMerchantSettledAmount(@Param("merchantId") Long merchantId);
}
