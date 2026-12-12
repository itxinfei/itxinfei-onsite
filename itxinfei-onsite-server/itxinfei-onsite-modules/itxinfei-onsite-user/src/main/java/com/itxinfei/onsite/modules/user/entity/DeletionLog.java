/**
 * 作者：心飞为你飞
 * 主页：https://gitee.com/itxinfei
 * 仓库：https://gitee.com/itxinfei/onsite
 * 描述：PIPL 删除权审计实体（07 v1.24 §2.1 deletion_log 表）。
 */
package com.itxinfei.onsite.modules.user.entity;

import java.time.LocalDateTime;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Getter;
import lombok.Setter;

/**
 * PIPL 删除权审计实体（07 v1.24 §2.1 {@code deletion_log} 表）。
 *
 * <p>append-only 审计表（无 deleted 列）；30 天软删→物理删（19 §7 删除权），
 * 不影响已进行订单的法律保留。归 itxinfei-onsite-user 模块所有。
 *
 * @author itxinfei-onsite
 * @since 1.0.0
 */
@Getter
@Setter
@TableName("deletion_log")
public class DeletionLog {

    /** 审计 ID（雪花，应用侧生成）。 */
    @TableId(type = IdType.ASSIGN_ID)
    private Long id;

    /** 用户 ID。 */
    private Long userId;

    /** 删除范围：1=浏览记录 / 2=地址 / 3=IM记录（07 v1.24）。 */
    private Integer deleteScope;

    /** 请求幂等 ID。 */
    private String requestId;

    /** 状态：0=处理中 / 1=已软删 / 2=已物理删除（07 v1.24）。 */
    private Integer status;

    /** 软删除时间。 */
    private LocalDateTime softDeletedAt;

    /** 物理删除时间（软删后 30 天，19 §7）。 */
    private LocalDateTime physicalDeleteAt;

    /** 创建时间（DATETIME(6)，数据库 DEFAULT 维护）。 */
    private LocalDateTime createdAt;
}