/**
 * 作者：心飞为你飞
 * 主页：https://gitee.com/itxinfei
 * 仓库：https://gitee.com/itxinfei/onsite
 * 描述：商户实体（07 §4 `merchant` 表）。
 */
package com.itxinfei.onsite.modules.merchant.entity;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Getter;
import lombok.Setter;

/**
 * 商户实体（07 §4 `merchant` 表）。
 *
 * <p>商户域核心实体，归 itxinfei-onsite-merchant 模块所有。表无 `deleted` 列，不继承 {@code BasePO}，
 * 以 `status`（0 待审核 / 1 正常 / 2 冻结）承载软状态；时间列 DATETIME(6) 由数据库维护。
 *
 * <p>v1.2：已删除 commission_rate 扁平费率列——抽佣唯一真源为 commission_tier_rule 阶梯表
 * （05 §1.3；商户级覆盖走规则表 scope_type=2）。
 *
 * @author itxinfei-onsite
 * @since 1.0.0
 */
@Getter
@Setter
@TableName("merchant")
public class Merchant {

    /** 商户 ID（雪花，应用侧生成）。 */
    @TableId(type = IdType.ASSIGN_ID)
    private Long id;

    /** 商户名称（企业商户填营业执照名称）。 */
    private String merchantName;

    /** 类型：1 个体（技师自营）/ 2 企业（门店机构）。 */
    private Integer merchantType;

    /** 关联 C 端账号（个体商户时；M1 注册暂不关联，M2 补）。 */
    private Long userId;

    /** 关联技师（个体商户时）。 */
    private Long therapistId;

    /** 商户 logo URL。 */
    private String logo;

    /** 联系电话。 */
    private String mobile;

    /** 联系人。 */
    private String contactName;

    /** 省份。 */
    private String province;

    /** 所在城市 ID（关联 city_open/region）。 */
    private Integer cityId;

    /** 城市名冗余（展示用）。 */
    private String cityName;

    /** 区县。 */
    private String district;

    /** 门店地址。 */
    private String address;

    /** 经度（DECIMAL(10,6)）。 */
    private BigDecimal longitude;

    /** 纬度（DECIMAL(10,6)）。 */
    private BigDecimal latitude;

    /** 商户简介。 */
    private String intro;

    /** 营业时间（如 09:00-23:00）。 */
    private String businessHours;

    /** 综合评分（DECIMAL(3,2)）。 */
    private BigDecimal avgRating;

    /** 法人身份证号（AES 加密；企业商户必填；M1 明文，M2 接密钥中心改造）。 */
    private String legalIdCardNo;

    /** 状态：0 待审核 / 1 正常 / 2 冻结。 */
    private Integer status;

    /** 审核备注。 */
    private String auditRemark;

    /** 入驻时间。 */
    private LocalDateTime joinedAt;

    /** 创建时间（DATETIME(6)，数据库 DEFAULT 维护）。 */
    private LocalDateTime createdAt;

    /** 更新时间（DATETIME(6)，ON UPDATE 维护）。 */
    private LocalDateTime updatedAt;
}