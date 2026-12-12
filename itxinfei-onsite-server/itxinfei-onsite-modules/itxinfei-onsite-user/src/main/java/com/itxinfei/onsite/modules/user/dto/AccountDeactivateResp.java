/**
 * 作者：心飞为你飞
 * 主页：https://gitee.com/itxinfei
 * 仓库：https://gitee.com/itxinfei/onsite
 * 描述：账户注销权响应（08 §2.9 POST /api/v1/user/privacy/account-deactivate · 19 §7 注销权）。
 */
package com.itxinfei.onsite.modules.user.dto;

import java.time.LocalDateTime;

/**
 * 账户注销权响应（08 §2.9 {@code POST /api/v1/user/privacy/account-deactivate} · 19 §7 注销权）。
 *
 * <p>校验无进行中订单/无售后/无余额后进入 14 天冷静期（期内登录即恢复），
 * 期满后 30 天内完成全量物理删除或匿名化（个保法 §47）；写 {@code user.deactivate_at}/
 * {@code cancel_status}（19 §7 L297 · 07 v1.24）。
 *
 * @param cancelStatus      注销状态：1=冷静期（07 user.cancel_status）
 * @param deactivateAt      冷静期起点（user.deactivate_at， DATETIME(6)）
 * @param coolingDeadline   冷静期截止（起点 +14 天，19 §7/30 §9.7.4；期满 30 天物理删除）
 * @author itxinfei-onsite
 * @since 1.0.0
 */
public record AccountDeactivateResp(

        Integer cancelStatus,

        LocalDateTime deactivateAt,

        LocalDateTime coolingDeadline

) {
}