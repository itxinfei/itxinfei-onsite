/**
 * 作者：心飞为你飞
 * 主页：https://gitee.com/itxinfei
 * 仓库：https://gitee.com/itxinfei/onsite
 * 描述：运营端用户列表出参（08 §5.3 /admin/user/list，PII 脱敏）。
 */
package com.itxinfei.onsite.modules.user.dto;

import java.time.LocalDateTime;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 运营端用户列表出参（08 §5.3）。
 *
 * <p>手机号脱敏（中间 4 位星号，13 安全负面清单 + 19 数据分级）；
 * ID 出参转 String（10 §1 前端精度安全）；金额/时间按全局约定。
 *
 * @author itxinfei-onsite
 * @since 1.0.0
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "运营端用户列表项")
public class AdminUserListResp {

    @Schema(description = "用户 ID（String 出参）")
    private String id;

    @Schema(description = "手机号（脱敏）")
    private String mobile;

    @Schema(description = "昵称")
    private String nickname;

    @Schema(description = "实名姓名")
    private String realName;

    @Schema(description = "性别：0 未知 / 1 男 / 2 女")
    private Integer gender;

    @Schema(description = "人脸核身：0 未 / 1 已")
    private Integer faceVerify;

    @Schema(description = "状态：0 禁用 / 1 正常")
    private Integer status;

    @Schema(description = "注销状态：0 正常 / 1 冷静期 / 2 已注销")
    private Integer cancelStatus;

    @Schema(description = "注册城市 ID")
    private Integer registerCityId;

    @Schema(description = "最近登录时间")
    private LocalDateTime lastLoginAt;

    @Schema(description = "注册时间")
    private LocalDateTime createdAt;
}
