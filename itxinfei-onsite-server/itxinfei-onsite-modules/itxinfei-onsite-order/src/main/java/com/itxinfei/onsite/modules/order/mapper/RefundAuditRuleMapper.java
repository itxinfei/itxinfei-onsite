package com.itxinfei.onsite.modules.order.mapper;

import java.time.LocalDateTime;
import java.util.List;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.itxinfei.onsite.modules.order.entity.RefundAuditRule;

@Mapper
public interface RefundAuditRuleMapper extends BaseMapper<RefundAuditRule> {

    @Select("SELECT * FROM refund_audit_rule WHERE is_active = 1 AND deleted = 0 "
            + "AND effective_from <= #{now} AND (effective_to IS NULL OR effective_to > #{now})")
    List<RefundAuditRule> findActiveAt(@Param("now") LocalDateTime now);
}
