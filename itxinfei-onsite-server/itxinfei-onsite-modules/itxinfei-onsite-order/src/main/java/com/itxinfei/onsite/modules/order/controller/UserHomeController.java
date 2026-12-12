/**
 * 作者：心飞为你飞
 * 主页：https://gitee.com/itxinfei
 * 仓库：https://gitee.com/itxinfei/onsite
 * 描述：C 端首页接口（08 §2.2）。
 */
package com.itxinfei.onsite.modules.order.controller;

import java.time.format.DateTimeFormatter;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import cn.dev33.satoken.stp.StpUtil;
import com.itxinfei.onsite.common.web.PageResult;
import com.itxinfei.onsite.common.web.R;
import com.itxinfei.onsite.modules.order.dto.AnnouncementResp;
import com.itxinfei.onsite.modules.order.dto.RecommendResp;
import com.itxinfei.onsite.modules.order.dto.ReviewFeedResp;
import com.itxinfei.onsite.modules.order.service.ReviewService;
import com.itxinfei.onsite.modules.therapist.api.TherapistApi;
import com.itxinfei.onsite.modules.therapist.api.dto.TherapistDTO;
import com.itxinfei.onsite.modules.user.api.UserApi;
import com.itxinfei.onsite.modules.user.api.dto.NotificationDTO;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * C 端首页接口（08 §2.2）。
 *
 * <p>公开接口，无需登录态（浏览先于注册，01 §3 用户旅程；同 UserCatalogController 惯例）。
 * 已登录用户自动剔除本人评价（StpUtil.isLogin() 软判断，不拦截未登录）。
 * announcements 需登录态（个人通知按 recipient_id 隔离），未登录返回空列表。
 *
 * <p>承载端点：review-feed（C3）+ recommend（C2）+ announcements（C2）；
 * banners/cities/categories 归 UserCatalogController（catalog 模块）。
 *
 * @author itxinfei-onsite
 * @since 1.0.0
 */
@Tag(name = "C 端-首页")
@RestController
@RequestMapping("/api/v1/user/home")
public class UserHomeController {

    private static final DateTimeFormatter DATETIME_FMT =
            DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    private final ReviewService reviewService;
    private final TherapistApi therapistApi;
    private final UserApi userApi;

    public UserHomeController(ReviewService reviewService, TherapistApi therapistApi, UserApi userApi) {
        this.reviewService = reviewService;
        this.therapistApi = therapistApi;
        this.userApi = userApi;
    }

    /**
     * 首页评价瀑布流（08 §2.2 `GET /api/v1/user/home/review-feed`，45 矩阵 C3）。
     *
     * <p>数据规则：仅可见评价，星级 ≥4 且文字 ≥15 字；已登录剔除本人评价；
     * 昵称脱敏 + 默认头像（PIPL）；Redis 缓存 5min。
     */
    @GetMapping("/review-feed")
    public R<PageResult<ReviewFeedResp>> reviewFeed(
            @RequestParam Integer cityId,
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int pageSize) {
        Long userId = StpUtil.isLogin() ? StpUtil.getLoginIdAsLong() : null;
        return R.ok(reviewService.feed(cityId, userId, page, pageSize));
    }

    /**
     * 推荐技师/项目（08 §2.2 GET /api/v1/user/home/recommend）。
     *
     * <p>M1 简化：therapists 按评分降序取前 N（推荐算法 M2 补）；
     * services 返回空数组（套餐卡 M2 扩展，36 §3.1 行 389）。
     */
    @GetMapping("/recommend")
    public R<RecommendResp> recommend(
            @RequestParam(required = false) Integer cityId,
            @RequestParam(defaultValue = "10") int pageSize) {
        List<TherapistDTO> top = therapistApi.listTopRatedByCity(cityId, Math.min(pageSize, 20));
        List<RecommendResp.RecommendTherapist> therapists = top.stream()
                .map(t -> new RecommendResp.RecommendTherapist(
                        String.valueOf(t.getId()),
                        t.getName(),
                        t.getAvatar(),
                        t.getGradeScore(),
                        splitSkill(t.getSkill())))
                .toList();
        return R.ok(new RecommendResp(therapists, Collections.emptyList()));
    }

    /**
     * 公告/消息（08 §2.2 GET /api/v1/user/home/announcements）。
     *
     * <p>数据源 notification（type IN 2系统/3活动）；需登录态（个人通知按
     * recipient_id 隔离），未登录返回空列表。M2 补全量广播公告——注释留痕。
     */
    @GetMapping("/announcements")
    public R<List<AnnouncementResp>> announcements() {
        if (!StpUtil.isLogin()) {
            return R.ok(Collections.emptyList());
        }
        Long userId = StpUtil.getLoginIdAsLong();
        List<NotificationDTO> notices = userApi.listAnnouncements(userId, 10);
        List<AnnouncementResp> list = notices.stream()
                .map(n -> new AnnouncementResp(
                        String.valueOf(n.getId()),
                        n.getTitle(),
                        n.getBody(),
                        n.getLink(),
                        n.getCreatedAt() == null ? null
                                : n.getCreatedAt().format(DATETIME_FMT)))
                .toList();
        return R.ok(list);
    }

    /** skill 逗号分隔 → 标签列表。 */
    private List<String> splitSkill(String skill) {
        if (skill == null || skill.isBlank()) {
            return Collections.emptyList();
        }
        return Arrays.stream(skill.split(","))
                .map(String::trim)
                .filter(s -> !s.isEmpty())
                .toList();
    }
}