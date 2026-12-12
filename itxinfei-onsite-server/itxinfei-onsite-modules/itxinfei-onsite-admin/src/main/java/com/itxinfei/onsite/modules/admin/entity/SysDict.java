/**
 * 作者：心飞为你飞
 * 主页：https://gitee.com/itxinfei
 * 仓库：https://gitee.com/itxinfei/onsite
 * 描述：数据字典实体（07 §2 sys_dict 表）。
 */
package com.itxinfei.onsite.modules.admin.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;

import lombok.Getter;
import lombok.Setter;

/**
 * 数据字典实体（07 §2 {@code sys_dict} 表）。
 *
 * <p>sys_* 表无 deleted 列，不继承 BasePO（13 §2）；本表亦无时间列。
 *
 * @author itxinfei-onsite
 * @since 1.0.0
 */
@Getter
@Setter
@TableName("sys_dict")
public class SysDict {

    /** 字典 ID（雪花，应用侧生成）。 */
    @TableId(type = IdType.ASSIGN_ID)
    private Long id;

    /** 字典类型（order_status/therapist_level 等）。 */
    private String dictType;

    /** 字典编码。 */
    private String dictCode;

    /** 字典值。 */
    private String dictValue;

    /** 排序。 */
    private Integer sortOrder;

    /** 是否启用：0 否 / 1 是。 */
    private Integer isActive;
}