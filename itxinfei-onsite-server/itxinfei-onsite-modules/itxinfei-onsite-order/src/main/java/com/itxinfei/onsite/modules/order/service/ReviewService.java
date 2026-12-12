/**
 * 作者：心飞为你飞
 * 主页：https://gitee.com/itxinfei
 * 仓库：https://gitee.com/itxinfei/onsite
 * 描述：评价服务（08 §2.8）。
 */
package com.itxinfei.onsite.modules.order.service;

import java.util.List;

import com.itxinfei.onsite.common.web.PageResult;
import com.itxinfei.onsite.modules.order.dto.ReviewFeedResp;
import com.itxinfei.onsite.modules.order.dto.ReviewListResp;
import com.itxinfei.onsite.modules.order.dto.ReviewReplyReq;
import com.itxinfei.onsite.modules.order.dto.ReviewSubmitReq;
import com.itxinfei.onsite.modules.order.dto.TherapistReviewResp;

/**
 * 评价服务（08 §2.8）。
 *
 * <p>提交评价联动：REVIEW 7→7 附属自环（25 §2.1 行 127）+ 增量更新技师综合评分
 * （therapist.grade_score / rating_count，经 TherapistApi 跨模块契约）。
 * 每单限评 1 次（review.uk_order 唯一键，07 §2.7）。
 *
 * <p>M1 简化决策：
 * <ul>
 *   <li>追评复用 review.reply 列（原"商户/技师回复"语义，M2 拆分列）</li>
 *   <li>评价内容审核（腾讯天御/数美，27 §3.3）：M1 后置，M2 接入</li>
 * </ul>
 *
 * @author itxinfei-onsite
 * @since 1.0.0
 */
public interface ReviewService {

    /**
     * 提交评价（08 §2.8 `POST /api/v1/user/review/submit`）。
     *
     * <p>校验：订单归属本人 + status=7 已完成 + 每单限评 1 次；
     * 联动：fire REVIEW 自环 → insert review → 增量更新技师评分。
     *
     * @param userId 用户 ID
     * @param req    提交评价请求
     */
    void submit(Long userId, ReviewSubmitReq req);

    /**
     * 我的评价列表（08 §2.8 `GET /api/v1/user/review/list`）。
     *
     * @param userId 用户 ID
     * @return 评价列表（按评价时间倒序）
     */
    List<ReviewListResp> list(Long userId);

    /**
     * 追评（08 §2.8 `POST /api/v1/user/review/{id}/reply`）。
     *
     * <p>M1 简化：C 端追评写 review.reply + reply_at（复用商户/技师回复列）。
     *
     * @param userId   用户 ID
     * @param reviewId 评价 ID
     * @param req      追评请求
     */
    void reply(Long userId, Long reviewId, ReviewReplyReq req);

    /**
     * 首页评价瀑布流（08 §2.2 `GET /api/v1/user/home/review-feed`）。
     *
     * <p>数据规则（08 行 153）：仅可见评价，星级 ≥4 且文字 ≥15 字；
     * 剔除当前登录用户自己的评价；昵称脱敏 + 默认头像（PIPL）。
     * Redis 缓存 5min（key 含 userId 段，因剔除本人评价使缓存按用户隔离）。
     *
     * <p>M1 简化：排序 created_at DESC（08 原文"新鲜度×星级×有图加权"M2 补）。
     *
     * @param cityId   城市 ID（经 TherapistApi.listIdsByCity 过滤在岗技师）
     * @param userId   当前登录用户 ID（未登录传 null，不剔除）
     * @param page     页码（从 1 开始）
     * @param pageSize 每页条数
     * @return 分页评价列表
     */
    PageResult<ReviewFeedResp> feed(Integer cityId, Long userId, int page, int pageSize);

    /**
     * 技师端我的评价列表（08 §3.8 GET /api/v1/therapist/reviews）。
     *
     * <p>按被评技师查询可见评价，评价者昵称脱敏（PIPL）。
     *
     * @param therapistId 技师 ID
     * @param page        页码（1 起）
     * @param pageSize    每页条数
     * @return 分页评价列表
     */
    PageResult<TherapistReviewResp> listByTherapist(Long therapistId, int page, int pageSize);

    /**
     * 评价超时兜底（25 §2.1 AUTO_REVIEW_TIMEOUT：7→7 默认五星好评）。
     *
     * <p>巡检 status=7 且完成时间（complete_time）超过 48h 且无评价的订单，
     * 逐单 fire AUTO_REVIEW_TIMEOUT 自环 + insert 默认五星评价 + 更新技师评分。
     * 单单失败不阻断批量。
     *
     * @return 本轮超时默认评价订单数
     */
    int autoReviewTimeout();
}