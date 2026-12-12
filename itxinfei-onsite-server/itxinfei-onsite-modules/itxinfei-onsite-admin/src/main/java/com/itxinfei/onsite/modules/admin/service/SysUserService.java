/**
 * 作者：心飞为你飞
 * 主页：https://gitee.com/itxinfei
 * 仓库：https://gitee.com/itxinfei/onsite
 * 描述：运营账号管理服务（08 §5.11 /sys/user/list、/sys/user/create）。
 */
package com.itxinfei.onsite.modules.admin.service;

import com.itxinfei.onsite.common.web.PageResult;
import com.itxinfei.onsite.modules.admin.dto.SysUserCreateReq;
import com.itxinfei.onsite.modules.admin.dto.SysUserListResp;

/**
 * 运营账号管理服务（08 §5.11 /sys/user/list、/sys/user/create）。
 *
 * @author itxinfei-onsite
 * @since 1.0.0
 */
public interface SysUserService {

    /** 运营账号分页列表（keyword 模糊匹配账号/姓名/手机号，status 精确）。 */
    PageResult<SysUserListResp> list(String keyword, Integer status, int page, int pageSize);

    /** 创建运营账号（BCrypt 摘要＋角色绑定），返回新账号 ID。 */
    String create(SysUserCreateReq req, String ip, String userAgent);
}