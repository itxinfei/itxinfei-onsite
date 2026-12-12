/**
 * 作者：心飞为你飞
 * 主页：https://gitee.com/itxinfei
 * 仓库：https://gitee.com/itxinfei/onsite
 * 描述：服务项目契约 DTO（13 §16.1：api = 接口 + DTO）。
 */
package com.itxinfei.onsite.modules.catalog.api.dto;

import java.time.LocalDateTime;

import lombok.Data;

/**
 * 服务项目契约 DTO（13 §16.1：api = 接口 + DTO）。
 *
 * <p>{@code CatalogApi} 跨模块载体（order 模块下单校验、C 端目录展示）；
 * 字段投影自 07 §2 {@code service} 表，实体仍归 itxinfei-onsite-catalog 模块内部。
 *
 * @author itxinfei-onsite
 * @since 1.0.0
 */
@Data
public class ServiceItemDTO {

    /** 项目 ID（雪花）。 */
    private Long id;

    /** 所属类目 ID。 */
    private Integer categoryId;

    /** 服务城市（0=全国）。 */
    private Integer cityId;

    /** 发布商户（平台发布为 null；归属模式见 {@link #merchantMode}）。 */
    private Long merchantId;

    /** 归属模式：1 PLATFORM 平台自营（无归属商户）/ 2 MERCHANT 商户自营。 */
    private Integer merchantMode;

    /** 项目名。 */
    private String name;

    /** 服务说明。 */
    private String description;

    /** 封面图 URL。 */
    private String coverImage;

    /** 详情图集（JSON 数组字符串）。 */
    private String images;

    /** 时长（分钟）。 */
    private Integer durationMin;

    /** 价格（分）。 */
    private Long price;

    /** 原价（分，划线价；可空）。 */
    private Long originalPrice;

    /** 出行费类型：0 免 / 1 按距离 / 2 固定。 */
    private Integer travelFeeType;

    /** 出行费规则（JSON 字符串）。 */
    private String travelFeeRule;

    /** 标签（逗号分隔）。 */
    private String tags;

    /** 状态：0 删除 / 1 上架 / 2 下架。 */
    private Integer status;

    /** 创建时间。 */
    private LocalDateTime createdAt;

    /** 更新时间。 */
    private LocalDateTime updatedAt;
}
