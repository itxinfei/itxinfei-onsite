package com.itxinfei.onsite.modules.order.entity;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@TableName("refund_rule")
public class RefundRule {

    @TableId(type = IdType.ASSIGN_ID)
    private Long id;
    private String tierCode;
    private String tierName;
    private BigDecimal minHours;
    private BigDecimal maxHours;
    private Integer refundRatio;
    private Integer travelFeeRatio;
    private Integer isActive;
    private LocalDateTime effectiveFrom;
    private LocalDateTime effectiveTo;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    private Integer deleted;
}
