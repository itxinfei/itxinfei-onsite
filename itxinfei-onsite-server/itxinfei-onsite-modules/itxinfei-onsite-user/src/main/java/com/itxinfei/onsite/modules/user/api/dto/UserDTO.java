/**
 * 作者：心飞为你飞
 * 主页：https://gitee.com/itxinfei
 * 仓库：https://gitee.com/itxinfei/onsite
 * 描述：用户契约 DTO（13 §16.1：api = 接口 + DTO）。
 */
package com.itxinfei.onsite.modules.user.api.dto;

import java.time.LocalDateTime;

import lombok.Data;

/**
 * 用户契约 DTO（13 §16.1：api = 接口 + DTO）。
 *
 * <p>{@code UserApi} 跨模块载体，字段投影自 07 §2 {@code user} 表；
 * 仅承载其它模块所需字段，禁止承载实体注解（{@code @TableName} 等）与持久化语义。
 * 实体仍归 itxinfei-onsite-user 模块内部（{@code user.entity.User}）。
 *
 * @author itxinfei-onsite
 * @since 1.0.0
 */
@Data
public class UserDTO {

    /** 用户 ID（雪花）。 */
    private Long id;

    /** 手机号。 */
    private String mobile;

    /** 昵称。 */
    private String nickname;

    /** 头像 URL。 */
    private String avatar;

    /** 性别：0 未知 / 1 男 / 2 女。 */
    private Integer gender;

    /** 微信 openid。 */
    private String wechatOpenid;

    /** 微信 unionid。 */
    private String wechatUnionid;

    /** 实名姓名。 */
    private String realName;

    /** 身份证号（加密存储）。 */
    private String idCardNo;

    /** 人脸核身：0 未 / 1 已。 */
    private Integer faceVerify;

    /** 状态：0 禁用 / 1 正常。 */
    private Integer status;

    /** PIPL 授权状态（JSON 列，07 v1.24）。 */
    private String consentStatus;

    /** 注销申请时间（14 天冷静期起点）。 */
    private LocalDateTime deactivateAt;

    /** 注销状态：0 正常 / 1 冷静期 / 2 已注销。 */
    private Integer cancelStatus;

    /** 首登时间。 */
    private LocalDateTime firstLoginAt;

    /** 最近登录时间。 */
    private LocalDateTime lastLoginAt;

    /** 注册城市 ID。 */
    private Integer registerCityId;

    /** 创建时间。 */
    private LocalDateTime createdAt;

    /** 更新时间。 */
    private LocalDateTime updatedAt;
}
