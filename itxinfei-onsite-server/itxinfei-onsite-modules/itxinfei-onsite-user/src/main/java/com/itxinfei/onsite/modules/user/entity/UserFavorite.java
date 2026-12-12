/**
 * 作者：心飞为你飞
 * 主页：https://gitee.com/itxinfei
 * 仓库：https://gitee.com/itxinfei/onsite
 * 描述：技师收藏实体（07 §2 user_favorite 表）。
 */
package com.itxinfei.onsite.modules.user.entity;

import java.time.LocalDateTime;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Getter;
import lombok.Setter;

/**
 * 技师收藏实体（07 §2 {@code user_favorite} 表）。
 *
 * <p>归 itxinfei-onsite-user 模块所有。{@code uk_user_therapist(user_id, therapist_id)} 保证
 * 每用户对同一技师最多一条收藏，toggle 收藏/取消以该唯一键判定，取消走物理删除
 * （表无取消态/逻辑删除列，07 §2）。
 *
 * @author itxinfei-onsite
 * @since 1.0.0
 */
@Getter
@Setter
@TableName("user_favorite")
public class UserFavorite {

    /** 收藏 ID（雪花，应用侧生成）。 */
    @TableId(type = IdType.ASSIGN_ID)
    private Long id;

    /** 所属用户 ID。 */
    private Long userId;

    /** 被收藏技师 ID。 */
    private Long therapistId;

    /** 收藏时间（DATETIME(6)，数据库 DEFAULT 维护）。 */
    private LocalDateTime createdAt;
}
