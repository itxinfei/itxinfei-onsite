/**
 * 作者：心飞为你飞
 * 主页：https://gitee.com/itxinfei
 * 仓库：https://gitee.com/itxinfei/onsite
 * 描述：阶梯抽佣规则实体（07 §2 commission_tier_rule 表，29 §4.1 唯一真源）。
 */
package com.itxinfei.onsite.modules.order.entity;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import com.baomidou.mybatisplus.annotation.TableName;

import lombok.Getter;
import lombok.Setter;

/**
 * 阶梯抽佣规则实体（07 §2 {@code commission_tier_rule} 表，V1 基线 L135）。
 *
 * <p>29 §4.1 唯一真源：命中 {@code tier_min_gmv < 月GMV ≤ tier_max_gmv} 档
 * （(min,max] 口径，NULL=无上限）→ platform_rate（%）。
 * scope_type：1 平台默认 / 2 商户级覆盖（商户级优先）。
 *
 * @author itxinfei-onsite
 * @since 1.0.0
 */
@Getter
@Setter
@TableName("commission_tier_rule")
public class CommissionTierRule {

    /** 规则 ID（雪花，应用侧生成）。 */
    private Long id;

    /** 作用域：1 平台默认 / 2 商户级覆盖。 */
    private Integer scopeType;

    /** scope=2 时必填：商户 ID。 */
    private Long merchantId;

    /** 档下界：月 GMV（分，不含；首档为 0）。 */
    private Long tierMinGmv;

    /** 档上界：月 GMV（分，含；NULL=无上限）。 */
    private Long tierMaxGmv;

    /** 平台抽佣比例（%，DECIMAL(5,2)）。 */
    private BigDecimal platformRate;

    /** 统计口径：1 自然月。 */
    private Integer statPeriod;

    /** 状态：1 启用 / 0 停用。 */
    private Integer status;

    /** 创建时间。 */
    private LocalDateTime createdAt;

    /** 更新时间。 */
    private LocalDateTime updatedAt;
}
