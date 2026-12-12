/**
 * 作者：心飞为你飞
 * 主页：https://gitee.com/itxinfei
 * 仓库：https://gitee.com/itxinfei/onsite
 * 描述：运营端阶梯抽佣档位服务实现（08 §5.4 commission-tier/{id}）。
 */
package com.itxinfei.onsite.modules.order.service.impl;

import java.math.BigDecimal;

import org.springframework.stereotype.Service;

import com.itxinfei.onsite.common.error.ParamException;
import com.itxinfei.onsite.modules.order.dto.CommissionTierResp;
import com.itxinfei.onsite.modules.order.dto.CommissionTierUpdateReq;
import com.itxinfei.onsite.modules.order.entity.CommissionTierRule;
import com.itxinfei.onsite.modules.order.mapper.CommissionTierRuleMapper;
import com.itxinfei.onsite.modules.order.service.AdminCommissionTierService;

/**
 * 运营端阶梯抽佣档位服务实现（08 §5.4 补充）。
 *
 * <p>07 commission_tier_rule 三档 50/45/40（v1.5 替代旧 merchant/{id}/rate——
 * 07 无商户扁平费率列）；调整仅影响后续签约快照（08 §5.30 不可变原则）。
 *
 * @author itxinfei-onsite
 * @since 1.0.0
 */
@Service
public class AdminCommissionTierServiceImpl implements AdminCommissionTierService {

    private final CommissionTierRuleMapper tierMapper;

    public AdminCommissionTierServiceImpl(CommissionTierRuleMapper tierMapper) {
        this.tierMapper = tierMapper;
    }

    @Override
    public CommissionTierResp updateTier(Long id, CommissionTierUpdateReq req) {
        if (id == null) {
            throw new ParamException("档位 ID 必填");
        }
        if (req == null || req.platformRate() == null) {
            throw new ParamException("platformRate 必填");
        }
        BigDecimal rate = req.platformRate();
        // 抽佣比例域 (0,1]（07 platform_rate 语义）
        if (rate.compareTo(BigDecimal.ZERO) <= 0 || rate.compareTo(BigDecimal.ONE) > 0) {
            throw new ParamException("抽佣比例须在 (0,1] 区间");
        }
        CommissionTierRule rule = tierMapper.selectById(id);
        if (rule == null) {
            throw new ParamException("抽佣档位不存在");
        }
        rule.setPlatformRate(rate);
        if (req.status() != null) {
            rule.setStatus(req.status());
        }
        tierMapper.updateById(rule);
        return toResp(rule);
    }

    /** 实体 → 响应（ID/商户 ID/GMV 阈值出参 String，10 §1）。 */
    private CommissionTierResp toResp(CommissionTierRule rule) {
        return new CommissionTierResp(String.valueOf(rule.getId()), rule.getScopeType(),
                rule.getMerchantId() == null ? null : String.valueOf(rule.getMerchantId()),
                rule.getTierMinGmv() == null ? null : String.valueOf(rule.getTierMinGmv()),
                rule.getTierMaxGmv() == null ? null : String.valueOf(rule.getTierMaxGmv()),
                rule.getPlatformRate(), rule.getStatPeriod(), rule.getStatus());
    }
}
