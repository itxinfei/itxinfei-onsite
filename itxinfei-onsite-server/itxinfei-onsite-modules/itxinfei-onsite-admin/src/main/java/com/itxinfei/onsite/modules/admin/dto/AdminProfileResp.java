/**
 * 作者：心飞为你飞
 * 主页：https://gitee.com/itxinfei
 * 仓库：https://gitee.com/itxinfei/onsite
 * 描述：当前运营账号信息响应（08 §5.1 GET /api/v1/admin/auth/profile）。
 */
package com.itxinfei.onsite.modules.admin.dto;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 当前运营账号信息响应（08 §5.1 GET /api/v1/admin/auth/profile）。
 *
 * <p>本人账号资料（mobile/email 为本人 L2 内部信息，需登录态，33 §1.1）。
 *
 * @author itxinfei-onsite
 * @since 1.0.0
 */
public record AdminProfileResp(
        String userId,
        String username,
        String realName,
        String mobile,
        String email,
        Integer status,
        List<String> roles,
        LocalDateTime lastLoginAt
) {
}