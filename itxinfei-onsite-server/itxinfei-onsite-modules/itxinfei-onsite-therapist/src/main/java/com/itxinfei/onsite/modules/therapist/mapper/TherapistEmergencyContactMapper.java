/**
 * 作者：心飞为你飞
 * 主页：https://gitee.com/itxinfei
 * 仓库：https://gitee.com/itxinfei/onsite
 * 描述：技师紧急联系人 Mapper（07 v1.32 §2.14.4 therapist_emergency_contact 表）。
 */
package com.itxinfei.onsite.modules.therapist.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.itxinfei.onsite.modules.therapist.entity.TherapistEmergencyContact;
import org.apache.ibatis.annotations.Mapper;

/**
 * 技师紧急联系人 Mapper（07 v1.32 §2.14.4 {@code therapist_emergency_contact} 表）。
 *
 * <p>归 itxinfei-onsite-therapist 模块所有；仅本模块 Service 注入，跨模块须经
 * {@link com.itxinfei.onsite.modules.therapist.api.TherapistEmergencyContactApi}（AGENTS §6.1）。
 *
 * @author itxinfei-onsite
 * @since 1.0.0
 */
@Mapper
public interface TherapistEmergencyContactMapper extends BaseMapper<TherapistEmergencyContact> {
}
