/**
 * 作者：心飞为你飞
 * 主页：https://gitee.com/itxinfei
 * 仓库：https://gitee.com/itxinfei/onsite
 * 描述：运营端用户管理服务（08 §5.3）。
 */
package com.itxinfei.onsite.modules.user.service;

import com.itxinfei.onsite.common.web.PageResult;
import com.itxinfei.onsite.modules.user.dto.AdminUserDetailResp;
import com.itxinfei.onsite.modules.user.dto.AdminUserListResp;

/**
 * 运营端用户管理服务（08 §5.3）。
 *
 * <p>归 itxinfei-onsite-user 模块所有，Controller 就近放本模块，直接注入 UserMapper，
 * 不经 UserApi（本模块内部操作，不违反 AGENTS §6.1 跨模块边界）。
 *
 * @author itxinfei-onsite
 * @since 1.0.0
 */
public interface AdminUserService {

    /** 用户列表（keyword 模糊手机号/昵称/实名，status 精确，分页）。 */
    PageResult<AdminUserListResp> list(String keyword, Integer status, int page, int pageSize);

    /** 用户画像（PII 脱敏；不存在抛 ParamException）。 */
    AdminUserDetailResp detail(Long id);

    /** 冻结/解冻用户（status 0 禁用 / 1 正常；不存在抛 ParamException）。 */
    void changeStatus(Long id, Integer status);
}
