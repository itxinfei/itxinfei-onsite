/**
 * 作者：心飞为你飞
 * 主页：https://gitee.com/itxinfei
 * 仓库：https://gitee.com/itxinfei/onsite
 * 描述：C 端评价接口（08 §2.8）。
 */
package com.itxinfei.onsite.modules.order.controller;

import java.util.List;

import cn.dev33.satoken.annotation.SaCheckLogin;
import cn.dev33.satoken.stp.StpUtil;
import com.itxinfei.onsite.common.web.R;
import com.itxinfei.onsite.modules.order.dto.ReviewListResp;
import com.itxinfei.onsite.modules.order.dto.ReviewReplyReq;
import com.itxinfei.onsite.modules.order.dto.ReviewSubmitReq;
import com.itxinfei.onsite.modules.order.service.ReviewService;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * C 端评价接口（08 §2.8）。
 *
 * <p>Controller 薄：参数校验 + 调 Service + 组装返回；均需登录态（@SaCheckLogin）。
 *
 * @author itxinfei-onsite
 * @since 1.0.0
 */
@Tag(name = "C 端-评价")
@RestController
@RequestMapping("/api/v1/user/review")
public class UserReviewController {

    private final ReviewService reviewService;

    public UserReviewController(ReviewService reviewService) {
        this.reviewService = reviewService;
    }

    /** 提交评价（每单限 1 次，联动技师评分增量更新）。 */
    @PostMapping("/submit")
    @SaCheckLogin
    public R<String> submit(@Valid @RequestBody ReviewSubmitReq req) {
        long userId = StpUtil.getLoginIdAsLong();
        reviewService.submit(userId, req);
        return R.ok("评价成功");
    }

    /** 我的评价列表（按评价时间倒序）。 */
    @GetMapping("/list")
    @SaCheckLogin
    public R<List<ReviewListResp>> list() {
        long userId = StpUtil.getLoginIdAsLong();
        return R.ok(reviewService.list(userId));
    }

    /**
     * 追评（M1 简化：复用 review.reply 列，已有回复不可重复追评）。
     */
    @PostMapping("/{id}/reply")
    @SaCheckLogin
    public R<String> reply(@PathVariable Long id, @Valid @RequestBody ReviewReplyReq req) {
        long userId = StpUtil.getLoginIdAsLong();
        reviewService.reply(userId, id, req);
        return R.ok("追评成功");
    }
}