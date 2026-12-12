/**
 * 作者：心飞为你飞
 * 主页：https://gitee.com/itxinfei
 * 仓库：https://gitee.com/itxinfei/onsite
 * 描述：com.itxinfei.onsite.modules.therapist.api.dto 包声明
 */
/**
 * Therapist 模块对外契约 DTO 子包（13 §16.1：api = 接口 + DTO）。
 *
 * <p>与 {@code com.itxinfei.onsite.modules.therapist.api} 同属命名接口 {@code "TherapistApi"}，
 * 使 DTO 类型对 order / ticket 等模块可见（Modulith 默认仅暴露命名接口包及其下被声明子包，O-77）。
 *
 * @author itxinfei-onsite
 * @since 1.0.0
 */
@NamedInterface("TherapistApi")
package com.itxinfei.onsite.modules.therapist.api.dto;

import org.springframework.modulith.NamedInterface;
