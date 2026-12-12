/**
 * 作者：心飞为你飞
 * 主页：https://gitee.com/itxinfei
 * 仓库：https://gitee.com/itxinfei/onsite
 * 描述：服务项目变更审计日志实体（07 §2.4 `service_change_log` 表）。
 */
package com.itxinfei.onsite.modules.catalog.entity;

import java.time.LocalDateTime;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;

import lombok.Getter;
import lombok.Setter;

/**
 * 服务项目变更审计日志实体（07 §2.4 `service_change_log` 表）。
 *
 * <p>服务项目新建/编辑/上下架/删除全程留痕，保留 180 天（合规要求，01 §4.1）。
 * 表无 updated_at 列，不继承 {@code BasePO}。
 *
 * <p>change_type：1 CREATE 新建 / 2 EDIT 编辑 / 3 ON_SALE 上架 / 4 OFF_SALE 下架 / 5 DELETE 删除。
 * operator_role：1 MERCHANT 商户 / 2 ADMIN 管理员 / 3 SYS 系统。
 *
 * @author itxinfei-onsite
 * @since 1.0.0
 */
@Getter
@Setter
@TableName("service_change_log")
public class ServiceChangeLog {

    /** 日志 ID（雪花，应用侧生成）。 */
    @TableId(type = IdType.ASSIGN_ID)
    private Long id;

    /** 关联服务项目 ID。 */
    private Long serviceId;

    /** 变更类型：1 CREATE / 2 EDIT / 3 ON_SALE / 4 OFF_SALE / 5 DELETE。 */
    private Integer changeType;

    /** 操作人（sys=0）。 */
    private Long operatorId;

    /** 操作角色：1 MERCHANT / 2 ADMIN / 3 SYS。 */
    private Integer operatorRole;

    /** 变更前快照（JSON 字符串，新建时为 null）。 */
    private String snapshotBefore;

    /** 变更后快照（JSON 字符串，删除时为 null）。 */
    private String snapshotAfter;

    /** 创建时间（DATETIME(6)，数据库 DEFAULT 维护）。 */
    private LocalDateTime createdAt;
}