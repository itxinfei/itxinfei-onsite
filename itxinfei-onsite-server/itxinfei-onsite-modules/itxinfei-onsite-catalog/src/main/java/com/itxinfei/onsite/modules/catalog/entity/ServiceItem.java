/**
 * 作者：心飞为你飞
 * 主页：https://gitee.com/itxinfei
 * 仓库：https://gitee.com/itxinfei/onsite
 * 描述：服务项目实体（07 §2 `service` 表）。
 */
package com.itxinfei.onsite.modules.catalog.entity;

import java.time.LocalDateTime;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;

import lombok.Getter;
import lombok.Setter;

/**
 * 服务项目实体（07 §2 `service` 表）。
 *
 * <p>类名取 ServiceItem 以区别业务层 Service 接口。表名 {@code service} 为 MySQL 保留字，
 * MyBatis-Plus 自动反引号包裹（全局配置已开启）。images/travel_fee_rule 为 JSON 列，
 * 实体侧以 String 承载（M1 简化，M2 视需要切 TypeHandler）。
 *
 * <p>status 语义：0 删除（软删）/ 1 上架 / 2 下架。下架仅影响新单，
 * 进行中订单原价保护（11 Week3）；变更全程落 service_change_log（保留 180 天）。
 *
 * @author itxinfei-onsite
 * @since 1.0.0
 */
@Getter
@Setter
@TableName("service")
public class ServiceItem {

    /** 项目 ID（雪花，应用侧生成）。 */
    @TableId(type = IdType.ASSIGN_ID)
    private Long id;

    /** 所属类目 ID。 */
    private Integer categoryId;

    /** 服务城市（0=全国）。 */
    private Integer cityId;

    /** 发布商户（平台发布为 null）。 */
    private Long merchantId;

    /** 归属模式（07 service.merchant_mode，22§9.2 TINYINT 枚举）：1 PLATFORM 平台自营 / 2 MERCHANT 商户自营。 */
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

    /** 创建时间（DATETIME(6)，数据库 DEFAULT 维护）。 */
    private LocalDateTime createdAt;

    /** 更新时间（DATETIME(6)，ON UPDATE 维护）。 */
    private LocalDateTime updatedAt;
}