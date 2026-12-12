/**
 * 作者：心飞为你飞
 * 主页：https://gitee.com/itxinfei
 * 仓库：https://gitee.com/itxinfei/onsite
 * 描述：商户合同快照实体（07 §2B merchant_contract 表  08 §5.30 B11）。
 */
package com.itxinfei.onsite.modules.merchant.entity;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.annotation.Version;
import lombok.Data;

/**
 * 商户合同快照实体（07 §2B merchant_contract 表，08 §5.30 B11）。
 *
 * <p>快照不可变原则：status=1（已生效）后任何条款修改走续签流程
 * （新合同号 + contract_version+1），原快照保留不可变更（08 §5.30）。
 * PII 列（party_b_id_card / party_b_phone）AES-256 密文 + SHA-256 索引（07 §3 加密规范），
 * 明文不落库；雪花 ID 应用侧生成（MP 全局 ASSIGN_ID，07 §2）。
 *
 * @author itxinfei-onsite
 * @since 1.0.0
 */
@Data
@TableName("merchant_contract")
public class MerchantContract {

    /** 雪花 ID（应用侧生成，MP ASSIGN_ID）。 */
    private Long id;

    /** 商户 ID。 */
    private Long merchantId;

    /** 合同编号（XF-CT-YYYYMMDD-NNN，平台自动生成，08 §5.30）。 */
    private String contractNo;

    /** 合同版本号（重签递增，uk_merchant_version）。 */
    private Integer contractVersion;

    /** 甲方名称（平台运营主体）。 */
    private String partyAName;

    /** 乙方名称（商户全称，同营业执照/身份证）。 */
    private String partyBName;

    /** 乙方法人身份证密文（AES-256 VARBINARY；M1 未采集为 null）。 */
    private byte[] partyBIdCard;

    /** 身份证 SHA-256 索引（64 位 hex，三要素核验用）。 */
    private String partyBIdCardHash;

    /** 乙方手机密文（AES-256 VARBINARY）。 */
    private byte[] partyBPhone;

    /** 手机号 SHA-256 索引（64 位 hex）。 */
    private String partyBPhoneHash;

    /** 乙方人脸照片 URL（活体检测，MSS CDN；M1 为 null）。 */
    private String partyBPhotoUrl;

    /** 平台抽佣比例快照（签约时固化，单位% 小数，抽佣唯一真源=commission_tier_rule）。 */
    private BigDecimal platformRateSnapshot;

    /** 出行费承担方（0=商户承担 / 1=用户承担 / 2=平台补贴）。 */
    private Integer travelFeeBearer;

    /** 券补贴承担方（0=平台承担 / 1=商户承担 / 2=按品类分摊）。 */
    private Integer couponSubsidyBearer;

    /** 平台补贴承担方（0=平台承担 / 1=商户承担）。 */
    private Integer platformSubsidyBearer;

    /** 接单半径（KM，默认 5.0）。 */
    private BigDecimal radiusKm;

    /** 合同生效时间。 */
    private LocalDateTime contractStartAt;

    /** 合同到期时间（首次签约=入驻通过日+1年）。 */
    private LocalDateTime contractEndAt;

    /** 电子签章文件 URL（MSS CDN；M1 Mock 通道 mock-mss:// 前缀）。 */
    private String signatureUrl;

    /** 电子签章完成时间。 */
    private LocalDateTime signatureTime;

    /** 签章操作人（商户 OWNER 姓名或签章流水号）。 */
    private String signedBy;

    /** 状态：0=草稿 1=已签约(生效中) 2=待续签 3=已到期 4=已解约。 */
    private Integer status;

    /** 解约原因（仅 status=4 时填写）。 */
    private String terminationReason;

    private LocalDateTime createdAt;

    private LocalDateTime updatedAt;

    /** 乐观锁（07 §5）。 */
    @Version
    private Integer version;

    /** 软删（MP 全局 logic-delete-field=deleted）。 */
    private Integer deleted;
}
