/**
 * 作者：心飞为你飞
 * 主页：https://gitee.com/itxinfei
 * 仓库：https://gitee.com/itxinfei/onsite
 * 描述：评价服务单测（08 §2.8）。
 */
package com.itxinfei.onsite.modules.order.service.impl;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doReturn;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.List;

import org.apache.ibatis.builder.MapperBuilderAssistant;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.redisson.api.RBucket;
import org.redisson.api.RedissonClient;

import com.baomidou.mybatisplus.core.MybatisConfiguration;
import com.baomidou.mybatisplus.core.metadata.TableInfoHelper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import tools.jackson.databind.ObjectMapper;
import com.itxinfei.onsite.common.error.BusinessException;
import com.itxinfei.onsite.common.error.ParamException;
import com.itxinfei.onsite.common.web.PageResult;
import com.itxinfei.onsite.modules.catalog.api.CatalogApi;
import com.itxinfei.onsite.modules.order.dto.ReviewFeedResp;
import com.itxinfei.onsite.modules.order.dto.ReviewListResp;
import com.itxinfei.onsite.modules.order.dto.ReviewReplyReq;
import com.itxinfei.onsite.modules.order.dto.ReviewSubmitReq;
import com.itxinfei.onsite.modules.order.entity.Order;
import com.itxinfei.onsite.modules.order.entity.Review;
import com.itxinfei.onsite.modules.order.enums.OperatorType;
import com.itxinfei.onsite.modules.order.enums.OrderEvent;
import com.itxinfei.onsite.modules.order.enums.OrderStatus;
import com.itxinfei.onsite.modules.order.error.OrderErrorCode;
import com.itxinfei.onsite.modules.order.mapper.OrderMapper;
import com.itxinfei.onsite.modules.order.mapper.ReviewMapper;
import com.itxinfei.onsite.modules.order.statemachine.OrderStateMachine;
import com.itxinfei.onsite.modules.therapist.api.TherapistApi;
import com.itxinfei.onsite.modules.therapist.api.dto.TherapistDTO;
import com.itxinfei.onsite.modules.user.api.UserApi;
import com.itxinfei.onsite.modules.user.api.dto.UserDTO;

/**
 * 评价服务单测（08 §2.8）。
 *
 * <p>覆盖：提交评价（归属/状态/限评校验 + 评分联动）、我的评价列表、追评、首页评价瀑布流。
 *
 * @author itxinfei（心飞为你飞）
 * @since 1.0.0
 */
class ReviewServiceImplTest {

    private static final Long USER_A = 100L;
    private static final Long USER_B = 200L;
    private static final Long THERAPIST_A = 300L;
    private static final Long ORDER_ID = 1L;

    private ReviewMapper reviewMapper;
    private OrderMapper orderMapper;
    private OrderStateMachine stateMachine;
    private TherapistApi therapistApi;
    private UserApi userApi;
    private CatalogApi catalogApi;
    private RedissonClient redissonClient;
    private ReviewServiceImpl service;

    @BeforeEach
    void setUp() {
        reviewMapper = mock(ReviewMapper.class);
        orderMapper = mock(OrderMapper.class);
        stateMachine = mock(OrderStateMachine.class);
        therapistApi = mock(TherapistApi.class);
        userApi = mock(UserApi.class);
        catalogApi = mock(CatalogApi.class);
        redissonClient = mock(RedissonClient.class);
        service = new ReviewServiceImpl(reviewMapper, orderMapper, stateMachine,
                therapistApi, userApi, catalogApi, redissonClient, new ObjectMapper());
    }

    @BeforeAll
    static void initTableInfo() {
        MapperBuilderAssistant assistant = new MapperBuilderAssistant(new MybatisConfiguration(), "");
        TableInfoHelper.initTableInfo(assistant, Review.class);
        TableInfoHelper.initTableInfo(assistant, Order.class);
    }

    /** 已完成订单（status=7，归属 USER_A，技师 THERAPIST_A）。 */
    private Order completedOrder(Long userId) {
        Order order = new Order();
        order.setId(ORDER_ID);
        order.setOrderNo("itxinfei20261114004");
        order.setUserId(userId);
        order.setTherapistId(THERAPIST_A);
        order.setStatus(OrderStatus.COMPLETED.getValue());
        return order;
    }

