/**
 * 作者：心飞为你飞
 * 主页：https://gitee.com/itxinfei
 * 仓库：https://gitee.com/itxinfei/onsite
 * 描述：技师我的资料出参（08 §3.8 GET /api/v1/therapist/profile）。
 */
package com.itxinfei.onsite.modules.therapist.dto;

import java.math.BigDecimal;
import java.util.List;

/**
 * 技师我的资料出参（08 §3.8 GET /api/v1/therapist/profile）。
 *
 * <p>PIPL 露出最小化（19 §3）：不含 id_card_no / user_id；
 * mobile 库内已脱敏存储（07 §2.4），直接出参。
 *
 * @author itxinfei-onsite
 * @since 1.0.0
 */
public record TherapistProfileResp(
        /** 技师 ID。 */
        String id,
        /** 姓名。 */
        String name,
        /** 头像 URL。 */
        String avatar,
        /** 性别：1 男 / 2 女。 */
        Integer gender,
        /** 出生年份。 */
        Integer birthYear,
        /** 联系电话（库内已脱敏）。 */
        String mobile,
        /** 个人简介。 */
        String intro,
        /** 专长标签列表（逗号拆分）。 */
        List<String> skill,
        /** 从业年限。 */
        Integer workYears,
        /** 等级：1 新人 / 2 资深 / 3 专家 / 4 金牌。 */
        Integer level,
        /** 服务城市 ID。 */
        Integer cityId,
        /** 服务半径（km）。 */
        Integer serviceRadius,
        /** 人脸认证：0 未 / 1 已。 */
        Integer authFace,
        /** 健康证认证：0 未 / 1 已。 */
        Integer authHealth,
        /** 技能证认证：0 未 / 1 已。 */
        Integer authSkill,
        /** 运行态：0 离线 / 1 空闲 / 2 服务中 / 3 忙碌。 */
        Integer onlineStatus,
        /** 状态：0 待审核 / 1 上岗 / 2 休息 / 3 下线 / 4 冻结。 */
        Integer status,
        /** 综合评分。 */
        BigDecimal gradeScore,
        /** 评价数。 */
        Integer ratingCount,
        /** 累计接单数。 */
        Integer totalOrders,
        /** 本月接单数。 */
        Integer monthOrders
) {
}