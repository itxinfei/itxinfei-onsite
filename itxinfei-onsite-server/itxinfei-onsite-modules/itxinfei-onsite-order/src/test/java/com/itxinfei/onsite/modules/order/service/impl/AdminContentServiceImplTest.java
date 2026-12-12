/**
 * 作者：心飞为你飞
 * 主页：https://gitee.com/itxinfei
 * 仓库：https://gitee.com/itxinfei/onsite
 * 描述：运营端内容审核服务单测（08 §5.9；评价隐藏/显示、投诉处理、不存在兜底）。
 */
package com.itxinfei.onsite.modules.order.service.impl;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.baomidou.mybatisplus.core.MybatisConfiguration;
import com.baomidou.mybatisplus.core.metadata.TableInfoHelper;
import com.itxinfei.onsite.common.error.ParamException;
import com.itxinfei.onsite.modules.order.dto.ComplaintHandleReq;
import com.itxinfei.onsite.modules.order.dto.ReviewAuditReq;
import com.itxinfei.onsite.modules.order.entity.Review;
import com.itxinfei.onsite.modules.order.entity.ReviewComplaint;
import com.itxinfei.onsite.modules.order.mapper.ReviewComplaintMapper;
import com.itxinfei.onsite.modules.order.mapper.ReviewMapper;

import org.apache.ibatis.builder.MapperBuilderAssistant;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

/**
 * 运营端内容审核服务单测（08 §5.9；评价隐藏/显示、投诉处理、不存在兜底）。
 *
 * @author itxinfei-onsite
 * @since 1.0.0
 */
class AdminContentServiceImplTest {

    private ReviewMapper reviewMapper;
    private ReviewComplaintMapper reviewComplaintMapper;
    private AdminContentServiceImpl service;

    /** MP Lambda 缓存初始化。 */
    @BeforeAll
    static void initTableInfo() {
        MapperBuilderAssistant assistant = new MapperBuilderAssistant(new MybatisConfiguration(), "");
        TableInfoHelper.initTableInfo(assistant, Review.class);
        TableInfoHelper.initTableInfo(assistant, ReviewComplaint.class);
    }

    @BeforeEach
    void setUp() {
        reviewMapper = mock(ReviewMapper.class);
        reviewComplaintMapper = mock(ReviewComplaintMapper.class);
        service = new AdminContentServiceImpl(reviewMapper, reviewComplaintMapper);
    }

    /** 正常：审核隐藏 → is_visible=0（不物理删除）。 */
    @Test
    void auditReviewHidesWhenVisibleFalse() {
        when(reviewMapper.selectById(1L)).thenReturn(new Review());
        when(reviewMapper.update(any(), any())).thenReturn(1);

        service.auditReview(1L, new ReviewAuditReq(false));

        ArgumentCaptor<Review> captor = ArgumentCaptor.forClass(Review.class);
        verify(reviewMapper).update(captor.capture(), any());
        assertThat(captor.getValue().getIsVisible()).isZero();
    }

    /** 正常：审核恢复显示 → is_visible=1。 */
    @Test
    void auditReviewShowsWhenVisibleTrue() {
        when(reviewMapper.selectById(2L)).thenReturn(new Review());
        when(reviewMapper.update(any(), any())).thenReturn(1);

        service.auditReview(2L, new ReviewAuditReq(true));

        ArgumentCaptor<Review> captor = ArgumentCaptor.forClass(Review.class);
        verify(reviewMapper).update(captor.capture(), any());
        assertThat(captor.getValue().getIsVisible()).isEqualTo(1);
    }

    /** 并发：is_visible 已被他人变更 → CAS 影响 0 行，抛状态冲突。 */
    @Test
    void auditReviewThrowsWhenConcurrentlyModified() {
        Review review = new Review();
        review.setIsVisible(1);
        when(reviewMapper.selectById(3L)).thenReturn(review);
        when(reviewMapper.update(any(), any())).thenReturn(0); // CAS 冲突

        assertThatThrownBy(() -> service.auditReview(3L, new ReviewAuditReq(false)))
                .isInstanceOf(ParamException.class)
                .hasMessageContaining("已变更");
    }

    /** 异常：评价不存在 → ParamException(10002) 兜底。 */
    @Test
    void auditReviewNotFoundThrowsParamException() {
        when(reviewMapper.selectById(404L)).thenReturn(null);

        assertThatThrownBy(() -> service.auditReview(404L, new ReviewAuditReq(false)))
                .isInstanceOf(ParamException.class)
                .hasMessageContaining("评价不存在");
    }

    /** 正常：处理投诉更新 status / handler / result / handled_at。 */
    @Test
    void handleComplaintUpdatesStatusAndHandler() {
        when(reviewComplaintMapper.selectById(1L)).thenReturn(new ReviewComplaint());
        when(reviewComplaintMapper.update(any(), any())).thenReturn(1);

        service.handleComplaint(1L, new ComplaintHandleReq(2, "已协商和解"), 9L);

        ArgumentCaptor<ReviewComplaint> captor = ArgumentCaptor.forClass(ReviewComplaint.class);
        verify(reviewComplaintMapper).update(captor.capture(), any());
        ReviewComplaint update = captor.getValue();
        assertThat(update.getStatus()).isEqualTo(2);
        assertThat(update.getHandlerId()).isEqualTo(9L);
        assertThat(update.getHandleResult()).isEqualTo("已协商和解");
        assertThat(update.getHandledAt()).isNotNull();
    }

    /** 并发：status 已被他人变更 → CAS 影响 0 行，抛状态冲突。 */
    @Test
    void handleComplaintThrowsWhenConcurrentlyModified() {
        ReviewComplaint complaint = new ReviewComplaint();
        complaint.setStatus(0);
        when(reviewComplaintMapper.selectById(3L)).thenReturn(complaint);
        when(reviewComplaintMapper.update(any(), any())).thenReturn(0); // CAS 冲突

        assertThatThrownBy(() -> service.handleComplaint(3L, new ComplaintHandleReq(2, "x"), 9L))
                .isInstanceOf(ParamException.class)
                .hasMessageContaining("已变更");
    }

    /** 异常：投诉单不存在 → ParamException(10002) 兜底。 */
    @Test
    void handleComplaintNotFoundThrowsParamException() {
        when(reviewComplaintMapper.selectById(404L)).thenReturn(null);

        assertThatThrownBy(() -> service.handleComplaint(404L, new ComplaintHandleReq(2, "x"), 9L))
                .isInstanceOf(ParamException.class)
                .hasMessageContaining("投诉工单不存在");
    }
}