    private ReviewSubmitReq submitReq() {
        return new ReviewSubmitReq(ORDER_ID, 5, 4, 5, 5,
                "手法专业，服务态度好", List.of("img1.jpg"), List.of("手法好"), true);
    }

    // ==================== submit 提交评价 ====================

    @Test
    void submitInsertsReviewAndUpdatesRating() {
        when(orderMapper.selectById(ORDER_ID)).thenReturn(completedOrder(USER_A));
        when(reviewMapper.selectCount(any())).thenReturn(0L);

        service.submit(USER_A, submitReq());

        verify(stateMachine).fire(anyString(), eq(OrderEvent.REVIEW),
                eq(OperatorType.USER), eq(USER_A), eq("用户提交评价"));
        verify(reviewMapper).insert(any(Review.class));
        verify(therapistApi).updateRating(THERAPIST_A, 5);
    }

    @Test
    void submitRejectsForeignOrder() {
        when(orderMapper.selectById(ORDER_ID)).thenReturn(completedOrder(USER_B));
        assertThatThrownBy(() -> service.submit(USER_A, submitReq()))
                .isInstanceOf(BusinessException.class)
                .satisfies(ex -> assertThat(((BusinessException) ex).getErrorCode())
                        .isEqualTo(OrderErrorCode.ORDER_NOT_FOUND));
        verify(reviewMapper, never()).insert(any(Review.class));
    }

    @Test
    void submitRejectsNotCompleted() {
        Order inService = completedOrder(USER_A);
        inService.setStatus(OrderStatus.IN_SERVICE.getValue());
        when(orderMapper.selectById(ORDER_ID)).thenReturn(inService);
        assertThatThrownBy(() -> service.submit(USER_A, submitReq()))
                .isInstanceOf(BusinessException.class)
                .satisfies(ex -> assertThat(((BusinessException) ex).getErrorCode())
                        .isEqualTo(OrderErrorCode.REVIEW_NOT_ALLOWED));
    }

    @Test
    void submitRejectsDuplicate() {
        when(orderMapper.selectById(ORDER_ID)).thenReturn(completedOrder(USER_A));
        when(reviewMapper.selectCount(any())).thenReturn(1L); // 已有评价
        assertThatThrownBy(() -> service.submit(USER_A, submitReq()))
                .isInstanceOf(BusinessException.class)
                .satisfies(ex -> assertThat(((BusinessException) ex).getErrorCode())
                        .isEqualTo(OrderErrorCode.REVIEW_DUPLICATE));
        verify(reviewMapper, never()).insert(any(Review.class));
    }

    // ==================== list 我的评价 ====================

    @Test
    void listReturnsUserReviewsWithTherapistName() {
        Review review = new Review();
        review.setId(10L);
        review.setOrderId(ORDER_ID);
        review.setUserId(USER_A);
        review.setTherapistId(THERAPIST_A);
        review.setOverallRating(5);
        review.setContent("很好");
        review.setIsAnonymous(0);
        when(reviewMapper.selectList(any())).thenReturn(List.of(review));
        TherapistDTO therapist = new TherapistDTO();
        therapist.setId(THERAPIST_A);
        therapist.setName("王师傅");
        when(therapistApi.getById(THERAPIST_A)).thenReturn(therapist);

        List<ReviewListResp> list = service.list(USER_A);

        assertThat(list).hasSize(1);
        assertThat(list.get(0).therapistName()).isEqualTo("王师傅");
        assertThat(list.get(0).reviewId()).isEqualTo("10");
    }

    // ==================== reply 追评 ====================

    @Test
    void replyUpdatesReviewContent() {
        Review review = new Review();
        review.setId(10L);
        review.setUserId(USER_A);
        review.setReply(null);
        when(reviewMapper.selectById(10L)).thenReturn(review);

        service.reply(USER_A, 10L, new ReviewReplyReq("补充追评"));

        verify(reviewMapper).updateById(any(Review.class));
    }

    @Test
    void replyRejectsForeignReview() {
        Review review = new Review();
        review.setId(10L);
        review.setUserId(USER_B);
        when(reviewMapper.selectById(10L)).thenReturn(review);
        assertThatThrownBy(() -> service.reply(USER_A, 10L, new ReviewReplyReq("追评")))
                .isInstanceOf(ParamException.class);
        verify(reviewMapper, never()).updateById(any(Review.class));
    }

