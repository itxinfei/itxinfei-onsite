/**
 * 作者：心飞为你飞
 * 主页：https://gitee.com/itxinfei
 * 仓库：https://gitee.com/itxinfei/onsite
 * 描述：授权状态响应（08 §2.9 consent-revoke 出参）。
 */
package com.itxinfei.onsite.modules.user.dto;

/**
 * 授权状态响应（08 §2.9 consent-revoke 出参）。
 *
 * <p>反映 {@code user.consent_status} 当前态：1=授予 / 0=撤回（19 §5.1 三项单独同意）。
 *
 * @param marketing 营销推送授权：1=授予 / 0=撤回
 * @param profile   画像分析授权：1=授予 / 0=撤回
 * @param location  位置采集授权：1=授予 / 0=撤回
 * @author itxinfei-onsite
 * @since 1.0.0
 */
public record ConsentStatusResp(

        Integer marketing,

        Integer profile,

        Integer location

) {
}