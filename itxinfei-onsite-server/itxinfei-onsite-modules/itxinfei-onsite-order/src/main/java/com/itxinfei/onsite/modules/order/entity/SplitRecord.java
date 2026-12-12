/**
 * 作者：心飞为你飞
 * 主页：https://gitee.com/itxinfei
 * 仓库：https://gitee.com/itxinfei/onsite
 * 描述：单笔订单分账记录实体（07 §2.5 split_record 表）。
 */
package com.itxinfei.onsite.modules.order.entity;

import java.time.LocalDateTime;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;

import lombok.Getter;
import lombok.Setter;

/**
 * 单笔订单分账记录实体（07 §2.5 {@code split_record} 表）。
 *
 * <p>金额一律 BIGINT 分制；platform_rate 为实际抽佣率整数快照（50/45/40）；
 * is_split_done 承载分账子状态机（29 §5.1）；request_json/response_json 为 JSON 列，
 * 实体侧以 String 承载（M1 简化）。
 *
 * @author itxinfei-onsite
 * @since 1.0.0
 */
@Getter
@Setter
@TableName("split_record")
public class SplitRecord {

    /** 记录 ID（雪花，应用侧生成）。 */
    @TableId(type = IdType.ASSIGN_ID)
    private Long id;

    /** 订单编号。 */
    private String orderNo;

    /** 订单实付（分）。 */
    private Long paidAmount;

    /** 服务费（分，佣金基数）。 */
    private Long serviceAmount;

    /** 平台所得（分）。 */
    private Long platformAmount;

    /** 实际抽佣率快照（整数%，50/45/40）。 */
    private Integer platformRate;

    /** 商户所得（分，企业商户场景；个体商户恒 0）。 */
    private Long merchantAmount;

    /** 技师所得（分）。 */
    private Long therapistAmount;

    /** 出行费（100% 归技师，不计佣金基数）。 */
    private Long travelFeeShare;

    /** 平台券补贴（分）。 */
    private Long couponSubsidyPlatform;

    /** 分账通道（WECHAT_PAY/PLAN_A/AGENCY）。 */
    private String channelCode;

    /** 通道侧分账/解冻流水号。 */
    private String channelTxnId;

    /** 通道侧收款账户。 */
    private String channelAccountId;

    /** 命中的规则版本（佣金快照依据）。 */
    private Long tierVersion;

    /** 分账子状态机：0 PENDING / 1 PROCESSING / 2 SUCCESS / 3 FAILED / 4 MANUAL / 5 WRITEOFF / 6-8 回退态。 */
    private Integer isSplitDone;

    /** 实际分账完成时间。 */
    private LocalDateTime settleTime;

    /** 人工处理人（MANUAL/WRITEOFF 时）。 */
    private Long operatorId;

    /** 通道请求报文（审计）。 */
    private String requestJson;

    /** 通道响应报文（审计）。 */
    private String responseJson;

    /** 触发方 IP（审计）。 */
    private String clientIp;

    /** 链路追踪 ID（审计）。 */
    private String traceId;

    /** 创建时间（DATETIME(6)，数据库 DEFAULT 维护）。 */
    private LocalDateTime createdAt;

    /** 更新时间（DATETIME(6)，ON UPDATE 维护）。 */
    private LocalDateTime updatedAt;
}
