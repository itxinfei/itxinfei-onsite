/**
 * 作者：心飞为你飞
 * 主页：https://gitee.com/itxinfei
 * 仓库：https://gitee.com/itxinfei/onsite
 * 描述：运营端用户画像出参（08 §5.3 /admin/user/{id}/detail，PII 脱敏）。
 */
package com.itxinfei.onsite.modules.user.dto;

import java.time.LocalDateTime;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 运营端用户画像出参（08 §5.3）。
 *
 * <p>身份证号不回传（仅展示是否实名 + 人脸核身态）；手机号脱敏。
 * 订单数/累计消费等画像统计依赖 OrderApi（O-68 未就绪），M1 暂以 0 占位，
 * 待 order 侧 api 契约就绪后回填（不发明跨域直连）。
 *
 * @author itxinfei-onsite
 * @since 1.0.0
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "运营端用户画像")
public class AdminUserDetailResp {

    @Schema(description = "用户 ID（String 出参）")
    private String id;

    @Schema(description = "手机号（脱敏）")
    private String mobile;

    @Schema(description = "昵称")
    private String nickname;

    @Schema(description = "头像 URL")
    private String avatar;

    @Schema(description = "性别：0 未知 / 1 男 / 2 女")
    private Integer gender;

    @Schema(description = "实名姓名")
    private String realName;

    @Schema(description = "是否实名：0 未 / 1 已（idCardNo 非空）")
    private Integer realNameVerified;

    @Schema(description = "人脸核身：0 未 / 1 已")
    private Integer faceVerify;

    @Schema(description = "状态：0 禁用 / 1 正常")
    private Integer status;

    @Schema(description = "注销状态：0 正常 / 1 冷静期 / 2 已注销")
    private Integer cancelStatus;

    @Schema(description = "注册城市 ID")
    private Integer registerCityId;

    @Schema(description = "首次登录时间")
    private LocalDateTime firstLoginAt;

    @Schema(description = "最近登录时间")
    private LocalDateTime lastLoginAt;

    @Schema(description = "注册时间")
    private LocalDateTime createdAt;

    @Schema(description = "累计订单数（OrderApi 未就绪，暂 0）")
    private Integer orderCount;

    @Schema(description = "累计消费（分，OrderApi 未就绪，暂 0）")
    private Long totalSpent;
}
