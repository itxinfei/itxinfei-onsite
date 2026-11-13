package com.xinfei.xfdj.modules.user.entity;

import java.time.LocalDateTime;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Getter;
import lombok.Setter;

/**
 * PIPL 更正权人工审核队列实体（07 v1.24 §2.1 {@code audit_queue} 表）。
 *
 * <p>append-only 审计表（无 deleted 列）；3 工作日人工审核（19 §7 更正权），
 * 运营后台审核。归 xfdj-user 模块所有。
 *
 * @author xfdj
 * @since 1.0.0
 */
@Getter
@Setter
@TableName("audit_queue")
public class AuditQueue {

    /** 审核 ID（雪花，应用侧生成）。 */
    @TableId(type = IdType.ASSIGN_ID)
    private Long id;

    /** 用户 ID。 */
    private Long userId;

    /** 更正类型：1=手机号 / 2=姓名 / 3=其他资料（07 v1.24）。 */
    private Integer requestType;

    /** 更正请求内容 JSON（原值/新值；String 承载，07 v1.24）。 */
    private String requestBody;

    /** 审核状态：0=待审核 / 1=通过 / 2=驳回（07 v1.24）。 */
    private Integer status;

    /** 审核运营 ID（关联 sys_user）。 */
    private Long reviewerId;

    /** 审核时间。 */
    private LocalDateTime reviewAt;

    /** SLA 截止（提交后 3 工作日，19 §5.1）。 */
    private LocalDateTime slaDeadline;

    /** 创建时间（DATETIME(6)，数据库 DEFAULT 维护）。 */
    private LocalDateTime createdAt;
}