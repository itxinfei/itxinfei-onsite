/**
 * 作者：心飞为你飞
 * 主页：https://gitee.com/itxinfei
 * 仓库：https://gitee.com/itxinfei/onsite
 * 描述：操作审计实体（07 §2 audit_log 表）。
 */
package com.itxinfei.onsite.modules.admin.entity;

import java.time.LocalDateTime;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;

import lombok.Getter;
import lombok.Setter;

/**
 * 操作审计实体（07 §2 {@code audit_log} 表）。
 *
 * <p>append-only：仅 created_at，无 updated_at/deleted，不继承 BasePO（13 §2）。
 * request_body 为 JSON 列，实体侧以 String 承载（M1 简化，M2 视需要切 TypeHandler）。
 *
 * @author itxinfei-onsite
 * @since 1.0.0
 */
@Getter
@Setter
@TableName("audit_log")
public class AuditLog {

    /** 审计 ID（雪花，应用侧生成）。 */
    @TableId(type = IdType.ASSIGN_ID)
    private Long id;

    /** 操作者类型：1 运营 / 2 商户 / 3 技师。 */
    private Integer operatorType;

    /** 操作者 ID。 */
    private Long operatorId;

    /** 操作描述。 */
    private String action;

    /** 操作对象类型。 */
    private String targetType;

    /** 操作对象 ID。 */
    private String targetId;

    /** 操作 IP。 */
    private String ip;

    /** User-Agent。 */
    private String userAgent;

    /** 请求体（JSON 列，String 承载）。 */
    private String requestBody;

    /** 创建时间（DATETIME(6)，数据库 DEFAULT 维护）。 */
    private LocalDateTime createdAt;
}