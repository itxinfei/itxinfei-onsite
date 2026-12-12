/**
 * 作者：心飞为你飞
 * 主页：https://gitee.com/itxinfei
 * 仓库：https://gitee.com/itxinfei/onsite
 * 描述：营销活动实体（07 §2.8 marketing_activity 表）。
 */
package com.itxinfei.onsite.modules.catalog.entity;

import java.time.LocalDateTime;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Getter;
import lombok.Setter;

/**
 * 营销活动实体（07 §2.8 {@code marketing_activity} 表）。
 *
 * <p>M1 暂归 itxinfei-onsite-catalog 模块承载（无独立营销模块，36 §3.1 Banner 数据源
 * = marketing_activity(type=banner)）；M2 视需要拆分 itxinfei-onsite-marketing——注释留痕。
 * rule_json 实体侧以 String 承载（M1 简化，同 ServiceItem 惯例）。
 *
 * @author itxinfei-onsite
 * @since 1.0.0
 */
@Getter
@Setter
@TableName("marketing_activity")
public class MarketingActivity {

    /** 活动 ID（雪花，应用侧生成）。 */
    @TableId(type = IdType.ASSIGN_ID)
    private Long id;

    /** 活动名称。 */
    private String name;

    /** 活动类型：1秒杀/2直降/3邀请有礼/4新人礼包/5拼团（07 §2.8）。 */
    private Integer type;

    /** Banner 图 URL（首页轮播图数据源，36 §3.1）。 */
    private String banner;

    /** 活动规则 JSON（含 link_url 跳转配置，36 §2.2）。 */
    private String ruleJson;

    /** 开始时间。 */
    private LocalDateTime startTime;

    /** 结束时间。 */
    private LocalDateTime endTime;

    /** 状态：0待生效/1进行中/2已结束/3暂停。 */
    private Integer status;

    /** 创建时间（DATETIME(6)，数据库 DEFAULT 维护）。 */
    private LocalDateTime createdAt;

    /** 更新时间（DATETIME(6)，ON UPDATE 维护）。 */
    private LocalDateTime updatedAt;
}