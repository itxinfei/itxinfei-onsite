/**
 * 作者：心飞为你飞
 * 主页：https://gitee.com/itxinfei
 * 仓库：https://gitee.com/itxinfei/onsite
 * 描述：技师入驻提交响应（08 §3.2）。
 */
package com.itxinfei.onsite.modules.therapist.dto;

/**
 * 技师入驻提交响应（08 §3.2）。
 *
 * @param therapistId 技师 ID（雪花 ID 序列化为 String，10 §1 口径）
 * @param status      入驻状态：0 待审核
 *
 * @author itxinfei-onsite
 * @since 1.0.0
 */
public record OnboardingSubmitResp(
        String therapistId,
        Integer status
) {
}