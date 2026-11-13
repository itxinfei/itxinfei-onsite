package com.xinfei.xfdj.modules.order.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.xinfei.xfdj.modules.order.entity.ReviewComplaint;

import org.apache.ibatis.annotations.Mapper;

/**
 * 投诉工单 Mapper（07 §2.7 {@code review_complaint} 表）。
 *
 * <p>归 xfdj-order 模块所有；跨模块不得直接注入（AGENTS §6.1）。
 *
 * @author xfdj
 * @since 1.0.0
 */
@Mapper
public interface ReviewComplaintMapper extends BaseMapper<ReviewComplaint> {
}
