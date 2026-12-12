/**
 * 作者：心飞为你飞
 * 主页：https://gitee.com/itxinfei
 * 仓库：https://gitee.com/itxinfei/onsite
 * 描述：用户浏览足迹服务实现（08 §2.9 足迹 list/report/delete）。
 */
package com.itxinfei.onsite.modules.user.service.impl;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.itxinfei.onsite.common.error.ParamException;
import com.itxinfei.onsite.common.error.SystemErrorCode;
import com.itxinfei.onsite.infrastructure.config.ConfigService;
import com.itxinfei.onsite.modules.user.dto.FootprintReportReq;
import com.itxinfei.onsite.modules.user.dto.FootprintResp;
import com.itxinfei.onsite.modules.user.entity.UserFootprint;
import com.itxinfei.onsite.modules.user.mapper.UserFootprintMapper;
import com.itxinfei.onsite.modules.user.service.UserFootprintService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * 用户浏览足迹服务实现（08 §2.9 足迹 list/report/delete）。
 *
 * <p>上报幂等：以 {@code userId+type+targetId+date} 为键，同日重复上报同一对象仅更新
 * 时长/来源，不重复建行；列表按 35 #53 {@code user.footprint_retention_days} 过滤过期记录。
 *
 * @author itxinfei-onsite
 * @since 1.0.0
 */
@Service
public class UserFootprintServiceImpl implements UserFootprintService {

    /** 足迹保留天数参数键（35 §3.15 #53）。 */
    private static final String FOOTPRINT_RETENTION_KEY = "user.footprint_retention_days";

    /** 足迹保留天数兜底默认值（08 §2.9「30 天 TTL」明文）。 */
    private static final int FOOTPRINT_RETENTION_DEFAULT = 30;

    private final UserFootprintMapper userFootprintMapper;
    private final ConfigService configService;

    public UserFootprintServiceImpl(UserFootprintMapper userFootprintMapper, ConfigService configService) {
        this.userFootprintMapper = userFootprintMapper;
        this.configService = configService;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void report(Long userId, FootprintReportReq req) {
        LocalDateTime now = LocalDateTime.now();
        LocalDate today = now.toLocalDate();
        // 幂等键 userId+type+targetId+date：查当日同对象是否已有足迹
        UserFootprint existing = userFootprintMapper.selectOne(new LambdaQueryWrapper<UserFootprint>()
                .eq(UserFootprint::getUserId, userId)
                .eq(UserFootprint::getType, req.type())
                .eq(UserFootprint::getTargetId, req.targetId())
                .ge(UserFootprint::getViewedAt, LocalDateTime.of(today, LocalTime.MIN))
                .le(UserFootprint::getViewedAt, LocalDateTime.of(today, LocalTime.MAX))
                .orderByDesc(UserFootprint::getViewedAt)
                .last("LIMIT 1"));
        if (existing != null) {
            // 同日重复上报：更新时长与来源，保留首次浏览时间
            UserFootprint update = new UserFootprint();
            update.setId(existing.getId());
            update.setViewDuration(req.viewDuration());
            update.setSource(req.source());
            userFootprintMapper.updateById(update);
            return;
        }
        UserFootprint fp = new UserFootprint();
        fp.setUserId(userId);
        fp.setType(req.type());
        fp.setTargetId(req.targetId());
        fp.setViewDuration(req.viewDuration());
        fp.setSource(req.source());
        fp.setViewedAt(now);
        userFootprintMapper.insert(fp);
    }

    @Override
    public IPage<FootprintResp> list(Long userId, Integer type, long pageNum, long pageSize) {
        int retentionDays = configService.getInt(FOOTPRINT_RETENTION_KEY, FOOTPRINT_RETENTION_DEFAULT);
        LocalDateTime cutoff = LocalDateTime.now().minusDays(retentionDays);
        LambdaQueryWrapper<UserFootprint> wrapper = new LambdaQueryWrapper<UserFootprint>()
                .eq(UserFootprint::getUserId, userId)
                .ge(UserFootprint::getViewedAt, cutoff)
                .orderByDesc(UserFootprint::getViewedAt);
        if (type != null) {
            wrapper.eq(UserFootprint::getType, type);
        }
        Page<UserFootprint> page = userFootprintMapper.selectPage(new Page<>(pageNum, pageSize), wrapper);
        return page.convert(this::toResp);
    }

    @Override
    public void delete(Long userId, Long id) {
        UserFootprint fp = userFootprintMapper.selectOne(new LambdaQueryWrapper<UserFootprint>()
                .eq(UserFootprint::getId, id)
                .eq(UserFootprint::getUserId, userId)
                .last("LIMIT 1"));
        if (fp == null) {
            // 足迹不存在或不属于本人：24 无足迹专用码，走 ParamException(10002) 通用兜底（同 ticket 范式）
            throw new ParamException("足迹不存在");
        }
        userFootprintMapper.deleteById(id);
    }

    private FootprintResp toResp(UserFootprint fp) {
        return new FootprintResp(
                String.valueOf(fp.getId()),
                fp.getType(),
                String.valueOf(fp.getTargetId()),
                fp.getViewDuration(),
                fp.getSource(),
                fp.getViewedAt()
        );
    }
}
