/**
 * 作者：心飞为你飞
 * 主页：https://gitee.com/itxinfei
 * 仓库：https://gitee.com/itxinfei/onsite
 * 描述：商户资质证照实体（07 §4 `merchant_qualification` 表）。
 */
package com.itxinfei.onsite.modules.merchant.entity;

import java.time.LocalDate;
import java.time.LocalDateTime;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Getter;
import lombok.Setter;

/**
 * 商户资质证照实体（07 §4 `merchant_qualification` 表）。
 *
 * <p>入驻时营业执照(qual_type=1)落本表；审核状态由运营后台维护。
 * 表无 `deleted` 列，不继承 {@code BasePO}。
 *
 * @author itxinfei-onsite
 * @since 1.0.0
 */
@Getter
@Setter
@TableName("merchant_qualification")
public class MerchantQualification {

    /** 资质 ID（雪花，应用侧生成）。 */
    @TableId(type = IdType.ASSIGN_ID)
    private Long id;

    /** 所属商户 ID。 */
    private Long merchantId;

    /** 证照类型：1 营业执照 / 2 消防 / 3 卫生 / 4 法人身份证。 */
    private Integer qualType;

    /** 证书编号。 */
    private String certNo;

    /** 证照图片 URL。 */
    private String certImage;

    /** 生效日期。 */
    private LocalDate validFrom;

    /** 失效日期。 */
    private LocalDate validUntil;

    /** 审核状态：0 待审核 / 1 通过 / 2 驳回。 */
    private Integer auditStatus;

    /** 审核备注。 */
    private String auditRemark;

    /** 创建时间（DATETIME(6)，数据库 DEFAULT 维护）。 */
    private LocalDateTime createdAt;

    /** 更新时间（DATETIME(6)，ON UPDATE 维护）。 */
    private LocalDateTime updatedAt;
}