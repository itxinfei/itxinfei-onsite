/**
 * 作者：心飞为你飞
 * 主页：https://gitee.com/itxinfei
 * 仓库：https://gitee.com/itxinfei/onsite
 * 描述：删除权响应（08 §2.9 delete-data 出参）。
 */
package com.itxinfei.onsite.modules.user.dto;

import java.util.List;

/**
 * 删除权响应（08 §2.9 delete-data 出参）。
 *
 * <p>已执行的删除范围 + 审计请求 ID；不影响已进行订单的法律保留（19 §7）。
 *
 * @param requestId     审计请求 ID（雪花，String 传输 10 §2）
 * @param deletedScopes 已删除范围列表：1=浏览记录 / 2=地址 / 3=IM记录（07 v1.24）
 * @author itxinfei-onsite
 * @since 1.0.0
 */
public record DeleteDataResp(

        String requestId,

        List<Integer> deletedScopes

) {
}