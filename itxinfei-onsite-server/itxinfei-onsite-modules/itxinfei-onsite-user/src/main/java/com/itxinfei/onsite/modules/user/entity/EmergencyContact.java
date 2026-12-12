/**
 * 作者：心飞为你飞
 * 主页：https://gitee.com/itxinfei
 * 仓库：https://gitee.com/itxinfei/onsite
 * 描述：紧急联系人实体（07 v1.23 §2.14.4 emergency_contact 表）。
 */
package com.itxinfei.onsite.modules.user.entity;

import java.time.LocalDateTime;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Getter;
import lombok.Setter;

/**
 * 紧急联系人实体（07 v1.23 §2.14.4 {@code emergency_contact} 表）。
 *
 * <p>归 itxinfei-onsite-user 模块所有（C 端 08 §5.28 user/safety/* 同构 5 接口；技师端同构归技师域）。
 * {@code contact_mobile_enc} 一期 AES-256-GCM 环境变量密钥加密（KMS=M2，26 行541），
 * 禁止明文；每用户最多 3 条，默认联系人唯一（uk_user_default）。
 *
 * @author itxinfei-onsite
 * @since 1.0.0
 */
@Getter
@Setter
@TableName("emergency_contact")
public class EmergencyContact {

    /** 联系人 ID（雪花，应用侧生成）。 */
    @TableId(type = IdType.ASSIGN_ID)
    private Long id;

    /** 所属用户 ID（登录用户本人，08 §5.28 C 端同构注）。 */
    private Long userId;

    /** 联系人姓名。 */
    private String contactName;

    /** 关系：0其他/1父母/2配偶/3子女/4兄弟姐妹/5朋友（07 行1522）。 */
    private Integer relationship;

    /** 联系人手机号（AES-256-GCM 加密存储，禁止明文）。 */
    private String contactMobileEnc;

    /** 是否默认联系人：0否/1是（每用户最多 1 条）。 */
    private Integer isDefault;

    /** 创建时间（DATETIME(6)，数据库 DEFAULT 维护）。 */
    private LocalDateTime createdAt;

    /** 更新时间（DATETIME(6)，数据库 ON UPDATE 维护）。 */
    private LocalDateTime updatedAt;

    /** 软删标记：0正常/1删除。 */
    private Integer deleted;
}
