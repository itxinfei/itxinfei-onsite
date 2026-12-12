/**
 * 作者：心飞为你飞
 * 主页：https://gitee.com/itxinfei
 * 仓库：https://gitee.com/itxinfei/onsite
 * 描述：评价服务实现（08 §2.8）。
 */
package com.itxinfei.onsite.modules.order.service.impl;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.List;

import org.redisson.api.RBucket;
import org.redisson.api.RedissonClient;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import tools.jackson.core.JacksonException;
import tools.jackson.core.type.TypeReference;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;
import tools.jackson.databind.node.ArrayNode;
import tools.jackson.databind.node.ObjectNode;
import com.itxinfei.onsite.common.error.BusinessException;
import com.itxinfei.onsite.common.error.ParamException;
import com.itxinfei.onsite.common.web.PageResult;
import com.itxinfei.onsite.modules.catalog.api.CatalogApi;
import com.itxinfei.onsite.modules.catalog.api.dto.ServiceItemDTO;
import com.itxinfei.onsite.modules.order.dto.ReviewFeedResp;
import com.itxinfei.onsite.modules.order.dto.ReviewListResp;
import com.itxinfei.onsite.modules.order.dto.ReviewReplyReq;
import com.itxinfei.onsite.modules.order.dto.ReviewSubmitReq;
import com.itxinfei.onsite.modules.order.dto.TherapistReviewResp;
import com.itxinfei.onsite.modules.order.entity.Order;
import com.itxinfei.onsite.modules.order.entity.Review;
import com.itxinfei.onsite.modules.order.enums.OperatorType;
import com.itxinfei.onsite.modules.order.enums.OrderEvent;
import com.itxinfei.onsite.modules.order.enums.OrderStatus;
import com.itxinfei.onsite.modules.order.error.OrderErrorCode;
import com.itxinfei.onsite.modules.order.mapper.OrderMapper;
import com.itxinfei.onsite.modules.order.mapper.ReviewMapper;
import com.itxinfei.onsite.modules.order.service.ReviewService;
import com.itxinfei.onsite.modules.order.statemachine.OrderStateMachine;
import com.itxinfei.onsite.modules.therapist.api.TherapistApi;
import com.itxinfei.onsite.modules.therapist.api.dto.TherapistDTO;
import com.itxinfei.onsite.modules.user.api.UserApi;
import com.itxinfei.onsite.modules.user.api.dto.UserDTO;

import lombok.extern.slf4j.Slf4j;

/**
 * 评价服务实现（08 §2.8）。
 *
 * <p>提交流程：查单校验（归属 + status=7）→ 限评校验（uk_order 前置）→
 * fire REVIEW 7→7 附属自环（25 §2.1 行 127）→ insert review →
 * 经 {@link TherapistApi#updateRating} 增量更新技师综合评分。
 * 全程同一事务（状态机日志 / 评价 / 评分联动共成败）。
 *
 * @author itxinfei-onsite
 * @since 1.0.0
 */
@Slf4j
@Service
public class ReviewServiceImpl implements ReviewService {

    /** review-feed 缓存 key 前缀（08 §2.2 行 153，10 §5 `itxinfei-onsite:` 前缀）。 */
    private static final String FEED_CACHE_KEY_PREFIX = "itxinfei-onsite:home:review:feed:";

    /** review-feed 缓存 TTL（08 行 153：5min）。 */
    private static final long FEED_CACHE_TTL_MINUTES = 5;

    /** feed 默认头像占位（不露评价者真实头像，PIPL 19 §数据分级；前端按 UI 规范展示默认图）。 */
    private static final String DEFAULT_AVATAR = "";

    /** 评价超时阈值（小时，25 §2.1：完成 48h 未评价默认五星好评）。 */
    private static final int REVIEW_TIMEOUT_HOURS = 48;

    /** 超时默认评价文案。 */
    private static final String AUTO_REVIEW_CONTENT = "服务很满意，系统默认好评。";

    private final ReviewMapper reviewMapper;
    private final OrderMapper orderMapper;
    private final OrderStateMachine stateMachine;
    private final TherapistApi therapistApi;
    private final UserApi userApi;
    private final CatalogApi catalogApi;
    private final RedissonClient redissonClient;
    private final ObjectMapper objectMapper;

