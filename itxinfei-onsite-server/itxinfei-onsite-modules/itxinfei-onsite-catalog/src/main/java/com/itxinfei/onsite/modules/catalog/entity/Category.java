/**
 * 作者：心飞为你飞
 * 主页：https://gitee.com/itxinfei
 * 仓库：https://gitee.com/itxinfei/onsite
 * 描述：服务类目实体（07 §2 `category` 表）。
 */
package com.itxinfei.onsite.modules.catalog.entity;

import java.time.LocalDateTime;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;

import lombok.Getter;
import lombok.Setter;

/**
 * 服务类目实体（07 §2 `category` 表）。
 *
 * <p>两级树（parent_id=0 为一级），种子数据见 V1_1__seed_base.sql（5 条一级类目）。
 * 表无 deleted/version 列，不继承 {@code BasePO}。
 *
 * @author itxinfei-onsite
 * @since 1.0.0
 */
@Getter
@Setter
@TableName("category")
public class Category {

    /** 类目 ID（雪花，应用侧生成）。 */
    @TableId(type = IdType.ASSIGN_ID)
    private Long id;

    /** 父类目（0=一级）。 */
    private Long parentId;

    /** 类目名。 */
    private String name;

    /** 图标 URL。 */
    private String icon;

    /** 排序权重（升序）。 */
    private Integer sortOrder;

    /** 是否启用：1 启用 / 0 停用。 */
    private Integer isActive;

    /** 创建时间（DATETIME(6)，数据库 DEFAULT 维护）。 */
    private LocalDateTime createdAt;
}