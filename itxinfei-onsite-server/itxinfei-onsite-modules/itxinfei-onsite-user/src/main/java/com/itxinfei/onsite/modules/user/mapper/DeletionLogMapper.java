/**
 * 作者：心飞为你飞
 * 主页：https://gitee.com/itxinfei
 * 仓库：https://gitee.com/itxinfei/onsite
 * 描述：PIPL 删除权审计 Mapper（07 v1.24 §2.1 deletion_log 表）。
 */
package com.itxinfei.onsite.modules.user.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.itxinfei.onsite.modules.user.entity.DeletionLog;
import org.apache.ibatis.annotations.Mapper;

/**
 * PIPL 删除权审计 Mapper（07 v1.24 §2.1 {@code deletion_log} 表）。
 *
 * <p>归 itxinfei-onsite-user 模块所有；append-only 审计表，跨模块不得直接注入。
 *
 * @author itxinfei-onsite
 * @since 1.0.0
 */
@Mapper
public interface DeletionLogMapper extends BaseMapper<DeletionLog> {
}