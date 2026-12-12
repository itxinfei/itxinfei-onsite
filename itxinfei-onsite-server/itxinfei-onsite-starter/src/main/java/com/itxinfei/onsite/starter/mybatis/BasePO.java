/**
 * 作者：心飞为你飞
 * 主页：https://gitee.com/itxinfei
 * 仓库：https://gitee.com/itxinfei/onsite
 * 描述：持久化对象基类（07 §2 全局建表约定）：雪花主键 + 微秒时间列 + 逻辑删除。
 */
package com.itxinfei.onsite.starter.mybatis;

import java.time.LocalDateTime;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableLogic;
import lombok.Getter;
import lombok.Setter;

/**
 * 持久化对象基类（07 §2 全局建表约定）：雪花主键 + 微秒时间列 + 逻辑删除。
 * 时间列由数据库 DEFAULT CURRENT_TIMESTAMP(6) / ON UPDATE 维护，应用侧不手写。
 *
 * @author itxinfei-onsite
 * @since 1.0.0
 */
@Getter
@Setter
public abstract class BasePO {

    /** 主键：应用侧雪花 ID（07 约定，禁用数据库自增）。 */
    @TableId(type = IdType.ASSIGN_ID)
    private Long id;

    /** 创建时间（Asia/Shanghai 本地时间，DATETIME(6)）。 */
    private LocalDateTime createdAt;

    /** 更新时间（DATETIME(6)，ON UPDATE CURRENT_TIMESTAMP(6)）。 */
    private LocalDateTime updatedAt;

    /** 逻辑删除：0=未删除，1=已删除（07 全局约定 5，@TableLogic）。 */
    @TableLogic
    private Integer deleted;
}
