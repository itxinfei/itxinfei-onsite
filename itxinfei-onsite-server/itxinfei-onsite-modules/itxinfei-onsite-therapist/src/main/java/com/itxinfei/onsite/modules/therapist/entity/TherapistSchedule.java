/**
 * 作者：心飞为你飞
 * 主页：https://gitee.com/itxinfei
 * 仓库：https://gitee.com/itxinfei/onsite
 * 描述：技师排班实体（07 §2 `therapist_schedule` 表）。
 */
package com.itxinfei.onsite.modules.therapist.entity;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Getter;
import lombok.Setter;

/**
 * 技师排班实体（07 §2 `therapist_schedule` 表）。
 *
 * <p>一行=一个可约时段片段；同技师同日同起始时间唯一（uk_therapist_slot）。
 * 应用层校验同日时段区间相交（11 Week3 时段冲突校验），唯一键兜底防并发重复。
 *
 * @author itxinfei-onsite
 * @since 1.0.0
 */
@Getter
@Setter
@TableName("therapist_schedule")
public class TherapistSchedule {

    /** 排班 ID（雪花，应用侧生成）。 */
    @TableId(type = IdType.ASSIGN_ID)
    private Long id;

    /** 技师 ID。 */
    private Long therapistId;

    /** 排班日期（DATE）。 */
    private LocalDate scheduleDate;

    /** 可约开始时间（TIME）。 */
    private LocalTime timeSlotStart;

    /** 可约结束时间（TIME）。 */
    private LocalTime timeSlotEnd;

    /** 是否可约：1 可约 / 0 不可。 */
    private Integer isAvailable;

    /** 创建时间（DATETIME(6)，数据库 DEFAULT 维护）。 */
    private LocalDateTime createdAt;
}