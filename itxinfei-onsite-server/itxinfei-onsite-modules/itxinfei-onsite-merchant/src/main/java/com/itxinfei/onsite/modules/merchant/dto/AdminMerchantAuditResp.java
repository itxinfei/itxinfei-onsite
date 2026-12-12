/**
 * 作者：心飞为你飞
 * 主页：https://gitee.com/itxinfei
 * 仓库：https://gitee.com/itxinfei/onsite
 * 描述：运营端商户审核队列项（08 §5.2 GET /admin/audit/merchants）。
 */
package com.itxinfei.onsite.modules.merchant.dto;

import java.time.LocalDateTime;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 运营端商户审核队列项（08 §5.2）。
 *
 * <p>聚合商户主表 + 待审资质数量；手机号脱敏，ID 转 String（10 §1）。
 *
 * @author itxinfei-onsite
 * @since 1.0.0
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "运营端商户审核队列项")
public class AdminMerchantAuditResp {

    @Schema(description = "商户 ID（String 出参）")
    private String id;

    @Schema(description = "商户名称")
    private String merchantName;

    @Schema(description = "类型：1 个体 / 2 企业")
    private Integer merchantType;

    @Schema(description = "联系电话（脱敏）")
    private String mobile;

    @Schema(description = "联系人")
    private String contactName;

    @Schema(description = "城市 ID")
    private Integer cityId;

    @Schema(description = "状态：0 待审核 / 1 正常 / 2 冻结")
    private Integer status;

    @Schema(description = "待审核资质数量")
    private Integer pendingQualificationCount;

    @Schema(description = "注册时间")
    private LocalDateTime createdAt;
}
