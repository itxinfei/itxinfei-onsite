/**
 * 作者：心飞为你飞
 * 主页：https://gitee.com/itxinfei
 * 仓库：https://gitee.com/itxinfei/onsite
 * 描述：技师端我的评价接口（08 §3.8 GET /api/v1/therapist/reviews）。
 */
package com.itxinfei.onsite.modules.order.controller;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.itxinfei.onsite.common.web.R;
import com.itxinfei.onsite.common.web.PageResult;
import com.itxinfei.onsite.modules.order.dto.TherapistReviewResp;
import com.itxinfei.onsite.modules.order.service.ReviewService;
import com.itxinfei.onsite.starter.satoken.TherapistContext;

/**
 * 技师端我的评价接口（08 §3.8 GET /api/v1/therapist/reviews）。
 *
 * <p>放 itxinfei-onsite-order 模块：review 实体归 order 域，therapist 模块不依赖 order（避免循环）。
 *
 * @author itxinfei-onsite
 * @since 1.0.0
 */
@RestController
@RequestMapping("/api/v1/therapist")
public class TherapistReviewController {

    private final ReviewService reviewService;
    private final TherapistContext therapistContext;

    public TherapistReviewController(ReviewService reviewService, TherapistContext therapistContext) {
        this.reviewService = reviewService;
        this.therapistContext = therapistContext;
    }

    /** 我的评价列表（分页，08 §3.8）。 */
    @GetMapping("/reviews")
    public R<PageResult<TherapistReviewResp>> reviews(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "20") int pageSize) {
        long therapistId = therapistContext.requireTherapistId();
        return R.ok(reviewService.listByTherapist(therapistId, page, pageSize));
    }
}