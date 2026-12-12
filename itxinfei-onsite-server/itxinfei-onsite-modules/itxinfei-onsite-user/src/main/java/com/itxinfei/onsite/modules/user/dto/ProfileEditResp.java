/**
 * 作者：心飞为你飞
 * 主页：https://gitee.com/itxinfei
 * 仓库：https://gitee.com/itxinfei/onsite
 * 描述：个人资料更正请求响应（08 §2.9 profile-edit-request 出参）。
 */
package com.itxinfei.onsite.modules.user.dto;

import java.time.LocalDateTime;

/**
 * 个人资料更正请求响应（08 §2.9 profile-edit-request 出参）。
 *
 * @param requestId   审核请求 ID（雪花，String 传输 10 §2）
 * @param slaDeadline SLA 截止时间（3 工作日，19 §5.1）
 * @author itxinfei-onsite
 * @since 1.0.0
 */
public record ProfileEditResp(

        String requestId,

        LocalDateTime slaDeadline

) {
}