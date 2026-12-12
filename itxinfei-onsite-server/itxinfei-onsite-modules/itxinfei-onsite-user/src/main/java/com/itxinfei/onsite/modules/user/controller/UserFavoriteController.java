/**
 * 作者：心飞为你飞
 * 主页：https://gitee.com/itxinfei
 * 仓库：https://gitee.com/itxinfei/onsite
 * 描述：C 端技师收藏接口（08 §2.9 收藏 toggle/list）。
 */
package com.itxinfei.onsite.modules.user.controller;

import java.util.List;

import cn.dev33.satoken.annotation.SaCheckLogin;
import cn.dev33.satoken.stp.StpUtil;
import com.itxinfei.onsite.common.web.R;
import com.itxinfei.onsite.modules.user.dto.FavoriteToggleReq;
import com.itxinfei.onsite.modules.user.dto.FavoriteToggleResp;
import com.itxinfei.onsite.modules.user.dto.UserFavoriteResp;
import com.itxinfei.onsite.modules.user.service.UserFavoriteService;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * C 端技师收藏接口（08 §2.9 收藏 toggle/list）。
 *
 * <p>Controller 薄：参数校验 + 调 Service + 组装返回，业务逻辑全在 Service。
 * 均需登录态（@SaCheckLogin）；ID 出参转 String（AGENTS §3.8）。
 *
 * @author itxinfei-onsite
 * @since 1.0.0
 */
@Tag(name = "C 端个人中心-技师收藏")
@RestController
@RequestMapping("/api/v1/user/favorite")
public class UserFavoriteController {

    private final UserFavoriteService userFavoriteService;

    public UserFavoriteController(UserFavoriteService userFavoriteService) {
        this.userFavoriteService = userFavoriteService;
    }

    /** 收藏/取消收藏技师，返回切换后的收藏态。 */
    @PostMapping("/toggle")
    @SaCheckLogin
    public R<FavoriteToggleResp> toggle(@Valid @RequestBody FavoriteToggleReq req) {
        long userId = StpUtil.getLoginIdAsLong();
        return R.ok(userFavoriteService.toggle(userId, req.therapistId()));
    }

    /** 我的收藏技师列表。 */
    @GetMapping("/list")
    @SaCheckLogin
    public R<List<UserFavoriteResp>> list() {
        long userId = StpUtil.getLoginIdAsLong();
        return R.ok(userFavoriteService.list(userId));
    }
}
