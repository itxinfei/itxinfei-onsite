package com.itxinfei.onsite.modules.order.entity;

import java.time.LocalDateTime;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@TableName("refund_audit_rule")
public class RefundAuditRule {

    @TableId(type = IdType.ASSIGN_ID)
    private Long id;
    private String ruleCode;
    private String ruleName;
    private Long minFen;
    private Long maxFen;
    private Integer auditLevel;
    private Integer slaHours;
    private Integer isActive;
    private LocalDateTime effectiveFrom;
    private LocalDateTime effectiveTo;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    private Integer deleted;
}
