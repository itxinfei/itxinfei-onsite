/**
 * 作者：心飞为你飞
 * 主页：https://gitee.com/itxinfei
 * 仓库：https://gitee.com/itxinfei/onsite
 * 描述：技师修改资料入参（08 §3.8 PUT /api/v1/therapist/profile）。
 */
package com.itxinfei.onsite.modules.therapist.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Size;

/**
 * 技师修改资料入参（08 §3.8 PUT /api/v1/therapist/profile）。
 *
 * <p>仅开放可自维护字段（服务半径、简介、专长标签）；
 * 姓名/身份证/认证状态等敏感字段走入驻审核流程，不在此修改。
 *
 * @author itxinfei-onsite
 * @since 1.0.0
 */
public record TherapistProfileUpdateReq(
        /** 个人简介（≤500 字）。 */
        @Size(max = 500, message = "简介不能超过 500 字") String intro,
        /** 服务半径（km，1-50）。 */
        @Min(value = 1, message = "服务半径最小 1 km")
        @Max(value = 50, message = "服务半径最大 50 km") Integer serviceRadius,
        /** 专长标签（逗号分隔，≤200 字符）。 */
        @Size(max = 200, message = "专长标签不能超过 200 字符") String skill
) {
}