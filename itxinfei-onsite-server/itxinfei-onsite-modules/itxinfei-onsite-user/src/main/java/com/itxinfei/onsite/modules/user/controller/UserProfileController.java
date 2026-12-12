/**
 * 作者：心飞为你飞
 * 主页：https://gitee.com/itxinfei
 * 仓库：https://gitee.com/itxinfei/onsite
 * 描述：C 端个人资料接口（08 §2.9 个人中心）。
 */
package com.itxinfei.onsite.modules.user.controller;

import cn.dev33.satoken.annotation.SaCheckLogin;
import cn.dev33.satoken.stp.StpUtil;
import com.itxinfei.onsite.common.web.R;
import com.itxinfei.onsite.modules.user.dto.ProfileUpdateReq;
import com.itxinfei.onsite.modules.user.dto.UserProfileResp;
import com.itxinfei.onsite.modules.user.service.UserProfileService;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * C 端个人资料接口（08 §2.9 个人中心）。
 *
 * <p>Controller 薄：参数校验 + 调 Service + 组装返回，业务逻辑全在 Service（java 规范分层）。
 * 均需登录态（@SaCheckLogin）。
 *
 * @author itxinfei-onsite
 * @since 1.0.0
 */
@Tag(name = "C 端个人中心")
@RestController
@RequestMapping("/api/v1/user/profile")
public class UserProfileController {

    private final UserProfileService userProfileService;

    public UserProfileController(UserProfileService userProfileService) {
        this.userProfileService = userProfileService;
    }

    /** 查询个人资料。 */
    @GetMapping
    @SaCheckLogin
    public R<UserProfileResp> getProfile() {
        long userId = StpUtil.getLoginIdAsLong();
        return R.ok(userProfileService.getProfile(userId));
    }

    /** 修改个人资料（昵称/头像/性别）。 */
    @PutMapping
    @SaCheckLogin
    public R<Void> updateProfile(@Valid @RequestBody ProfileUpdateReq req) {
        long userId = StpUtil.getLoginIdAsLong();
        userProfileService.updateProfile(userId, req);
        return R.ok();
    }
}
