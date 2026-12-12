/**
 * 作者：心飞为你飞
 * 主页：https://gitee.com/itxinfei
 * 仓库：https://gitee.com/itxinfei/onsite
 * 描述：技师资质预警服务（08 §5.4 B12 expiring/exempt）。
 */
package com.itxinfei.onsite.modules.therapist.service;

import com.itxinfei.onsite.modules.therapist.dto.QualificationExemptReq;
import com.itxinfei.onsite.modules.therapist.dto.QualificationExemptResp;
import com.itxinfei.onsite.modules.therapist.dto.QualificationExpiringResp;

/**
 * 技师资质预警服务（08 §5.4 B12：健康证到期预警队列 + 临时豁免）。
 *
 * <p>M1 口径：预警队列按 audit_status=1 已通过资质扫描（08 前置条件），
 * 五档 30/15/7/3/0 剩余天数；豁免 = Redis 限时标记（最长 7 天、一次性、
 * audit_log 留痕），每日 06:00 扫描（QualificationExpiryJob）豁免期跳过下线。
 * 预警通知推送（notification type=4）= M2 通知中心通道，M1 日志留痕。
 *
 * @author itxinfei-onsite
 * @since 1.0.0
 */
public interface QualificationAlertService {

    /**
     * 资质到期预警队列（08 §5.4 B12：qual_type/技师姓名/城市筛选，剩余天数升序）。
     *
     * @param qualType      资质类型（可空不限：1 健康证 / 2 技能证 / 3 身份证 / 4 培训合格）
     * @param therapistName 技师姓名模糊（可空不限）
     * @param cityId        城市 ID（可空不限）
     * @return 预警队列
     */
    QualificationExpiringResp expiring(Integer qualType, String therapistName, Integer cityId);

    /**
     * 临时豁免技师资质到期下线（08 §5.4 B12：最长 7 天 · 一次性 · audit_log 留痕）。
     *
     * @param req 豁免请求
     * @return 豁免截止时间
     */
    QualificationExemptResp exempt(QualificationExemptReq req);
}
