/**
 * 作者：心飞为你飞
 * 主页：https://gitee.com/itxinfei
 * 仓库：https://gitee.com/itxinfei/onsite
 * 描述：运营端技师审核队列项（08 §5.2 GET /admin/audit/therapists）。
 */
package com.itxinfei.onsite.modules.therapist.dto;

import java.time.LocalDateTime;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 运营端技师审核队列项（08 §5.2）。
 *
 * <p>聚合技师主表 + 待审资质数量；手机号脱敏，ID 转 String（10 §1）。
 *
 * @author itxinfei-onsite
 * @since 1.0.0
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "运营端技师审核队列项")
public class AdminTherapistAuditResp {

    @Schema(description = "技师 ID（String 出参）")
    private String id;

    @Schema(description = "技师姓名")
    private String name;

    @Schema(description = "性别：1 男 / 2 女")
    private Integer gender;

    @Schema(description = "联系电话（脱敏）")
    private String mobile;

    @Schema(description = "等级：1 新人 / 2 资深 / 3 专家 / 4 金牌")
    private Integer level;

    @Schema(description = "所属商户 ID")
    private Long merchantId;

    @Schema(description = "状态：0 待审核 / 1 上岗 / 2 休息 / 3 下线 / 4 冻结")
    private Integer status;

    @Schema(description = "待审核资质数量")
    private Integer pendingQualificationCount;

    @Schema(description = "注册时间")
    private LocalDateTime createdAt;
}
