/**
 * 作者：心飞为你飞
 * 主页：https://gitee.com/itxinfei
 * 仓库：https://gitee.com/itxinfei/onsite
 * 描述：PIPL 撤回同意审计实体（07 v1.24 §2.1 consent_log 表）。
 */
package com.itxinfei.onsite.modules.user.entity;

import java.time.LocalDateTime;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Getter;
import lombok.Setter;

/**
 * PIPL 撤回同意审计实体（07 v1.24 §2.1 {@code consent_log} 表）。
 *
 * <p>append-only 审计表（无 deleted 列）；撤回时同步标记 {@code user.consent_status}（19 §5.1）。
 * 归 itxinfei-onsite-user 模块所有。
 *
 * @author itxinfei-onsite
 * @since 1.0.0
 */
@Getter
@Setter
@TableName("consent_log")
public class ConsentLog {

    /** 审计 ID（雪花，应用侧生成）。 */
    @TableId(type = IdType.ASSIGN_ID)
    private Long id;

    /** 用户 ID。 */
    private Long userId;

    /** 授权类型：1=营销推送 / 2=画像分析 / 3=位置采集（07 v1.24）。 */
    private Integer consentType;

    /** 动作：1=授予 / 2=撤回（07 v1.24）。 */
    private Integer action;

    /** 操作 IP。 */
    private String ip;

    /** 创建时间（DATETIME(6)，数据库 DEFAULT 维护）。 */
    private LocalDateTime createdAt;
}