    @Test
    void replyRejectsWhenOver72Hours() {
        Review review = new Review();
        review.setId(10L);
        review.setUserId(USER_A);
        review.setReply(null);
        // 30 §8.4.1：提交后超过 72h 不可追加
        review.setCreatedAt(LocalDateTime.now().minusHours(73));
        when(reviewMapper.selectById(10L)).thenReturn(review);
        assertThatThrownBy(() -> service.reply(USER_A, 10L, new ReviewReplyReq("补充说明")))
                .isInstanceOf(ParamException.class)
                .hasMessageContaining("72 小时");
        verify(reviewMapper, never()).updateById(any(Review.class));
    }

    @Test
    void replyAllowsWithinWindow() {
        Review review = new Review();
        review.setId(10L);
        review.setUserId(USER_A);
        review.setReply(null);
        review.setCreatedAt(LocalDateTime.now().minusHours(71));
        when(reviewMapper.selectById(10L)).thenReturn(review);
        service.reply(USER_A, 10L, new ReviewReplyReq("窗口内补充"));
        verify(reviewMapper).updateById(any(Review.class));
    }

    @Test
    void replySkipsWindowWhenCreatedAtMissing() {
        // 历史数据无 createdAt：跳过窗口校验，仅保留归属/重复校验，不误伤存量
        Review review = new Review();
        review.setId(10L);
        review.setUserId(USER_A);
        review.setReply(null);
        review.setCreatedAt(null);
        when(reviewMapper.selectById(10L)).thenReturn(review);
        service.reply(USER_A, 10L, new ReviewReplyReq("无创建时间仍可补充"));
        verify(reviewMapper).updateById(any(Review.class));
    }

    @Test
    void replyRejectsDuplicateReply() {
        Review review = new Review();
        review.setId(10L);
        review.setUserId(USER_A);
        review.setReply("已有回复");
        when(reviewMapper.selectById(10L)).thenReturn(review);
        assertThatThrownBy(() -> service.reply(USER_A, 10L, new ReviewReplyReq("再追评")))
                .isInstanceOf(ParamException.class)
                .hasMessageContaining("不可重复追评");
    }

    // ==================== feed 首页评价瀑布流 ====================

    @Test
    void feedReturnsEmptyWhenNoTherapistsInCity() {
        RBucket<String> bucket = mock(RBucket.class);
        doReturn(bucket).when(redissonClient)
                .getBucket("itxinfei-onsite:home:review:feed:1:1:100");
        when(bucket.get()).thenReturn(null);
        when(therapistApi.listIdsByCity(1)).thenReturn(List.of());

        PageResult<ReviewFeedResp> result = service.feed(1, USER_A, 1, 10);

        assertThat(result.getTotal()).isZero();
        assertThat(result.getList()).isEmpty();
    }

    @Test
    void feedQueriesDbWhenCacheMiss() {
        RBucket<String> bucket = mock(RBucket.class);
        doReturn(bucket).when(redissonClient)
                .getBucket("itxinfei-onsite:home:review:feed:1:1:100");
        when(bucket.get()).thenReturn(null);
        when(therapistApi.listIdsByCity(1)).thenReturn(List.of(THERAPIST_A));

        Review review = new Review();
        review.setId(10L);
        review.setUserId(999L); // 非当前用户
        review.setTherapistId(THERAPIST_A);
        review.setOverallRating(5);
        review.setContent("手法非常专业，全程体验很棒，值得推荐");
        review.setIsAnonymous(0);
        review.setIsVisible(1);
        Page<Review> page = new Page<>(1, 10);
        page.setRecords(List.of(review));
        page.setTotal(1);
        when(reviewMapper.selectPage(any(), any())).thenReturn(page);
        UserDTO author = new UserDTO();
        author.setNickname("王小明");
        when(userApi.getById(999L)).thenReturn(author);
        when(orderMapper.selectById(anyLong())).thenReturn(completedOrder(999L));

        PageResult<ReviewFeedResp> result = service.feed(1, USER_A, 1, 10);

        assertThat(result.getTotal()).isEqualTo(1);
        assertThat(result.getList()).hasSize(1);
        assertThat(result.getList().get(0).nickname()).isEqualTo("王*"); // 脱敏
        verify(bucket).set(anyString(), eq(Duration.ofMinutes(5)));
    }
}