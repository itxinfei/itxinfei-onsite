/**
 * 作者：心飞为你飞
 * 主页：https://gitee.com/itxinfei
 * 仓库：https://gitee.com/itxinfei/onsite
 * 描述：技师紧急联系人实体（07 v1.32 §2.14.4 therapist_emergency_contact 表 · O-115 乙案）。
 */
package com.itxinfei.onsite.modules.therapist.entity;

import java.time.LocalDateTime;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Getter;
import lombok.Setter;

/**
 * 技师紧急联系人实体（07 v1.32 §2.14.4 {@code therapist_emergency_contact} 表 · O-115 乙案）。
 *
 * <p>与 C 端 {@code emergency_contact} 同构，归属列由 {@code user_id} 改为 {@code therapist_id}
 * （用户拍板乙案：两端语义隔离、C 端零改动；否决 owner_type 加列 / user_id 混用）。
 * {@code contact_mobile_enc} 一期 AES-256-GCM 环境变量密钥加密（KMS=M2，26 行541），禁止明文；
 * 每技师最多 3 条，默认联系人唯一（uk_therapist_default）。
 *
 * @author itxinfei-onsite
 * @since 1.0.0
 */
@Getter
@Setter
@TableName("therapist_emergency_contact")
public class TherapistEmergencyContact {

    /** 联系人 ID（雪花，应用侧生成）。 */
    @TableId(type = IdType.ASSIGN_ID)
    private Long id;

    /** 所属技师 ID（technician.id，08 §5.28 技师端安全中心）。 */
    private Long therapistId;

    /** 联系人姓名。 */
    private String contactName;

    /** 关系：0其他/1父母/2配偶/3子女/4兄弟姐妹/5朋友（07 §2.14.4）。 */
    private Integer relationship;

    /** 联系人手机号（AES-256-GCM 加密存储，禁止明文）。 */
    private String contactMobileEnc;

    /** 是否默认联系人：0否/1是（每技师最多 1 条）。 */
    private Integer isDefault;

    /** 创建时间（DATETIME(6)，数据库 DEFAULT 维护）。 */
    private LocalDateTime createdAt;

    /** 更新时间（DATETIME(6)，数据库 ON UPDATE 维护）。 */
    private LocalDateTime updatedAt;

    /** 软删标记：0正常/1删除。 */
    private Integer deleted;
}
