/**
 * 作者：心飞为你飞
 * 主页：https://gitee.com/itxinfei
 * 仓库：https://gitee.com/itxinfei/onsite
 * 描述：运营账号列表项（08 §5.11 GET /api/v1/admin/sys/user/list）。
 */
package com.itxinfei.onsite.modules.admin.dto;

import java.time.LocalDateTime;
import java.util.List;

import com.fasterxml.jackson.annotation.JsonFormat;

/**
 * 运营账号列表项（08 §5.11 GET /api/v1/admin/sys/user/list）。
 *
 * <p>ID 出参序列化为 String（10 §2）；mobile/email 为 L2 内部信息，仅运营登录态可见（19 §6）。
 *
 * @author itxinfei-onsite
 * @since 1.0.0
 */
public record SysUserListResp(
        String id,
        String username,
        String realName,
        String mobile,
        String email,
        Integer status,
        List<String> roles,
        @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss") LocalDateTime lastLoginAt,
        @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss") LocalDateTime createdAt
) {
}