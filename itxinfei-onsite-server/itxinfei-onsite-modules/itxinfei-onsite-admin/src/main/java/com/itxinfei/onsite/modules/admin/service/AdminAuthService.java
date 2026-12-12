/**
 * 作者：心飞为你飞
 * 主页：https://gitee.com/itxinfei
 * 仓库：https://gitee.com/itxinfei/onsite
 * 描述：运营认证服务（08 §5.1：登录 / 本人资料 / 权限菜单树）。
 */
package com.itxinfei.onsite.modules.admin.service;

import java.util.List;

import com.itxinfei.onsite.modules.admin.dto.AdminLoginReq;
import com.itxinfei.onsite.modules.admin.dto.AdminLoginResp;
import com.itxinfei.onsite.modules.admin.dto.AdminPermissionResp;
import com.itxinfei.onsite.modules.admin.dto.AdminProfileResp;

/**
 * 运营认证服务（08 §5.1：登录 / 本人资料 / 权限菜单树）。
 *
 * @author itxinfei-onsite
 * @since 1.0.0
 */
public interface AdminAuthService {

    /** 账号密码登录（BCrypt 校验，33 §1.1.1）。 */
    AdminLoginResp login(AdminLoginReq req);

    /** 当前登录账号资料。 */
    AdminProfileResp profile();

    /** 当前账号权限菜单树。 */
    List<AdminPermissionResp> permissions();
}