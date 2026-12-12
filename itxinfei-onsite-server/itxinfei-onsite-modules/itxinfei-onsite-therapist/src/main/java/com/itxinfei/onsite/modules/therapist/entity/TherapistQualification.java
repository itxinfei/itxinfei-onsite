/**
 * 作者：心飞为你飞
 * 主页：https://gitee.com/itxinfei
 * 仓库：https://gitee.com/itxinfei/onsite
 * 描述：技师资质实体（07 §2 `therapist_qualification` 表）。
 */
package com.itxinfei.onsite.modules.therapist.entity;

import java.time.LocalDate;
import java.time.LocalDateTime;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Getter;
import lombok.Setter;

/**
 * 技师资质实体（07 §2 `therapist_qualification` 表）。
 *
 * <p>入驻时先上传资质拿记录 ID，再随 submit 一并提交（08 §3.2 qualificationIds）。
 * 健康证（qual_type=1）到期预警走 B12 定时扫表（08 §5.4）。
 *
 * @author itxinfei-onsite
 * @since 1.0.0
 */
@Getter
@Setter
@TableName("therapist_qualification")
public class TherapistQualification {

    /** 资质记录 ID（雪花，应用侧生成）。 */
    @TableId(type = IdType.ASSIGN_ID)
    private Long id;

    /** 技师 ID。 */
    private Long therapistId;

    /** 资质类型：1 健康证 / 2 技能等级证 / 3 身份证 / 4 培训合格。 */
    private Integer qualType;

    /** 证书编号。 */
    private String certNo;

    /** 证书图片 URL（M1 接收 URL 字符串，M2 接 MinIO，11 Week3）。 */
    private String certImage;

    /** 有效期起（DATE）。 */
    private LocalDate validFrom;

    /** 有效期止（DATE；B12 到期预警依据）。 */
    private LocalDate validUntil;

    /** 审核状态：0 待审核 / 1 通过 / 2 驳回。 */
    private Integer auditStatus;

    /** 创建时间（DATETIME(6)，数据库 DEFAULT 维护）。 */
    private LocalDateTime createdAt;

    /** 更新时间（DATETIME(6)，ON UPDATE 维护）。 */
    private LocalDateTime updatedAt;
}