/**
 * 作者：心飞为你飞
 * 主页：https://gitee.com/itxinfei
 * 仓库：https://gitee.com/itxinfei/onsite
 * 描述：行政区划实体（07 §2.12 region 表）。
 */
package com.itxinfei.onsite.modules.catalog.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Getter;
import lombok.Setter;

/**
 * 行政区划实体（07 §2.12 {@code region} 表）。
 *
 * <p>id=国标行政区划码；首页已开通城市列表（08 §2.2 cities）经本表取城市名。
 * M1 暂归 itxinfei-onsite-catalog 模块承载——注释留痕。
 *
 * @author itxinfei-onsite
 * @since 1.0.0
 */
@Getter
@Setter
@TableName("region")
public class Region {

    /** 国标行政区划码（主键）。 */
    @TableId(type = IdType.INPUT)
    private Integer id;

    /** 父级 ID（0=顶级）。 */
    private Integer parentId;

    /** 区划名称。 */
    private String name;

    /** 层级：1省/2市/3区县。 */
    private Integer level;

    /** 邮编。 */
    private String postalCode;

    /** 启用标记：1启用/0停用。 */
    private Integer isActive;
}