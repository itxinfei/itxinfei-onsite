/**
 * 作者：心飞为你飞
 * 主页：https://gitee.com/itxinfei
 * 仓库：https://gitee.com/itxinfei/onsite
 * 描述：个人信息查阅摘要响应（08 §2.9 GET /api/v1/user/privacy/data-summary · 19 §7 查阅权）。
 */
package com.itxinfei.onsite.modules.user.dto;

/**
 * 个人信息查阅摘要响应（08 §2.9 {@code GET /api/v1/user/privacy/data-summary} · 19 §7 查阅权）。
 *
 * <p>返回用户持有的全部个人信息摘要（实名+手机+地址数+订单数+浏览记录数+IM 会话数），
 * 可查阅副本、非批量导出（19 §7 L292）；实名/手机按 C 端脱敏惯例返回（30 §9.7）。
 *
 * @param realName        实名（脱敏，如「张*明」，30 §9.7 惯例）
 * @param mobile          手机号（脱敏，如「138****1234」）
 * @param addressCount    地址簿条数（user_address 计数）
 * @param orderCount      订单数（全状态，OrderStatsPort.countByUserId）
 * @param footprintCount  浏览记录数（user_footprint 计数）
 * @param imSessionCount  IM 会话数（M1 无 IM 模块恒 0，M2 IM 接入后补）
 * @author itxinfei-onsite
 * @since 1.0.0
 */
public record DataSummaryResp(

        String realName,

        String mobile,

        long addressCount,

        long orderCount,

        long footprintCount,

        long imSessionCount

) {
}