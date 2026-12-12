/**
 * 作者：心飞为你飞
 * 主页：https://gitee.com/itxinfei
 * 仓库：https://gitee.com/itxinfei/onsite
 * 描述：运营端营销管理服务实现（08 §5.8）。
 */
package com.itxinfei.onsite.modules.catalog.service.impl;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.itxinfei.onsite.common.error.ParamException;
import com.itxinfei.onsite.common.web.PageResult;
import com.itxinfei.onsite.modules.catalog.dto.ActivityOnlineReq;
import com.itxinfei.onsite.modules.catalog.dto.ActivityReq;
import com.itxinfei.onsite.modules.catalog.dto.ActivityResp;
import com.itxinfei.onsite.modules.catalog.dto.CouponTemplateReq;
import com.itxinfei.onsite.modules.catalog.dto.CouponTemplateResp;
import com.itxinfei.onsite.modules.catalog.entity.CouponTemplate;
import com.itxinfei.onsite.modules.catalog.entity.MarketingActivity;
import com.itxinfei.onsite.modules.catalog.mapper.CouponTemplateMapper;
import com.itxinfei.onsite.modules.catalog.mapper.MarketingActivityMapper;
import com.itxinfei.onsite.modules.catalog.service.AdminMarketingService;

import lombok.RequiredArgsConstructor;

/**
 * 运营端营销管理服务实现（08 §5.8）。
 *
 * <p>写入字段全部取自 07 §2.8 可写列；claimed_count 由领取流程累计、不随模板编辑覆盖。
 * 24 暂无「模板/活动不存在」专用码，按项目既有范式 ParamException(10002) 兜底。
 *
 * @author itxinfei-onsite
 * @since 1.0.0
 */
@Service
@RequiredArgsConstructor
public class AdminMarketingServiceImpl implements AdminMarketingService {

    private final CouponTemplateMapper couponTemplateMapper;
    private final MarketingActivityMapper marketingActivityMapper;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public String createCouponTemplate(CouponTemplateReq req) {
        CouponTemplate entity = new CouponTemplate();
        applyCouponTemplate(entity, req);
        couponTemplateMapper.insert(entity);
        return String.valueOf(entity.getId());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateCouponTemplate(Long id, CouponTemplateReq req) {
        if (couponTemplateMapper.selectById(id) == null) {
            throw new ParamException("优惠券模板不存在: " + id);
        }
        CouponTemplate entity = new CouponTemplate();
        entity.setId(id);
        applyCouponTemplate(entity, req);
        couponTemplateMapper.updateById(entity);
    }

    @Override
    public PageResult<CouponTemplateResp> couponTemplates(Integer status, int page, int pageSize) {
        LambdaQueryWrapper<CouponTemplate> wrapper = new LambdaQueryWrapper<CouponTemplate>()
                .eq(status != null, CouponTemplate::getStatus, status)
                .orderByDesc(CouponTemplate::getCreatedAt);
        Page<CouponTemplate> result = couponTemplateMapper.selectPage(new Page<>(page, pageSize), wrapper);
        List<CouponTemplateResp> list = result.getRecords().stream()
                .map(t -> new CouponTemplateResp(
                        String.valueOf(t.getId()), t.getName(), t.getType(),
                        String.valueOf(t.getValue()),
                        t.getMinAmount() == null ? null : String.valueOf(t.getMinAmount()),
                        t.getScopeType(),
                        t.getScopeId() == null ? null : String.valueOf(t.getScopeId()),
                        t.getTotalCount(), t.getClaimedCount(), t.getPerUserLimit(),
                        t.getValidDays(), t.getValidFrom(), t.getValidUntil(),
                        t.getSponsorType(), t.getStatus(), t.getCreatedAt()))
                .toList();
        return PageResult.of(result.getTotal(), page, pageSize, list);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public String createActivity(ActivityReq req) {
        MarketingActivity entity = new MarketingActivity();
        applyActivity(entity, req);
        marketingActivityMapper.insert(entity);
        return String.valueOf(entity.getId());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateActivity(Long id, ActivityReq req) {
        if (marketingActivityMapper.selectById(id) == null) {
            throw new ParamException("营销活动不存在: " + id);
        }
        MarketingActivity entity = new MarketingActivity();
        entity.setId(id);
        applyActivity(entity, req);
        marketingActivityMapper.updateById(entity);
    }

    @Override
    public PageResult<ActivityResp> activityList(Integer status, int page, int pageSize) {
        LambdaQueryWrapper<MarketingActivity> wrapper = new LambdaQueryWrapper<MarketingActivity>()
                .eq(status != null, MarketingActivity::getStatus, status)
                .orderByDesc(MarketingActivity::getCreatedAt);
        Page<MarketingActivity> result = marketingActivityMapper.selectPage(new Page<>(page, pageSize), wrapper);
        List<ActivityResp> list = result.getRecords().stream()
                .map(a -> new ActivityResp(
                        String.valueOf(a.getId()), a.getName(), a.getType(), a.getBanner(),
                        a.getRuleJson(), a.getStartTime(), a.getEndTime(), a.getStatus(),
                        a.getCreatedAt()))
                .toList();
        return PageResult.of(result.getTotal(), page, pageSize, list);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void onlineActivity(Long id, ActivityOnlineReq req) {
        requireActivityExists(id);
        MarketingActivity update = new MarketingActivity();
        update.setId(id);
        update.setStatus(1);
        if (req != null && req.startTime() != null) {
            update.setStartTime(req.startTime());
        }
        marketingActivityMapper.updateById(update);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void offlineActivity(Long id) {
        requireActivityExists(id);
        MarketingActivity update = new MarketingActivity();
        update.setId(id);
        update.setStatus(3);
        marketingActivityMapper.updateById(update);
    }

    /** 请求 → 优惠券模板实体（07 §2.8 可写列）。 */
    private void applyCouponTemplate(CouponTemplate entity, CouponTemplateReq req) {
        entity.setName(req.name());
        entity.setType(req.type());
        entity.setValue(req.value());
        entity.setMinAmount(req.minAmount());
        entity.setScopeType(req.scopeType());
        entity.setScopeId(req.scopeId());
        entity.setTotalCount(req.totalCount());
        entity.setPerUserLimit(req.perUserLimit());
        entity.setValidDays(req.validDays());
        entity.setValidFrom(req.validFrom());
        entity.setValidUntil(req.validUntil());
        entity.setSponsorType(req.sponsorType());
        entity.setStatus(req.status());
    }

    /** 请求 → 营销活动实体（07 §2.8 可写列）。 */
    private void applyActivity(MarketingActivity entity, ActivityReq req) {
        entity.setName(req.name());
        entity.setType(req.type());
        entity.setBanner(req.banner());
        entity.setRuleJson(req.ruleJson());
        entity.setStartTime(req.startTime());
        entity.setEndTime(req.endTime());
        entity.setStatus(req.status());
    }

    /** 校验活动存在，不存在抛 10002 兜底。 */
    private void requireActivityExists(Long id) {
        if (marketingActivityMapper.selectById(id) == null) {
            throw new ParamException("营销活动不存在: " + id);
        }
    }
}
