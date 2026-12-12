/**
 * 作者：心飞为你飞
 * 主页：https://gitee.com/itxinfei
 * 仓库：https://gitee.com/itxinfei/onsite
 * 描述：商户子账号响应（08 §4.7 GET /api/v1/merchant/staff）。
 */
package com.itxinfei.onsite.modules.merchant.dto;

import java.time.LocalDateTime;

/**
 * 商户子账号响应（08 §4.7 GET /api/v1/merchant/staff）。
 *
 * @param id         子账号 ID（转 String）
 * @param name       姓名
 * @param mobile     手机号（脱敏：138****1234）
 * @param role       角色：1 店长 / 2 前台 / 3 财务
 * @param status     状态：0 禁用 / 1 正常
 * @param lastLoginAt 最近登录时间
 *
 * @author itxinfei-onsite
 * @since 1.0.0
 */
public record StaffResp(
        String id,
        String name,
        String mobile,
        Integer role,
        Integer status,
        LocalDateTime lastLoginAt
) {
}