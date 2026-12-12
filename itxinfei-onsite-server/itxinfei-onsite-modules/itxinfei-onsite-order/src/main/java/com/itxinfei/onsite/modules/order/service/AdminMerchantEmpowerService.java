/**
 * 作者：心飞为你飞
 * 主页：https://gitee.com/itxinfei
 * 仓库：https://gitee.com/itxinfei/onsite
 * 描述：运营端商户赋能数据服务（08 §5.29 G19 四组接口，M1 代查）。
 */
package com.itxinfei.onsite.modules.order.service;

import com.itxinfei.onsite.modules.order.dto.BusinessReportResp;
import com.itxinfei.onsite.modules.order.dto.CustomerRetentionResp;
import com.itxinfei.onsite.modules.order.dto.MerchantScheduleConfigResp;
import com.itxinfei.onsite.modules.order.dto.PricingSuggestReq;
import com.itxinfei.onsite.modules.order.dto.PricingSuggestResp;

/**
 * 运营端商户赋能数据服务（08 §5.29 G19：schedule-config / customer-retention /
 * pricing-suggest / business-report）。
 *
 * <p>M1 = 运营后台数据看板代查（08 §5.29 第 7 批冲突⑨裁决：路径/方法以 08 契约为唯一权威，
 * 绩效并入 schedule-config；商户自助视图 = M2）。全部只读聚合，不新增表。
 *
 * @author itxinfei-onsite
 * @since 1.0.0
 */
public interface AdminMerchantEmpowerService {

    /**
     * 商户排班/绩效数据（G19 第 1 组：技师排班出勤率 + 绩效得分 + 准时率 + 投诉率）。
     *
     * @param merchantId 商户 ID
     * @param period     周期 day/week/month（非法值归一为 month）
     * @return 排班/绩效数据
     */
    MerchantScheduleConfigResp scheduleConfig(Long merchantId, String period);

    /**
     * 老客流失预警（G19 第 2 组：30 天未下单老客数 + 90 天流失率 + 流失明细）。
     *
     * @param merchantId 商户 ID
     * @return 流失预警数据
     */
    CustomerRetentionResp customerRetention(Long merchantId);

    /**
     * 定价建议（G19 第 3 组：区域均价 + 自身评分 + 供需比 → 建议定价区间）。
     *
     * @param merchantId 商户 ID
     * @param req        请求（serviceId 可空 = 全部在架项）
     * @return 定价建议
     */
    PricingSuggestResp pricingSuggest(Long merchantId, PricingSuggestReq req);

    /**
     * 商户经营报告（G19 第 4 组：GMV/客单价/投诉率/评分趋势；M1 JSON 数据，PDF 导出 = M2）。
     *
     * @param merchantId 商户 ID
     * @param days       统计窗口天数（可空默认 30，钳制 1-90）
     * @return 经营报告
     */
    BusinessReportResp businessReport(Long merchantId, Integer days);
}
