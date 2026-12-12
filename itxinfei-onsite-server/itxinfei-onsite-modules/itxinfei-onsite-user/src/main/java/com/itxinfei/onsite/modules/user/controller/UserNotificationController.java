/**
 * 作者：心飞为你飞
 * 主页：https://gitee.com/itxinfei
 * 仓库：https://gitee.com/itxinfei/onsite
 * 描述：C 端消息中心接口（08 §2.9 通知 3 接口：list/read-all/unread-count，G14）。
 */
package com.itxinfei.onsite.modules.user.controller;

import cn.dev33.satoken.annotation.SaCheckLogin;
import cn.dev33.satoken.stp.StpUtil;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.itxinfei.onsite.common.web.R;
import com.itxinfei.onsite.modules.user.dto.NotificationResp;
import com.itxinfei.onsite.modules.user.dto.NotificationUnreadCountResp;
import com.itxinfei.onsite.modules.user.service.NotificationService;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * C 端消息中心接口（08 §2.9 通知 3 接口：list/read-all/unread-count，G14）。
 *
 * <p>Controller 薄：参数校验 + 调 Service + 组装返回，业务逻辑全在 Service。
 * 均需登录态（@SaCheckLogin）；类型筛选口径 = G14 五类 1-5。
 *
 * @author itxinfei-onsite
 * @since 1.0.0
 */
@Tag(name = "C 端个人中心-消息中心")
@RestController
@RequestMapping("/api/v1/user/notification")
public class UserNotificationController {

    private final NotificationService notificationService;

    public UserNotificationController(NotificationService notificationService) {
        this.notificationService = notificationService;
    }

    /** 通知列表（G14：分页 · 类型筛选 [售后/系统/活动/工单/退款] · 已读/未读状态 · 跳转链接）。 */
    @GetMapping("/list")
    @SaCheckLogin
    public R<IPage<NotificationResp>> list(@RequestParam(required = false) Integer type,
                                           @RequestParam(defaultValue = "1") long pageNum,
                                           @RequestParam(defaultValue = "10") long pageSize) {
        long userId = StpUtil.getLoginIdAsLong();
        return R.ok(notificationService.list(userId, type, pageNum, pageSize));
    }

    /** 全部已读（G14：批量标记本人所有通知为已读）。 */
    @PutMapping("/read-all")
    @SaCheckLogin
    public R<Void> readAll() {
        long userId = StpUtil.getLoginIdAsLong();
        notificationService.readAll(userId);
        return R.ok();
    }

    /** 未读计数（G14：Tab 角标红点数字 · 各类型分组计数）。 */
    @GetMapping("/unread-count")
    @SaCheckLogin
    public R<NotificationUnreadCountResp> unreadCount() {
        long userId = StpUtil.getLoginIdAsLong();
        return R.ok(notificationService.unreadCount(userId));
    }
}
