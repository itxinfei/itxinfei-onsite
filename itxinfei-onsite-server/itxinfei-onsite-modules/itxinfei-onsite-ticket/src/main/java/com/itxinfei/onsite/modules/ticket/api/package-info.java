/**
 * 作者：心飞为你飞
 * 主页：https://gitee.com/itxinfei
 * 仓库：https://gitee.com/itxinfei/onsite
 * 描述：com.itxinfei.onsite.modules.ticket.api 包声明
 */
/**
 * 工单域对外契约包（13 §16.1：api = 接口 + DTO）。
 *
 * <p>{@code @NamedInterface} 声明本包为模块命名接口，供 itxinfei-onsite-safety 等模块经
 * {@code TicketApi} 访问（O-64：sos-alert 自动建 P0 工单）；包内仅放接口与 DTO，
 * 禁止承载实体或实现（O-77）。
 *
 * @author itxinfei-onsite
 * @since 1.0.0
 */
@NamedInterface("TicketApi")
package com.itxinfei.onsite.modules.ticket.api;

import org.springframework.modulith.NamedInterface;
