/**
 * 作者：心飞为你飞
 * 主页：https://gitee.com/itxinfei
 * 仓库：https://gitee.com/itxinfei/onsite
 * 描述：运营端阶梯抽佣档位服务（08 §5.4 commission-tier/{id}）。
 */
package com.itxinfei.onsite.modules.order.service;

import com.itxinfei.onsite.modules.order.dto.CommissionTierResp;
import com.itxinfei.onsite.modules.order.dto.CommissionTierUpdateReq;

/**
 * 运营端阶梯抽佣档位服务（08 §5.4 补充：调整阶梯抽佣档位，07 commission_tier_rule 三档）。
 *
 * <p>调整仅影响后续签约/续签快照（merchant_contract.platform_rate_snapshot，
 * 08 §5.30 快照不可变原则），不改变已生效合同。
 *
 * @author itxinfei-onsite
 * @since 1.0.0
 */
public interface AdminCommissionTierService {

    /**
     * 调整阶梯抽佣档位（08 §5.4：PUT /api/v1/admin/commission-tier/{id}）。
     *
     * @param id  档位 ID
     * @param req 调整请求（platformRate 必填）
     * @return 调整后档位
     */
    CommissionTierResp updateTier(Long id, CommissionTierUpdateReq req);
}
