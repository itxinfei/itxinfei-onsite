/**
 * 作者：心飞为你飞
 * 主页：https://gitee.com/itxinfei
 * 仓库：https://gitee.com/itxinfei/onsite
 * 描述：虚拟号绑定记录实体（07 序号 44 `privacy_number_bind` 表）。
 */
package com.itxinfei.onsite.modules.order.entity;

import java.time.LocalDateTime;

import com.baomidou.mybatisplus.annotation.TableName;

import lombok.Getter;
import lombok.Setter;

/**
 * 虚拟号绑定记录实体（07 序号 44 `privacy_number_bind` 表，隐私号 AXB）。
 *
 * <p>uk_order_bind(order_id, bind_type)：一单一绑定类型一条记录，重复拨打幂等刷新。
 * bind_type：1 用户-技师 / 2 用户-商户；status：0 待绑定 / 1 生效 / 2 已解绑 / 3 失败。
 * 真实号码加密存储（AES-256-GCM，M1 环境变量密钥，M2 接 KMS，26 §8）。
 *
 * @author itxinfei-onsite
 * @since 1.0.0
 */
@Getter
@Setter
@TableName("privacy_number_bind")
public class PrivacyNumberBind {

    /** 绑定记录 ID（雪花，MP ASSIGN_ID 应用侧生成）。 */
    private Long id;

    /** 关联订单 ID。 */
    private Long orderId;

    /** 绑定类型：1 用户-技师 / 2 用户-商户。 */
    private Integer bindType;

    /** 运营商虚拟号（X 号码）；M1 Mock 生成。 */
    private String axbNo;

    /** 用户真实号（加密存储）。 */
    private String userRealNo;

    /** 技师/商户真实号（加密存储）。 */
    private String targetRealNo;

    /** 隐私号服务商：1 阿里云隐私保护 / 2 腾讯云。 */
    private Integer provider;

    /** 厂商绑定关系 ID；M1 Mock 前缀 MOCK-。 */
    private String subSid;

    /** 状态：0 待绑定 / 1 生效 / 2 已解绑 / 3 失败。 */
    private Integer status;

    /** 失效时间（订单完成+N小时自动解绑；M1 Mock 固定 24h）。 */
    private LocalDateTime expireAt;

    /** 创建时间。 */
    private LocalDateTime createdAt;

    /** 更新时间。 */
    private LocalDateTime updatedAt;
}
