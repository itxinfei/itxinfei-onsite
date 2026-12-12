/**
 * 作者：心飞为你飞
 * 主页：https://gitee.com/itxinfei
 * 仓库：https://gitee.com/itxinfei/onsite
 * 描述：客服工单实体（07 §2.14 `ticket` 表）。
 */
package com.itxinfei.onsite.modules.ticket.entity;

import java.time.LocalDateTime;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;

import lombok.Getter;
import lombok.Setter;

/**
 * 客服工单实体（07 §2.14 `ticket` 表）。
 *
 * <p>六态机 90-95（{@link com.itxinfei.onsite.modules.ticket.enums.TicketStatus}），
 * 独立于主订单状态机；attachments 为 JSON 列，实体侧以 String 承载（M1 简化）。
 *
 * <p>ticket_type：1=投诉 2=退款 3=咨询 4=建议 5=紧急 6=其他；
 * priority：0=P0 1=P1 2=P2 3=P3；
 * source：1=C端IM 2=技师端 3=商户端 4=400电话 5=微信客服 6=社交媒体 7=系统；
 * resolution_type：1=退款 2=赔付 3=道歉 4=解释 5=处罚 6=无需 7=撤诉。
 *
 * @author itxinfei-onsite
 * @since 1.0.0
 */
@Getter
@Setter
@TableName("ticket")
public class Ticket {

    /** 工单 ID（雪花）。 */
    @TableId(type = IdType.ASSIGN_ID)
    private Long id;

    /** 工单编号（TK+yymmdd+seq，唯一）。 */
    private String ticketNo;

    /** 工单类型：1=投诉 2=退款 3=咨询 4=建议 5=紧急 6=其他。 */
    private Integer ticketType;

    /** 优先级：0=P0 1=P1 2=P2 3=P3。 */
    private Integer priority;

    /** 来源：1=C端IM 2=技师端 3=商户端 4=400电话 5=微信客服 6=社交媒体 7=系统。 */
    private Integer source;

    /** 状态：90-95 六态机。 */
    private Integer status;

    /** 投诉用户 ID。 */
    private Long userId;

    /** 关联订单 ID。 */
    private Long orderId;

    /** 关联技师 ID。 */
    private Long technicianId;

    /** 关联商户 ID。 */
    private Long merchantId;

    /** 标题。 */
    private String title;

    /** 描述。 */
    private String description;

    /** 附件（JSON 数组，M1 以 String 承载）。 */
    private String attachments;

    /** 当前处理人 ID。 */
    private Long assignedAgentId;

    /** 所属技能组 ID。 */
    private Long assignedGroupId;

    /** 合并来源工单 ID。 */
    private Long mergedFromTicketId;

    /** 首次响应 SLA 截止时间。 */
    private LocalDateTime slaFirstResponseAt;

    /** 解决 SLA 截止时间。 */
    private LocalDateTime slaResolveAt;

    /** 首次响应时间。 */
    private LocalDateTime firstResponseAt;

    /** 解决时间。 */
    private LocalDateTime resolvedAt;

    /** 裁决结果类型：1=退款 2=赔付 3=道歉 4=解释 5=处罚 6=无需 7=撤诉。 */
    private Integer resolutionType;

    /** 退款金额（分）。 */
    private Long refundAmount;

    /** 赔付金额（分）。 */
    private Long compensationAmount;

    /** 裁决备注。 */
    private String resolutionNote;

    /** 关闭人 ID。 */
    private Long closedBy;

    /** 关闭时间。 */
    private LocalDateTime closedAt;

    /** 满意度评价（1-5 星）。 */
    private Integer satisfactionRating;

    /** 数据范围（城市 ID）。 */
    private Long cityId;

    /** 创建时间。 */
    private LocalDateTime createdAt;

    /** 更新时间。 */
    private LocalDateTime updatedAt;

    /** 逻辑删除：0=正常 1=已删除。 */
    private Integer deleted;
}