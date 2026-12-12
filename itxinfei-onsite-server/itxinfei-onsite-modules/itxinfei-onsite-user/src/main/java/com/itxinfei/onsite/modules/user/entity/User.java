/**
 * 作者：心飞为你飞
 * 主页：https://gitee.com/itxinfei
 * 仓库：https://gitee.com/itxinfei/onsite
 * 描述：C 端用户实体（07 §2 `user` 表）。
 */
package com.itxinfei.onsite.modules.user.entity;

import java.time.LocalDateTime;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Getter;
import lombok.Setter;

/**
 * C 端用户实体（07 §2 `user` 表）。
 *
 * <p>用户域核心实体，归 itxinfei-onsite-user 模块所有（Spring Modulith 领域边界，13 §16.1）；
 * itxinfei-onsite-auth 等其他模块通过 {@code UserApi} 接口操作，不得直接注入本模块 Mapper。
 *
 * <p>注意：`user` 表无 `deleted` 逻辑删除列，故**不继承 BasePO**，时间列单独映射，
 * 以 `status`（0 禁用 / 1 正常）承载软状态（07 §2 全局约定）。
 * 主键雪花 ID、时间列 DATETIME(6) 由数据库 DEFAULT 维护，应用侧不手写。
 *
 * @author itxinfei-onsite
 * @since 1.0.0
 */
@Getter
@Setter
@TableName("user")
public class User {

    /** 用户 ID（雪花，应用侧生成）。 */
    @TableId(type = IdType.ASSIGN_ID)
    private Long id;

    /** 手机号（唯一键 uk_mobile）。 */
    private String mobile;

    /** 昵称。 */
    private String nickname;

    /** 头像 URL。 */
    private String avatar;

    /** 性别：0 未知 / 1 男 / 2 女。 */
    private Integer gender;

    /** 微信 openid（唯一键 uk_openid）。 */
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

    /**
     * PIPL 授权状态（JSON 列，String 承载，07 v1.24）。
     *
     * <p>格式 {@code {"marketing":1,"profile":1,"location":1}}，1=授予 0=撤回（19 §5.1 三项单独同意）；
     * NULL 视为全部授予（默认态）。撤回时由 consent-revoke 接口标记 + 写 consent_log 审计。
     */
    private String consentStatus;

    /** 注销申请时间（14 天冷静期起点，08 §2.9 account-deactivate；冷静期内登录即恢复置 NULL）。 */
    private LocalDateTime deactivateAt;

    /** 注销状态：0=正常 / 1=冷静期 / 2=已注销（期满清除实名+PII，07 v1.24）。 */
    private Integer cancelStatus;

    /** 首登时间。 */
    private LocalDateTime firstLoginAt;

    /** 最近登录时间。 */
    private LocalDateTime lastLoginAt;

    /** 注册城市 ID。 */
    private Integer registerCityId;

    /** 创建时间（DATETIME(6)，数据库 DEFAULT 维护）。 */
    private LocalDateTime createdAt;

    /** 更新时间（DATETIME(6)，ON UPDATE 维护）。 */
    private LocalDateTime updatedAt;
}
