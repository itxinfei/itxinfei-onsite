/**
 * 作者：心飞为你飞
 * 主页：https://gitee.com/itxinfei
 * 仓库：https://gitee.com/itxinfei/onsite
 * 描述：技师契约 DTO（13 §16.1：api = 接口 + DTO）。
 */
package com.itxinfei.onsite.modules.therapist.api.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import lombok.Data;

/**
 * 技师契约 DTO（13 §16.1：api = 接口 + DTO）。
 *
 * <p>{@code TherapistApi} 跨模块载体（order / ticket 等经契约操作技师）；
 * 字段投影自 07 §2 {@code therapist} 表，实体仍归 itxinfei-onsite-therapist 模块内部。
 *
 * @author itxinfei-onsite
 * @since 1.0.0
 */
@Data
public class TherapistDTO {

    /** 技师 ID（雪花）。 */
    private Long id;

    /** 所属商户（企业技师时；个体技师为 null）。 */
    private Long merchantId;

    /** 关联 C 端用户（个体商户时；M1 入驻暂不关联）。 */
    private Long userId;

    /** 技师姓名。 */
    private String name;

    /** 头像 URL。 */
    private String avatar;

    /** 性别：1 男 / 2 女。 */
    private Integer gender;

    /** 出生年份。 */
    private Integer birthYear;

    /** 联系电话（脱敏存储）。 */
    private String mobile;

    /** 个人简介。 */
    private String intro;

    /** 专长标签（逗号分隔）。 */
    private String skill;

    /** 从业年限。 */
    private Integer workYears;

    /** 等级：1 新人 / 2 资深 / 3 专家 / 4 金牌。 */
    private Integer level;

    /** 综合评分（0-5）。 */
    private BigDecimal gradeScore;

    /** 评价数。 */
    private Integer ratingCount;

    /** 累计接单数。 */
    private Integer totalOrders;

    /** 本月接单数。 */
    private Integer monthOrders;

    /** 状态：0 待审核 / 1 上岗 / 2 休息 / 3 下线 / 4 冻结。 */
    private Integer status;

    /** 运行态：0 离线 / 1 在线空闲 / 2 在线服务中 / 3 忙碌。 */
    private Integer onlineStatus;

    /** 服务城市 ID。 */
    private Integer cityId;

    /** 身份证号（M1 明文；M2 AES 加密）。 */
    private String idCardNo;

    /** 服务半径（km）。 */
    private Integer serviceRadius;

    /** 人脸识别认证：0 未 / 1 已。 */
    private Integer authFace;

    /** 健康证认证：0 未 / 1 已。 */
    private Integer authHealth;

    /** 技能证认证：0 未 / 1 已。 */
    private Integer authSkill;

    /** 创建时间。 */
    private LocalDateTime createdAt;

    /** 更新时间。 */
    private LocalDateTime updatedAt;
}
