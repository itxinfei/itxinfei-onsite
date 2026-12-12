/**
 * 作者：心飞为你飞
 * 主页：https://gitee.com/itxinfei
 * 仓库：https://gitee.com/itxinfei/onsite
 * 描述：技师排班 Mapper。
 */
package com.itxinfei.onsite.modules.therapist.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.itxinfei.onsite.modules.therapist.entity.TherapistSchedule;
import org.apache.ibatis.annotations.Mapper;

/**
 * 技师排班 Mapper。
 *
 * @author itxinfei-onsite
 * @since 1.0.0
 */
@Mapper
public interface TherapistScheduleMapper extends BaseMapper<TherapistSchedule> {
}