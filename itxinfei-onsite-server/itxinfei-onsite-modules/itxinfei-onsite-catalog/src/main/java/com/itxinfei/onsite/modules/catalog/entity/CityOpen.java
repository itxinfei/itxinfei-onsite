/**
 * 作者：心飞为你飞
 * 主页：https://gitee.com/itxinfei
 * 仓库：https://gitee.com/itxinfei/onsite
 * 描述：城市开通实体（07 §2.12 city_open 表）。
 */
package com.itxinfei.onsite.modules.catalog.entity;

import java.time.LocalDateTime;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Getter;
import lombok.Setter;

/**
 * 城市开通实体（07 §2.12 {@code city_open} 表）。
 *
 * <p>city_id 关联 {@code region.id}（国标行政区划码）；M1 暂归 itxinfei-onsite-catalog
 * 模块承载（城市开通属目录域基础数据），M2 视需要迁移——注释留痕。
 *
 * @author itxinfei-onsite
 * @since 1.0.0
 */
@Getter
@Setter
@TableName("city_open")
public class CityOpen {

    /** 主键 ID（雪花，应用侧生成）。 */
    @TableId(type = IdType.ASSIGN_ID)
    private Long id;

    /** 城市 ID（国标行政区划码，关联 region.id）。 */
    private Integer cityId;

    /** 开通状态：1已开通/0未开通。 */
    private Integer openStatus;

    /** 开通时间。 */
    private LocalDateTime openTime;

    /** 商户数。 */
    private Integer merchantCount;

    /** 技师数。 */
    private Integer therapistCount;

    /** 创建时间（DATETIME(6)，数据库 DEFAULT 维护）。 */
    private LocalDateTime createdAt;
}