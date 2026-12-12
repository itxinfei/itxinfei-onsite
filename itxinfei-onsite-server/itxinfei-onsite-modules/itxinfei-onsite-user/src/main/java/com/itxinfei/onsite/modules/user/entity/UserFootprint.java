/**
 * 作者：心飞为你飞
 * 主页：https://gitee.com/itxinfei
 * 仓库：https://gitee.com/itxinfei/onsite
 * 描述：用户浏览足迹实体（07 v1.23 §2 user_footprint 表）。
 */
package com.itxinfei.onsite.modules.user.entity;

import java.time.LocalDateTime;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Getter;
import lombok.Setter;

/**
 * 用户浏览足迹实体（07 v1.23 §2 {@code user_footprint} 表）。
 *
 * <p>归 itxinfei-onsite-user 模块所有。承载项目/技师两类浏览记录（G4，08 §2.9 足迹契约）：
 * {@code type} 区分浏览对象类型，{@code target_id} 统一承载浏览对象 ID（项目/技师）。
 * 30 天 TTL 由应用层按 35 #53 {@code user.footprint_retention_days} 定时清理（O-61 关闭）。
 *
 * @author itxinfei-onsite
 * @since 1.0.0
 */
@Getter
@Setter
@TableName("user_footprint")
public class UserFootprint {

    /** 足迹 ID（雪花，应用侧生成）。 */
    @TableId(type = IdType.ASSIGN_ID)
    private Long id;

    /** 所属用户 ID。 */
    private Long userId;

    /** 浏览对象类型：1=项目(project) / 2=技师(technician)（07 v1.23，TINYINT 自描述枚举）。 */
    private Integer type;

    /** 浏览对象 ID（type=1 为项目 ID、type=2 为技师 ID，统一承载）。 */
    private Long targetId;

    /** 浏览时长（秒）。 */
    private Integer viewDuration;

    /** 浏览来源：1=搜索 2=运营位 3=分享 4=复购。 */
    private Integer source;

    /** 浏览时间（DATETIME(6)，数据库 DEFAULT 维护）。 */
    private LocalDateTime viewedAt;
}
