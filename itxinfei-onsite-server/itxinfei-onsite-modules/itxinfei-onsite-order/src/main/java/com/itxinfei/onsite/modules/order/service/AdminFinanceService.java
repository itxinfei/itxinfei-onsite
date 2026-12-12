/**
 * 作者：心飞为你飞
 * 主页：https://gitee.com/itxinfei
 * 仓库：https://gitee.com/itxinfei/onsite
 * 描述：运营端财务管理服务（08 §5.7：经营看板 / 支付流水 / 分账记录 / 结算单 / 平台收入报表）。
 */
package com.itxinfei.onsite.modules.order.service;

import java.util.List;

import com.itxinfei.onsite.common.web.PageResult;
import com.itxinfei.onsite.modules.order.dto.AdminFinanceDashboardResp;
import com.itxinfei.onsite.modules.order.dto.AdminPaymentResp;
import com.itxinfei.onsite.modules.order.dto.AdminPlatformIncomeResp;
import com.itxinfei.onsite.modules.order.dto.AdminSplitResp;

/**
 * 运营端财务管理服务（08 §5.7：经营看板 / 支付流水 / 分账记录 / 结算单 / 平台收入报表）。
 *
 * <p>数据源严格限定 07 已有表 pay_record / split_record / order / order_refund；
 * 07 全库无独立 settlement 表，结算单按 29 §5 T+1 分账成功视图投影 split_record。
 *
 * @author itxinfei-onsite
 * @since 1.0.0
 */
public interface AdminFinanceService {

    /**
     * 经营看板（40 §124 KPI 中可由本域表直接统计的项）。
     *
     * @return 看板聚合数据
     */
    AdminFinanceDashboardResp dashboard();

    /**
     * 支付流水分页列表。
     *
     * @param payStatus 支付状态（可空=全部，07 §2.6）
     * @param page      页码（从 1 开始）
     * @param pageSize  每页条数
     * @return 分页结果
     */
    PageResult<AdminPaymentResp> payments(Integer payStatus, int page, int pageSize);

    /**
     * 分账记录分页列表。
     *
     * @param isSplitDone 分账子状态（可空=全部，29 §5.1）
     * @param page        页码（从 1 开始）
     * @param pageSize    每页条数
     * @return 分页结果
     */
    PageResult<AdminSplitResp> splits(Integer isSplitDone, int page, int pageSize);

    /**
     * 结算单分页列表（07 无独立 settlement 表；按 29 §5 T+1 分账成功 is_split_done=2 投影）。
     *
     * @param page     页码（从 1 开始）
     * @param pageSize 每页条数
     * @return 分页结果
     */
    PageResult<AdminSplitResp> settlements(int page, int pageSize);

    /**
     * 平台收入报表（按日聚合 split_record 列）。
     *
     * @return 按统计日期倒序的报表行
     */
    List<AdminPlatformIncomeResp> platformIncome();
}
