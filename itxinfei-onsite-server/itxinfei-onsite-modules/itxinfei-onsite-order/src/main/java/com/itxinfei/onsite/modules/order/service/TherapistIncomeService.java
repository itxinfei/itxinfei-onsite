/**
 * 作者：心飞为你飞
 * 主页：https://gitee.com/itxinfei
 * 仓库：https://gitee.com/itxinfei/onsite
 * 描述：技师收入领域服务（08 §3.7）。
 */
package com.itxinfei.onsite.modules.order.service;

import com.itxinfei.onsite.common.web.PageResult;
import com.itxinfei.onsite.modules.order.dto.IncomeEntryResp;
import com.itxinfei.onsite.modules.order.dto.IncomeSummaryResp;

/**
 * 技师收入领域服务（08 §3.7）。
 *
 * <p>放 itxinfei-onsite-order 模块：收入数据源为 order 表。无提现接口——
 * 平台不自建钱包/提现（05 §1.3），技师资金由微信侧 T+1 自动结算至绑定银行卡，
 * 收入页为只读流水展示。
 *
 * @author itxinfei-onsite
 * @since 1.0.0
 */
public interface TherapistIncomeService {

    /**
     * 收入概览（本月/累计/待结算，08 §3.7）。
     *
     * @param therapistId 技师 ID
     * @return 收入概览
     */
    IncomeSummaryResp getSummary(Long therapistId);

    /**
     * 收支明细流水（分页，08 §3.7）。
     *
     * @param therapistId 技师 ID
     * @param page        页码（1 起）
     * @param pageSize    每页条数
     * @return 分页流水列表
     */
    PageResult<IncomeEntryResp> getEntries(Long therapistId, int page, int pageSize);
}