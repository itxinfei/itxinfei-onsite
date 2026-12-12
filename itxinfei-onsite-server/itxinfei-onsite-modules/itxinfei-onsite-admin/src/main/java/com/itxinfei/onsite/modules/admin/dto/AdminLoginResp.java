/**
 * 作者：心飞为你飞
 * 主页：https://gitee.com/itxinfei
 * 仓库：https://gitee.com/itxinfei/onsite
 * 描述：运营账号登录响应（08 §5.1 / §2.1 出参结构）。
 */
package com.itxinfei.onsite.modules.admin.dto;

import java.util.List;

/**
 * 运营账号登录响应（08 §5.1 / §2.1 出参结构）。
 *
 * @param token     Sa-Token 值（type=admin 账号体系）
 * @param expiresIn token 剩余有效秒数（getTokenTimeout() 动态回填，禁硬编码，O-38①）
 * @param userId    管理员 ID（雪花，出参序列化为 String，10 §2）
 * @param username  登录账号
 * @param realName  姓名
 * @param roles     角色编码列表（SUPER_ADMIN/FINANCE/CS）
 * @author itxinfei-onsite
 * @since 1.0.0
 */
public record AdminLoginResp(
        String token,
        Long expiresIn,
        String userId,
        String username,
        String realName,
        List<String> roles
) {
}