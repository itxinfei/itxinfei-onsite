/**
 * 作者：心飞为你飞
 * 主页：https://gitee.com/itxinfei
 * 仓库：https://gitee.com/itxinfei/xfdj
 * 描述：分账记录 Mapper（07 §2.5 split_record 表）。
 */
package com.xinfei.xfdj.modules.order.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.xinfei.xfdj.modules.order.entity.SplitRecord;

import org.apache.ibatis.annotations.Mapper;

/**
 * 分账记录 Mapper（07 §2.5 {@code split_record} 表）。
 *
 * <p>归 xfdj-order 模块所有；跨模块不得直接注入（AGENTS §6.1）。
 *
 * @author xfdj
 * @since 1.0.0
 */
@Mapper
public interface SplitRecordMapper extends BaseMapper<SplitRecord> {
}
