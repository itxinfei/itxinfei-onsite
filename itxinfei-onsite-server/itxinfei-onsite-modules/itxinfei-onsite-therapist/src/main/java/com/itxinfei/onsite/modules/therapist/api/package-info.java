/**
 * 作者：心飞为你飞
 * 主页：https://gitee.com/itxinfei
 * 仓库：https://gitee.com/itxinfei/onsite
 * 描述：com.itxinfei.onsite.modules.therapist.api 包声明
 */
/**
 * Therapist 模块对外契约包（13 §16.1：api = 接口 + DTO）。
 *
 * <p>{@code @NamedInterface} 声明本包为模块命名接口，供 order / ticket 等模块
 * 经 {@code TherapistApi} 与 {@code NearbyTherapistDTO} 访问；包内仅放接口与 DTO，
 * 禁止承载实体或实现（O-77）。
 *
 * @author itxinfei-onsite
 * @since 1.0.0
 */
@NamedInterface("TherapistApi")
package com.itxinfei.onsite.modules.therapist.api;

import org.springframework.modulith.NamedInterface;
