/**
 * 作者：心飞为你飞
 * 主页：https://gitee.com/itxinfei
 * 仓库：https://gitee.com/itxinfei/onsite
 * 描述：技师服务项目关联实体（07 §2 `therapist_service` 表）。
 */
package com.itxinfei.onsite.modules.therapist.entity;

import java.time.LocalDateTime;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Getter;
import lombok.Setter;

/**
 * 技师服务项目关联实体（07 §2 `therapist_service` 表）。
 *
 * <p>技师-项目多对多绑定；custom_price 非空时覆盖项目默认价（分）。
 * 同技师同项目唯一（uk_therapist_service）。
 *
 * @author itxinfei-onsite
 * @since 1.0.0
 */
@Getter
@Setter
@TableName("therapist_service")
public class TherapistService {

    /** 关联 ID（雪花，应用侧生成）。 */
    @TableId(type = IdType.ASSIGN_ID)
    private Long id;

    /** 技师 ID。 */
    private Long therapistId;

    /** 服务项目 ID（catalog 模块 service 表）。 */
    private Long serviceId;

    /** 技师自定义价（分；null=用项目默认价）。 */
    private Long customPrice;

    /** 是否在技师页面展示：1 展示 / 0 隐藏。 */
    private Integer isVisible;

    /** 创建时间（DATETIME(6)，数据库 DEFAULT 维护）。 */
    private LocalDateTime createdAt;
}