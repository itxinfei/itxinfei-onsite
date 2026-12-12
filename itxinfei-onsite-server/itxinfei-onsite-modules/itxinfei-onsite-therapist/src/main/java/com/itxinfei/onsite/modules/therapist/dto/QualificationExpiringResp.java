/**
 * 作者：心飞为你飞
 * 主页：https://gitee.com/itxinfei
 * 仓库：https://gitee.com/itxinfei/onsite
 * 描述：资质到期预警队列响应（08 §5.4 B12 qualification/expiring）。
 */
package com.itxinfei.onsite.modules.therapist.dto;

import java.util.List;

/**
 * 资质到期预警队列响应（08 §5.4 B12：运营后台资质管理页）。
 *
 * <p>预警窗口 M1 口径：有效期至 [今日-7 天, 今日+30 天]（30 天预警窗 +
 * 已过期 7 天处置余量）；排序剩余天数升序（08 契约）。
 *
 * @param total  预警条数
 * @param items  预警明细
 * @author itxinfei-onsite
 * @since 1.0.0
 */
public record QualificationExpiringResp(
        Integer total,
        List<QualificationExpiringItem> items
) {
}
