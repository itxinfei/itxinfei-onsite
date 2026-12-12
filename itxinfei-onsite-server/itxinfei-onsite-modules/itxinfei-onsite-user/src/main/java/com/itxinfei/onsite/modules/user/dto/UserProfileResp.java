/**
 * 作者：心飞为你飞
 * 主页：https://gitee.com/itxinfei
 * 仓库：https://gitee.com/itxinfei/onsite
 * 描述：个人资料响应（08 §2.9 GET /api/v1/user/profile）。
 */
package com.itxinfei.onsite.modules.user.dto;

import java.time.LocalDateTime;

/**
 * 个人资料响应（08 §2.9 GET /api/v1/user/profile）。
 *
 * <p>ID 转 String（AGENTS §3.8）；mobile 脱敏（13 安全 / 19 数据分级）；
 * idCardNo 等敏感字段不返回。
 *
 * @author itxinfei-onsite
 * @since 1.0.0
 */
public record UserProfileResp(
        String id,
        String mobile,
        String nickname,
        String avatar,
        Integer gender,
        String realName,
        Integer faceVerify,
        Integer registerCityId,
        LocalDateTime firstLoginAt,
        LocalDateTime lastLoginAt
) {
}
