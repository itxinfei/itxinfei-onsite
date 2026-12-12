/**
 * 作者：心飞为你飞
 * 主页：https://gitee.com/itxinfei
 * 仓库：https://gitee.com/itxinfei/onsite
 * 描述：修改个人资料请求（08 §2.9 PUT /api/v1/user/profile）。
 */
package com.itxinfei.onsite.modules.user.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Size;

/**
 * 修改个人资料请求（08 §2.9 PUT /api/v1/user/profile）。
 *
 * <p>仅允许改昵称/头像/性别；手机号、实名信息不经此接口变更（手机号变更走 PIPL 更正权，08 §2.9）。
 *
 * <p>昵称口径统一 2–20 字符（2026-11-27 第 221 批裁决，原 @Size(max=64) 与原型 c-profile.html
 * 「2–20 个字符」冲突）：{@code user.nickname} 物理列仍为 VARCHAR(64)（07），作为存储余量保留，
 * 业务上限由本约束收口；C 端页面 maxlength=20 与此一致。
 *
 * @author itxinfei-onsite
 * @since 1.0.0
 */
public record ProfileUpdateReq(
        @Size(min = 2, max = 20, message = "昵称长度需 2–20 个字符")
        String nickname,

        @Size(max = 512, message = "头像 URL 长度不能超过 512")
        String avatar,

        @Min(value = 0, message = "性别取值非法")
        @Max(value = 2, message = "性别取值非法")
        Integer gender
) {
}
