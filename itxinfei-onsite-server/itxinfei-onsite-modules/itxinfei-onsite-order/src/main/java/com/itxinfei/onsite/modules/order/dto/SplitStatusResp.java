/**
 * 作者：心飞为你飞
 * 主页：https://gitee.com/itxinfei
 * 仓库：https://gitee.com/itxinfei/onsite
 * 描述：分账进度查询响应（08 §5.12 admin/order/{orderNo}/split-status）。
 */
package com.itxinfei.onsite.modules.order.dto;

import java.time.LocalDateTime;

/**
 * 分账进度查询响应（08 §5.12 split-status：含 SplitChannel 返回的 channelSerialNo）。
 *
 * <p>金额字段单位均为分、String 出参（10 §1）；订单未进入分账域（无 split_record）时
 * 分账相关字段为 null，status 反映订单当前状态。
 *
 * @param orderNo              订单编号
 * @param status               订单状态值
 * @param isSplitDone          分账子机：0 待分账 / 2 成功 / 3 失败(退避) / 4 人工（29 §5.1）
 * @param channelCode          通道编码（M1=MOCK）
 * @param channelSerialNo      通道流水号（channelTxnId）
 * @param paidAmount           实付金额（分）
 * @param splitAmount          分账金额（分，佣金基数=服务费+加项+加钟，不含出行费，29 §4.1）
 * @param platformCommission   平台佣金（分，向下取整余数归技师）
 * @param platformRate         抽佣比例（%，快照值，规则变更不回溯）
 * @param merchantAmount       商户分成（分；M1=0，企业商户分账 M2）
 * @param therapistAmount      技师分成（分）
 * @param travelFeeShare       出行费分成（分，100% 归技师，29 §4.1）
 * @param couponSubsidyPlatform 平台券补贴（分；M1=0，券 M3）
 * @param settleTime           分账完成时间
 * @param failureReason        失败原因（isSplitDone=3/4 时；M1 Mock 通道恒 null）
 * @author itxinfei-onsite
 * @since 1.0.0
 */
public record SplitStatusResp(
        String orderNo,
        Integer status,
        Integer isSplitDone,
        String channelCode,
        String channelSerialNo,
        String paidAmount,
        String splitAmount,
        String platformCommission,
        Integer platformRate,
        String merchantAmount,
        String therapistAmount,
        String travelFeeShare,
        String couponSubsidyPlatform,
        LocalDateTime settleTime,
        String failureReason
) {
}
