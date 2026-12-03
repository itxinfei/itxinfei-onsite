/**
 * 作者：心飞为你飞
 * 主页：https://gitee.com/itxinfei
 * 仓库：https://gitee.com/itxinfei/xfdj
 * 描述：技师服务项目关联 Mapper。
 */
package com.itxinfei.xfdj.modules.therapist.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.itxinfei.xfdj.modules.therapist.entity.TherapistService;
import org.apache.ibatis.annotations.Mapper;

/**
 * 技师服务项目关联 Mapper。
 *
 * @author xfdj
 * @since 1.0.0
 */
@Mapper
public interface TherapistServiceMapper extends BaseMapper<TherapistService> {
}