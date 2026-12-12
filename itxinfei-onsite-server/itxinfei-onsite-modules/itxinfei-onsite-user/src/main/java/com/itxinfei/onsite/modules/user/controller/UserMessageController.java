/**
 * 作者：心飞为你飞
 * 主页：https://gitee.com/itxinfei
 * 仓库：https://gitee.com/itxinfei/onsite
 * 描述：C 端消息 Tab 红点接口（08 §2.9 `GET /user/message/unread-count`）。
 */
package com.itxinfei.onsite.modules.user.controller;

import cn.dev33.satoken.annotation.SaCheckLogin;
import cn.dev33.satoken.stp.StpUtil;
import com.itxinfei.onsite.common.web.R;
import com.itxinfei.onsite.modules.user.service.NotificationService;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

/**
 * C 端消息 Tab 红点接口（08 §2.9 `GET /user/message/unread-count`）。
 *
 * <p>聚合口径（30 §9.9 消息中心）：全部 Tab 未读总数 = G14 五类站内通知未读数之和；
 * IM 会话未读 M1 置灰不计（im.phase1_scope=STUB，35 #23，M3 启用后并入）。
 * 复用通知域聚合，不重复建 Service。
 *
 * @author itxinfei-onsite
 * @since 1.0.0
 */
@Tag(name = "C 端个人中心-消息红点")
@RestController
@RequestMapping("/api/v1/user/message")
public class UserMessageController {

    private final NotificationService notificationService;

    public UserMessageController(NotificationService notificationService) {
        this.notificationService = notificationService;
    }

    /** 消息未读数（消息 Tab 红点；IM STUB 阶段=五类站内通知未读总数）。 */
    @GetMapping("/unread-count")
    @SaCheckLogin
    public R<Map<String, Long>> unreadCount() {
        long userId = StpUtil.getLoginIdAsLong();
        return R.ok(Map.of("total", notificationService.unreadCount(userId).total()));
    }
}
