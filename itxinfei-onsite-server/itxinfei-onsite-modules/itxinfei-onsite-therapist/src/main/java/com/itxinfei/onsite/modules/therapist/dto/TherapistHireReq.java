/**
 * 作者：心飞为你飞
 * 主页：https://gitee.com/itxinfei
 * 仓库：https://gitee.com/itxinfei/onsite
 * 描述：商户招募/绑定技师请求（08 §4.2 POST /api/v1/merchant/therapist/hire）。
 */
package com.itxinfei.onsite.modules.therapist.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;

/**
 * 商户招募/绑定技师请求（08 §4.2 POST /api/v1/merchant/therapist/hire）。
 *
 * <p>按手机号查找技师：已绑定其他商户抛 30004；个体/未绑定则绑定本商户并置待审核(0)；
 * 不存在则新建技师记录。字段按业务最小集（前端 32 §3 招募弹窗仅收集手机号+姓名）。
 *
 * @author itxinfei-onsite
 * @since 1.0.0
 */
@Schema(description = "商户招募/绑定技师请求")
public record TherapistHireReq(

        @Schema(description = "技师手机号", example = "13800138000")
        @NotBlank(message = "手机号不能为空")
        @Pattern(regexp = "^1\\d{10}$", message = "手机号格式不正确")
        String mobile,

        @Schema(description = "技师姓名", example = "张三")
        @NotBlank(message = "姓名不能为空")
        String name
) {
}