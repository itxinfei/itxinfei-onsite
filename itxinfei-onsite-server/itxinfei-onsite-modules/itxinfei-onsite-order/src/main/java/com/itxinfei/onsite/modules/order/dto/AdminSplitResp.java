/**
 * 作者：心飞为你飞
 * 主页：https://gitee.com/itxinfei
 * 仓库：https://gitee.com/itxinfei/onsite
 * 描述：运营端分账记录响应（08 §5.7 GET /api/v1/admin/finance/splits、/settlements）。
 */
package com.itxinfei.onsite.modules.order.dto;

import java.time.LocalDateTime;

import com.fasterxml.jackson.annotation.JsonFormat;

/**
 * 运营端分账记录响应（08 §5.7 GET /api/v1/admin/finance/splits、/settlements）。
 *
 * <p>字段投影自 07 §2.5 `split_record` 表列；金额分制出参 String、Long ID 出参 String（10 §1/§2）。
 * settlements 接口复用本视图（07 全库无独立 settlement 表，按 29 §5 T+1 分账成功口径）。
 *
 * @param id               记录 ID
 * @param orderNo          订单编号
 * @param paidAmount       订单实付（分，String）
 * @param serviceAmount    服务费/佣金基数（分，String）
 * @param platformAmount   平台所得（分，String）
 * @param platformRate     实际抽佣率快照（整数%）
 * @param merchantAmount   商户所得（分，String）
 * @param therapistAmount  技师所得（分，String）
 * @param travelFeeShare   出行费（分，String）
 * @param channelCode      分账通道
 * @param isSplitDone      分账子状态机（29 §5.1）
 * @param settleTime       实际分账完成时间
 * @param createdAt        创建时间
 * @author itxinfei-onsite
 * @since 1.0.0
 */
public record AdminSplitResp(

        String id,

        String orderNo,

        String paidAmount,

        String serviceAmount,

        String platformAmount,

        Integer platformRate,

        String merchantAmount,

        String therapistAmount,

        String travelFeeShare,

        String channelCode,

        Integer isSplitDone,

        @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss") LocalDateTime settleTime,

        @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss") LocalDateTime createdAt
) {
}