    public ReviewServiceImpl(ReviewMapper reviewMapper, OrderMapper orderMapper,
                             OrderStateMachine stateMachine, TherapistApi therapistApi,
                             UserApi userApi, CatalogApi catalogApi,
                             RedissonClient redissonClient, ObjectMapper objectMapper) {
        this.reviewMapper = reviewMapper;
        this.orderMapper = orderMapper;
        this.stateMachine = stateMachine;
        this.therapistApi = therapistApi;
        this.userApi = userApi;
        this.catalogApi = catalogApi;
        this.redissonClient = redissonClient;
        this.objectMapper = objectMapper;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void submit(Long userId, ReviewSubmitReq req) {
        // 1. 查单 + 归属校验（越权防护：不存在与无权同报 20033）
        Order order = orderMapper.selectById(req.orderId());
        if (order == null || !order.getUserId().equals(userId)) {
            throw new BusinessException(OrderErrorCode.ORDER_NOT_FOUND);
        }
        // 2. 状态校验：仅已完成（7）可评价
        if (order.getStatus() != OrderStatus.COMPLETED.getValue()) {
            throw new BusinessException(OrderErrorCode.REVIEW_NOT_ALLOWED);
        }
        // 3. 每单限评 1 次（uk_order 唯一键前置校验，避免撞键报错）
        long exists = reviewMapper.selectCount(new LambdaQueryWrapper<Review>()
                .eq(Review::getOrderId, order.getId()));
        if (exists > 0) {
            throw new BusinessException(OrderErrorCode.REVIEW_DUPLICATE);
        }
        // 4. fire REVIEW 7→7 附属自环（写 order_status_log 留痕）
        stateMachine.fire(order.getOrderNo(), OrderEvent.REVIEW, OperatorType.USER, userId, "用户提交评价");
        // 5. 落库评价
        Review review = new Review();
        review.setOrderId(order.getId());
        review.setUserId(userId);
        review.setTherapistId(order.getTherapistId());
        review.setOverallRating(req.overallRating());
        review.setSkillRating(req.skillRating());
        review.setServiceRating(req.serviceRating());
        review.setPunctualRating(req.punctualRating());
        review.setContent(req.content());
        review.setImages(toJsonArray(req.images()));
        review.setTags(toCsv(req.tags()));
        review.setIsAnonymous(Boolean.TRUE.equals(req.isAnonymous()) ? 1 : 0);
        review.setIsVisible(1);
        reviewMapper.insert(review);
        // 6. 增量更新技师综合评分（跨模块契约，原子 SQL 承载）
        if (order.getTherapistId() != null) {
            therapistApi.updateRating(order.getTherapistId(), req.overallRating());
        }
    }

    @Override
    public List<ReviewListResp> list(Long userId) {
        List<Review> reviews = reviewMapper.selectList(new LambdaQueryWrapper<Review>()
                .eq(Review::getUserId, userId)
                .orderByDesc(Review::getCreatedAt));
        return reviews.stream().map(this::toResp).toList();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void reply(Long userId, Long reviewId, ReviewReplyReq req) {
        Review review = reviewMapper.selectById(reviewId);
        if (review == null || !review.getUserId().equals(userId)) {
            // 24 无专用"评价不存在"码，按模块惯例走 ParamException 兜底（同 OrderErrorCode 头注）
            throw new ParamException("评价不存在或无权操作");
        }
        // 追加窗口：30 §8.4.1「评价提交后 72h 内可追加 1 次回复/说明」。
        // createdAt 为空（历史/异常数据）时跳过窗口校验，仅保留归属与重复校验，不误伤存量。
        if (review.getCreatedAt() != null
                && review.getCreatedAt().plusHours(72).isBefore(LocalDateTime.now())) {
            throw new ParamException("评价提交已超过 72 小时，不可追加补充说明");
        }
        if (review.getReply() != null && !review.getReply().isBlank()) {
            throw new ParamException("该评价已有回复，不可重复追评");
        }
        Review update = new Review();
        update.setId(reviewId);
        update.setReply(req.content());
        update.setReplyAt(LocalDateTime.now());
        reviewMapper.updateById(update);
    }

    @Override
    public PageResult<ReviewFeedResp> feed(Integer cityId, Long userId, int page, int pageSize) {
        // 1. Redis 缓存（5min，08 行 153）；key 追加 userId 段——08 原文 key 无 userId，
        //    但"剔除当前登录用户自己的评价"使不同用户结果集不同，全局缓存无法承载，
        //    此处为保证逻辑正确偏离原文 key 结构，M2 评估缓存命中率优化（如按城市缓存+应用层剔除）
        String cacheKey = FEED_CACHE_KEY_PREFIX + cityId + ":" + page + ":" + (userId == null ? 0 : userId);
        RBucket<String> bucket = redissonClient.getBucket(cacheKey);
        String cached = bucket.get();
        if (cached != null && !cached.isBlank()) {
            PageResult<ReviewFeedResp> fromCache = parseFeedCache(cached, page, pageSize);
            if (fromCache != null) {
                return fromCache;
            }
        }
        // 2. 城市过滤：在岗技师 ID 列表（review 无 city_id，经 therapist.city_id 承载，07 §2.4）
        List<Long> therapistIds = therapistApi.listIdsByCity(cityId);
        if (therapistIds.isEmpty()) {
            return PageResult.of(0, page, pageSize, List.of());
        }
        // 3. 分页查询：可见 + 星级≥4 + 文字≥15字 + 剔除本人（08 行 153 数据规则）
        LambdaQueryWrapper<Review> wrapper = new LambdaQueryWrapper<Review>()
                .eq(Review::getIsVisible, 1)
                .ge(Review::getOverallRating, 4)
                .apply("CHAR_LENGTH(content) >= 15")
                .in(Review::getTherapistId, therapistIds)
                .orderByDesc(Review::getCreatedAt);
        if (userId != null) {
            wrapper.ne(Review::getUserId, userId);
        }
        Page<Review> result = reviewMapper.selectPage(new Page<>(page, pageSize), wrapper);
        List<ReviewFeedResp> list = result.getRecords().stream().map(this::toFeedResp).toList();
        PageResult<ReviewFeedResp> pageResult = PageResult.of(result.getTotal(), page, pageSize, list);
        // 4. 写缓存（JSON 字符串，RBucket<String> 惯例）
        bucket.set(toFeedCache(pageResult), Duration.ofMinutes(FEED_CACHE_TTL_MINUTES));
        return pageResult;
    }

    // ==================== 内部方法 ====================

    /**
     * 组装列表出参。
     *
     * <p>技师名经 {@link TherapistApi#getById} 跨模块查询（匿名隐藏评价者身份，不影响技师名展示）；
     * M1 逐条查询，列表量级小（单用户评价数），M2 视需要补批量接口。
     */
    private ReviewListResp toResp(Review review) {
        String therapistName = null;
        if (review.getTherapistId() != null) {
            TherapistDTO therapist = therapistApi.getById(review.getTherapistId());
            if (therapist != null) {
                therapistName = therapist.getName();
            }
        }
        return new ReviewListResp(
                String.valueOf(review.getId()),
                String.valueOf(review.getOrderId()),
                review.getTherapistId() == null ? null : String.valueOf(review.getTherapistId()),
                therapistName,
                review.getOverallRating(),
                review.getSkillRating(),
                review.getServiceRating(),
                review.getPunctualRating(),
                review.getContent(),
                parseJsonArray(review.getImages()),
                parseCsv(review.getTags()),
                review.getIsAnonymous() != null && review.getIsAnonymous() == 1,
                review.getReply(),
                review.getCreatedAt()
        );
    }

    /**
     * 组装 feed 出参（PIPL 露出最小化：昵称脱敏 + 默认头像，不露订单号/地址/技师联系方式）。
     *
     * <p>M1 逐条查询（userApi/orderMapper/catalogApi），5min 缓存兜底；M2 补批量接口消 N+1。
     */
    private ReviewFeedResp toFeedResp(Review review) {
        // 昵称脱敏：姓+*（空昵称降级"用户*"）
        String nickname = "用户*";
        UserDTO user = userApi.getById(review.getUserId());
        if (user != null && user.getNickname() != null && !user.getNickname().isBlank()) {
            nickname = user.getNickname().charAt(0) + "*";
        }
        // 服务摘要：order.service_id → service.name/price
        ReviewFeedResp.ServiceBrief service = null;
        Order order = orderMapper.selectById(review.getOrderId());
        if (order != null) {
            ServiceItemDTO item = catalogApi.getById(order.getServiceId());
            if (item != null) {
                service = new ReviewFeedResp.ServiceBrief(
                        item.getName(),
                        item.getPrice() == null ? null : String.valueOf(item.getPrice()));
            }
        }
        return new ReviewFeedResp(
                String.valueOf(review.getId()),
                nickname,
                DEFAULT_AVATAR,
                review.getOverallRating(),
                parseCsv(review.getTags()),
                review.getContent(),
                parseJsonArray(review.getImages()),
                service,
                review.getCreatedAt()
        );
    }

    /** List<String> → JSON 数组字符串（null/空返回 null）。 */
    private String toJsonArray(List<String> list) {
        if (list == null || list.isEmpty()) {
            return null;
        }
        ArrayNode node = objectMapper.createArrayNode();
        list.forEach(node::add);
        return node.toString();
    }

    /** JSON 数组字符串 → List<String>（解析异常降级空列表并告警）。 */
    private List<String> parseJsonArray(String json) {
        if (json == null || json.isBlank()) {
            return List.of();
        }
        try {
            return objectMapper.readValue(json, new TypeReference<List<String>>() {});
        } catch (JacksonException e) {
            log.warn("评价图片 JSON 解析失败: {}", json, e);
            return List.of();
        }
    }

    /** List → 逗号分隔字符串（07 §2.7 tags 列语义）。 */
    private String toCsv(List<String> list) {
        if (list == null || list.isEmpty()) {
            return null;
        }
        return String.join(",", list);
    }

    /** 逗号分隔字符串 → List。 */
    private List<String> parseCsv(String csv) {
        if (csv == null || csv.isBlank()) {
            return List.of();
        }
        return List.of(csv.split(","));
    }

    /**
     * feed 缓存序列化：{total, list} JSON 字符串。
     *
     * <p>RBucket&lt;String&gt; 存 JSON（同 UserAuthServiceImpl 惯例），
     * 绕开 PageResult 不可变对象的反序列化兼容问题。
     */
    private String toFeedCache(PageResult<ReviewFeedResp> result) {
        ObjectNode node = objectMapper.createObjectNode();
        node.put("total", result.getTotal());
        node.set("list", objectMapper.valueToTree(result.getList()));
        return node.toString();
    }

    /** feed 缓存反序列化（解析失败返回 null，调用方回退查库）。 */
    private PageResult<ReviewFeedResp> parseFeedCache(String json, int page, int pageSize) {
        try {
            JsonNode node = objectMapper.readTree(json);
            long total = node.get("total").asLong();
            List<ReviewFeedResp> list = objectMapper.convertValue(node.get("list"),
                    new TypeReference<List<ReviewFeedResp>>() {});
            return PageResult.of(total, page, pageSize, list);
        } catch (JacksonException e) {
            log.warn("review-feed 缓存解析失败: {}", json, e);
            return null;
        }
    }

    @Override
    public PageResult<TherapistReviewResp> listByTherapist(Long therapistId, int page, int pageSize) {
        LambdaQueryWrapper<Review> wrapper = new LambdaQueryWrapper<Review>()
                .eq(Review::getTherapistId, therapistId)
                .eq(Review::getIsVisible, 1)
                .orderByDesc(Review::getCreatedAt);
        Page<Review> result = reviewMapper.selectPage(new Page<>(page, pageSize), wrapper);
        List<TherapistReviewResp> list = result.getRecords().stream()
                .map(this::toTherapistReviewResp)
                .toList();
        return PageResult.of(result.getTotal(), page, pageSize, list);
    }

    @Override
    public int autoReviewTimeout() {
        LocalDateTime threshold = LocalDateTime.now().minusHours(REVIEW_TIMEOUT_HOURS);
        List<Order> completed = orderMapper.selectList(new LambdaQueryWrapper<Order>()
                .eq(Order::getStatus, OrderStatus.COMPLETED.getValue())
                .lt(Order::getCompleteTime, threshold));
        int count = 0;
        for (Order order : completed) {
            try {
                // 已有评价则跳过（uk_order 唯一键双保险）
                long exists = reviewMapper.selectCount(new LambdaQueryWrapper<Review>()
                        .eq(Review::getOrderId, order.getId()));
                if (exists > 0) {
                    continue;
                }
                // fire AUTO_REVIEW_TIMEOUT 7→7 自环（写 order_status_log 留痕）
                stateMachine.fire(order.getOrderNo(), OrderEvent.AUTO_REVIEW_TIMEOUT,
                        OperatorType.SYSTEM, 0L, "评价超时" + REVIEW_TIMEOUT_HOURS + "h默认五星好评");
                // 落库默认五星评价
                Review review = new Review();
                review.setOrderId(order.getId());
                review.setUserId(order.getUserId());
                review.setTherapistId(order.getTherapistId());
                review.setOverallRating(5);
                review.setSkillRating(5);
                review.setServiceRating(5);
                review.setPunctualRating(5);
                review.setContent(AUTO_REVIEW_CONTENT);
                review.setIsAnonymous(1);
                review.setIsVisible(1);
                reviewMapper.insert(review);
                // 增量更新技师综合评分
                if (order.getTherapistId() != null) {
                    therapistApi.updateRating(order.getTherapistId(), 5);
                }
                count++;
            } catch (Exception e) {
                log.warn("评价超时兜底失败 orderNo={}: {}", order.getOrderNo(), e.getMessage());
            }
        }
        return count;
    }

    /**
     * 组装技师端评价出参（PIPL：评价者昵称脱敏，匿名显示"匿名用户"）。
     */
    private TherapistReviewResp toTherapistReviewResp(Review review) {
        String userName = "匿名用户";
        if (review.getIsAnonymous() == null || review.getIsAnonymous() != 1) {
            // 非匿名：昵称脱敏 姓+*（空昵称降级"用户*"，同 feed 惯例）
            userName = "用户*";
            UserDTO user = userApi.getById(review.getUserId());
            if (user != null && user.getNickname() != null && !user.getNickname().isBlank()) {
                userName = user.getNickname().charAt(0) + "*";
            }
        }
        return new TherapistReviewResp(
                String.valueOf(review.getId()),
                userName,
                review.getOverallRating(),
                review.getContent(),
                parseJsonArray(review.getImages()),
                parseCsv(review.getTags()),
                review.getReply(),
                review.getCreatedAt()
        );
    }
}