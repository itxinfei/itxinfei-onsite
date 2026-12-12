/**
 * 作者：心飞为你飞
 * 主页：https://gitee.com/itxinfei
 * 仓库：https://gitee.com/itxinfei/onsite
 * 描述：用户浏览足迹服务（08 §2.9 足迹 list/report/delete）。
 */
package com.itxinfei.onsite.modules.user.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.itxinfei.onsite.modules.user.dto.FootprintReportReq;
import com.itxinfei.onsite.modules.user.dto.FootprintResp;

/**
 * 用户浏览足迹服务（08 §2.9 足迹 list/report/delete）。
 *
 * <p>存储口径：数据库持久（07 v1.23 {@code user_footprint}，O-61 关闭，用户拍板「数据库为主」）；
 * 30 天 TTL 由应用层按 35 #53 {@code user.footprint_retention_days} 在列表查询时过滤，
 * 过期行由定时清理任务物理删除（非 DB 自动过期）。
 *
 * @author itxinfei-onsite
 * @since 1.0.0
 */
public interface UserFootprintService {

    /** 足迹上报（幂等键 userId+type+targetId+date，同日重复上报同一对象不重复建行）。 */
    void report(Long userId, FootprintReportReq req);

    /** 足迹列表（分页 · 30 天 · 支持按类型过滤 project/technician）。 */
    IPage<FootprintResp> list(Long userId, Integer type, long pageNum, long pageSize);

    /** 删除单条足迹（id 属于本人，否则不可删）。 */
    void delete(Long userId, Long id);
}
