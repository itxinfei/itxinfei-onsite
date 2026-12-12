/**
 * 作者：心飞为你飞
 * 主页：https://gitee.com/itxinfei
 * 仓库：https://gitee.com/itxinfei/onsite
 * 描述：运营端内容审核服务实现（08 §5.9）。
 */
package com.itxinfei.onsite.modules.order.service.impl;

import java.time.LocalDateTime;
import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.itxinfei.onsite.common.error.ParamException;
import com.itxinfei.onsite.common.web.PageResult;
import com.itxinfei.onsite.modules.order.dto.AdminComplaintResp;
import com.itxinfei.onsite.modules.order.dto.AdminReviewResp;
import com.itxinfei.onsite.modules.order.dto.ComplaintHandleReq;
import com.itxinfei.onsite.modules.order.dto.ReviewAuditReq;
import com.itxinfei.onsite.modules.order.entity.Review;
import com.itxinfei.onsite.modules.order.entity.ReviewComplaint;
import com.itxinfei.onsite.modules.order.mapper.ReviewComplaintMapper;
import com.itxinfei.onsite.modules.order.mapper.ReviewMapper;
import com.itxinfei.onsite.modules.order.service.AdminContentService;

import lombok.RequiredArgsConstructor;

/**
 * 运营端内容审核服务实现（08 §5.9）。
 *
 * <p>只读接口按 07 表列投影；审核动作仅更新本域可写列，不物理删除
 * （07 review 无 deleted 列、AGENTS §5 禁止无 WHERE 物理删除）。
 * 24 暂无「评价/投诉不存在」专用码，按项目既有范式 ParamException(10002) 兜底，待补码后切换。
 *
 * @author itxinfei-onsite
 * @since 1.0.0
 */
@Service
@RequiredArgsConstructor
public class AdminContentServiceImpl implements AdminContentService {

    private final ReviewMapper reviewMapper;
    private final ReviewComplaintMapper reviewComplaintMapper;

    @Override
    public PageResult<AdminReviewResp> reviewList(Integer isVisible, Long therapistId, int page, int pageSize) {
        LambdaQueryWrapper<Review> wrapper = new LambdaQueryWrapper<Review>()
                .eq(isVisible != null, Review::getIsVisible, isVisible)
                .eq(therapistId != null, Review::getTherapistId, therapistId)
                .orderByDesc(Review::getCreatedAt);
        Page<Review> result = reviewMapper.selectPage(new Page<>(page, pageSize), wrapper);
        List<AdminReviewResp> list = result.getRecords().stream()
                .map(r -> new AdminReviewResp(
                        String.valueOf(r.getId()),
                        String.valueOf(r.getOrderId()),
                        String.valueOf(r.getUserId()),
                        String.valueOf(r.getTherapistId()),
                        r.getOverallRating(), r.getSkillRating(), r.getServiceRating(),
                        r.getPunctualRating(), r.getContent(), r.getImages(), r.getTags(),
                        r.getIsAnonymous(), r.getReply(), r.getIsVisible(), r.getCreatedAt()))
                .toList();
        return PageResult.of(result.getTotal(), page, pageSize, list);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void auditReview(Long id, ReviewAuditReq req) {
        Review review = reviewMapper.selectById(id);
        if (review == null) {
            throw new ParamException("评价不存在: " + id);
        }
        int targetVisible = Boolean.TRUE.equals(req.visible()) ? 1 : 0;
        Review update = new Review();
        update.setIsVisible(targetVisible);
        // CAS：仅当 is_visible 仍为读取时的值才更新，防并发重复审核（M1 审查修复）
        LambdaUpdateWrapper<Review> wrapper = new LambdaUpdateWrapper<Review>().eq(Review::getId, id);
        if (review.getIsVisible() == null) {
            wrapper.isNull(Review::getIsVisible);
        } else {
            wrapper.eq(Review::getIsVisible, review.getIsVisible());
        }
        int rows = reviewMapper.update(update, wrapper);
        if (rows != 1) {
            throw new ParamException("评价可见状态已变更，请刷新后重试: " + id);
        }
    }

    @Override
    public PageResult<AdminComplaintResp> complaintList(Integer status, int page, int pageSize) {
        LambdaQueryWrapper<ReviewComplaint> wrapper = new LambdaQueryWrapper<ReviewComplaint>()
                .eq(status != null, ReviewComplaint::getStatus, status)
                .orderByDesc(ReviewComplaint::getCreatedAt);
        Page<ReviewComplaint> result = reviewComplaintMapper.selectPage(new Page<>(page, pageSize), wrapper);
        List<AdminComplaintResp> list = result.getRecords().stream()
                .map(c -> new AdminComplaintResp(
                        String.valueOf(c.getId()),
                        String.valueOf(c.getOrderId()),
                        String.valueOf(c.getUserId()),
                        c.getAgainstType(),
                        c.getAgainstId() == null ? null : String.valueOf(c.getAgainstId()),
                        c.getType(), c.getDescription(), c.getImages(), c.getStatus(),
                        c.getAfterSaleSubStatus(),
                        c.getHandlerId() == null ? null : String.valueOf(c.getHandlerId()),
                        c.getHandleResult(), c.getHandledAt(), c.getCreatedAt()))
                .toList();
        return PageResult.of(result.getTotal(), page, pageSize, list);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void handleComplaint(Long id, ComplaintHandleReq req, long adminId) {
        ReviewComplaint complaint = reviewComplaintMapper.selectById(id);
        if (complaint == null) {
            throw new ParamException("投诉工单不存在: " + id);
        }
        ReviewComplaint update = new ReviewComplaint();
        update.setStatus(req.status());
        update.setHandlerId(adminId);
        update.setHandleResult(req.handleResult());
        update.setHandledAt(LocalDateTime.now());
        // CAS：仅当 status 仍为读取时的值才更新，防并发重复处理（M1 审查修复）
        LambdaUpdateWrapper<ReviewComplaint> wrapper =
                new LambdaUpdateWrapper<ReviewComplaint>().eq(ReviewComplaint::getId, id);
        if (complaint.getStatus() == null) {
            wrapper.isNull(ReviewComplaint::getStatus);
        } else {
            wrapper.eq(ReviewComplaint::getStatus, complaint.getStatus());
        }
        int rows = reviewComplaintMapper.update(update, wrapper);
        if (rows != 1) {
            throw new ParamException("投诉工单状态已变更，请刷新后重试: " + id);
        }
    }
}
