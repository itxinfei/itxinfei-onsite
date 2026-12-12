/**
 * 作者：心飞为你飞
 * 主页：https://gitee.com/itxinfei
 * 仓库：https://gitee.com/itxinfei/onsite
 * 描述：PIPL 人工审核/数据导出队列实体（07 v1.24 §2.1 audit_queue 表）。
 */
package com.itxinfei.onsite.modules.user.entity;

import java.time.LocalDateTime;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Getter;
import lombok.Setter;

/**
 * PIPL 人工审核/数据导出队列实体（07 v1.24 §2.1 {@code audit_queue} 表）。
 *
 * <p>append-only 审计表（无 deleted 列）；更正权 3 工作日人工审核（19 §7），
 * 数据导出限 7 天/次（19 §7 L293），运营后台审核。归 itxinfei-onsite-user 模块所有。
 *
 * @author itxinfei-onsite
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

    /** 请求类型：1=手机号 / 2=姓名 / 3=其他资料 / 4=数据导出（07 v1.24 · 08 v1.20 data-export）。 */
    private Integer requestType;

    /** 请求内容 JSON（更正：原值/新值，手机号/姓名变更需重新人脸核；导出：scope/format；String 承载，07 v1.24）。 */
    private String requestBody;

    /** 审核/导出状态：更正 0=待审核/1=通过/2=驳回；导出 0=处理中/1=可下载/2=过期（07 v1.24 · 19 §7 L293）。 */
    private Integer status;

    /** 审核运营 ID（关联 sys_user）。 */
    private Long reviewerId;

    /** 审核时间。 */
    private LocalDateTime reviewAt;

    /** SLA 截止（更正：提交后 3 工作日，19 §5.1；导出：链接 24h 过期点，08 §2.9）。 */
    private LocalDateTime slaDeadline;

    /** 创建时间（DATETIME(6)，数据库 DEFAULT 维护）。 */
    private LocalDateTime createdAt;
}