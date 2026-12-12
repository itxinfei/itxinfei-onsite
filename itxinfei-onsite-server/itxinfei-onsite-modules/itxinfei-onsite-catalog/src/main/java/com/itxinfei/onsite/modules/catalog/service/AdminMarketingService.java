/**
 * 作者：心飞为你飞
 * 主页：https://gitee.com/itxinfei
 * 仓库：https://gitee.com/itxinfei/onsite
 * 描述：运营端营销管理服务（08 §5.8：优惠券模板 CRUD + 营销活动 CRUD/启停）。
 */
package com.itxinfei.onsite.modules.catalog.service;

import com.itxinfei.onsite.common.web.PageResult;
import com.itxinfei.onsite.modules.catalog.dto.ActivityOnlineReq;
import com.itxinfei.onsite.modules.catalog.dto.ActivityReq;
import com.itxinfei.onsite.modules.catalog.dto.ActivityResp;
import com.itxinfei.onsite.modules.catalog.dto.CouponTemplateReq;
import com.itxinfei.onsite.modules.catalog.dto.CouponTemplateResp;

/**
 * 运营端营销管理服务（08 §5.8：优惠券模板 CRUD + 营销活动 CRUD/启停）。
 *
 * <p>仅操作 itxinfei-onsite-catalog 本域表 coupon_template / marketing_activity（AGENTS §6.1），
 * 复用既有 MarketingActivity 实体与 Mapper（36 §3.1 Banner 数据源）。
 *
 * @author itxinfei-onsite
 * @since 1.0.0
 */
public interface AdminMarketingService {

    /**
     * 创建优惠券模板。
     *
     * @param req 模板入参（字段投影自 07 §2.8）
     * @return 新模板 ID（String）
     */
    String createCouponTemplate(CouponTemplateReq req);

    /**
     * 修改/上下架优惠券模板（全量覆盖式，08 §5.8）。
     *
     * @param id  模板 ID
     * @param req 模板入参
     */
    void updateCouponTemplate(Long id, CouponTemplateReq req);

    /**
     * 优惠券模板分页列表。
     *
     * @param status   状态（可空=全部，07 §2.8）
     * @param page     页码（从 1 开始）
     * @param pageSize 每页条数
     * @return 分页结果
     */
    PageResult<CouponTemplateResp> couponTemplates(Integer status, int page, int pageSize);

    /**
     * 创建营销活动。
     *
     * @param req 活动入参（字段投影自 07 §2.8）
     * @return 新活动 ID（String）
     */
    String createActivity(ActivityReq req);

    /**
     * 修改/启停营销活动（全量覆盖式，08 §5.8）。
     *
     * @param id  活动 ID
     * @param req 活动入参
     */
    void updateActivity(Long id, ActivityReq req);

    /**
     * 营销活动分页列表。
     *
     * @param status   状态（可空=全部，07 §2.8）
     * @param page     页码（从 1 开始）
     * @param pageSize 每页条数
     * @return 分页结果
     */
    PageResult<ActivityResp> activityList(Integer status, int page, int pageSize);

    /**
     * 上线活动（status→1 进行中；含定时开始 startTime 时同步更新 start_time 列）。
     *
     * @param id  活动 ID
     * @param req 定时开始时间（可空）
     */
    void onlineActivity(Long id, ActivityOnlineReq req);

    /**
     * 手动下线活动（status→3 暂停，07 §2.8 列注释）。
     *
     * @param id 活动 ID
     */
    void offlineActivity(Long id);
}
