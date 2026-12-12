/**
 * 作者：心飞为你飞
 * 主页：https://gitee.com/itxinfei
 * 仓库：https://gitee.com/itxinfei/onsite
 * 描述：站内通知服务实现（08 §2.9 通知 3 接口，G14 消息中心）。
 */
package com.itxinfei.onsite.modules.user.service.impl;

import java.time.LocalDateTime;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.itxinfei.onsite.modules.user.dto.NotificationResp;
import com.itxinfei.onsite.modules.user.dto.NotificationUnreadCountResp;
import com.itxinfei.onsite.modules.user.entity.Notification;
import com.itxinfei.onsite.modules.user.mapper.NotificationMapper;
import com.itxinfei.onsite.modules.user.service.NotificationService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * 站内通知服务实现（08 §2.9 通知 3 接口，G14 消息中心）。
 *
 * <p>范围严格限定 C 端用户视角：recipient_type=1（用户）；type 唯一口径 = G14 五类
 * （07 行900 权威 + 14.sql id120-124），非法类型值查询天然返回空集，不发明第六类。
 *
 * @author itxinfei-onsite
 * @since 1.0.0
 */
@Service
public class NotificationServiceImpl implements NotificationService {

    /** 接收方类型：1用户（07 行898；C 端接口仅消费该主体）。 */
    private static final int RECIPIENT_TYPE_USER = 1;

    /** 未读标记值。 */
    private static final int UNREAD = 0;

    /** 已读标记值。 */
    private static final int READ = 1;

    /** 通知类型数量（G14 五类：1-5）。 */
    private static final int TYPE_COUNT = 5;

    private final NotificationMapper notificationMapper;

    public NotificationServiceImpl(NotificationMapper notificationMapper) {
        this.notificationMapper = notificationMapper;
    }

    @Override
    public IPage<NotificationResp> list(Long userId, Integer type, long pageNum, long pageSize) {
        LambdaQueryWrapper<Notification> wrapper = new LambdaQueryWrapper<Notification>()
                .eq(Notification::getRecipientType, RECIPIENT_TYPE_USER)
                .eq(Notification::getRecipientId, userId)
                .orderByDesc(Notification::getCreatedAt);
        if (type != null) {
            wrapper.eq(Notification::getType, type);
        }
        Page<Notification> page = notificationMapper.selectPage(new Page<>(pageNum, pageSize), wrapper);
        return page.convert(this::toResp);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void readAll(Long userId) {
        notificationMapper.update(null, new LambdaUpdateWrapper<Notification>()
                .eq(Notification::getRecipientType, RECIPIENT_TYPE_USER)
                .eq(Notification::getRecipientId, userId)
                .eq(Notification::getIsRead, UNREAD)
                .set(Notification::getIsRead, READ)
                .set(Notification::getReadAt, LocalDateTime.now()));
    }

    @Override
    public NotificationUnreadCountResp unreadCount(Long userId) {
        List<Notification> unreadList = notificationMapper.selectList(new LambdaQueryWrapper<Notification>()
                .select(Notification::getType)
                .eq(Notification::getRecipientType, RECIPIENT_TYPE_USER)
                .eq(Notification::getRecipientId, userId)
                .eq(Notification::getIsRead, UNREAD));
        Map<String, Long> byType = new LinkedHashMap<>();
        long total = 0;
        for (Notification n : unreadList) {
            byType.merge(String.valueOf(n.getType()), 1L, Long::sum);
            total++;
        }
        // 五类 Tab 固定返回 1-5 键（无未读补 0），前端角标分组渲染免判空
        for (int t = 1; t <= TYPE_COUNT; t++) {
            byType.putIfAbsent(String.valueOf(t), 0L);
        }
        return new NotificationUnreadCountResp(total, byType);
    }

    private NotificationResp toResp(Notification n) {
        return new NotificationResp(
                String.valueOf(n.getId()),
                n.getType(),
                n.getTitle(),
                n.getBody(),
                n.getLink(),
                n.getIsRead(),
                n.getReadAt(),
                n.getCreatedAt()
        );
    }
}
