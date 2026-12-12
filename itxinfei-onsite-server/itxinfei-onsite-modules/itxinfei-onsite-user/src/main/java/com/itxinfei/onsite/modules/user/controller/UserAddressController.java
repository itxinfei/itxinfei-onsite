/**
 * 作者：心飞为你飞
 * 主页：https://gitee.com/itxinfei
 * 仓库：https://gitee.com/itxinfei/onsite
 * 描述：C 端地址簿接口（08 §2.9 地址簿 CRUD）。
 */
package com.itxinfei.onsite.modules.user.controller;

import java.util.List;

import cn.dev33.satoken.annotation.SaCheckLogin;
import cn.dev33.satoken.stp.StpUtil;
import com.itxinfei.onsite.common.web.R;
import com.itxinfei.onsite.modules.user.dto.UserAddressCreateReq;
import com.itxinfei.onsite.modules.user.dto.UserAddressResp;
import com.itxinfei.onsite.modules.user.dto.UserAddressUpdateReq;
import com.itxinfei.onsite.modules.user.service.UserAddressService;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * C 端地址簿接口（08 §2.9 地址簿 CRUD）。
 *
 * <p>Controller 薄：参数校验 + 调 Service + 组装返回，业务逻辑全在 Service。
 * 均需登录态（@SaCheckLogin）；ID 出参转 String（AGENTS §3.8）。
 *
 * @author itxinfei-onsite
 * @since 1.0.0
 */
@Tag(name = "C 端个人中心-地址簿")
@RestController
@RequestMapping("/api/v1/user/address")
public class UserAddressController {

    private final UserAddressService userAddressService;

    public UserAddressController(UserAddressService userAddressService) {
        this.userAddressService = userAddressService;
    }

    /** 地址簿列表（默认地址在前）。 */
    @GetMapping("/list")
    @SaCheckLogin
    public R<List<UserAddressResp>> list() {
        long userId = StpUtil.getLoginIdAsLong();
        return R.ok(userAddressService.list(userId));
    }

    /** 新建地址。 */
    @PostMapping("/create")
    @SaCheckLogin
    public R<String> create(@Valid @RequestBody UserAddressCreateReq req) {
        long userId = StpUtil.getLoginIdAsLong();
        return R.ok(String.valueOf(userAddressService.create(userId, req)));
    }

    /** 编辑地址（部分更新）。 */
    @PutMapping("/{id}")
    @SaCheckLogin
    public R<Void> update(@PathVariable Long id, @Valid @RequestBody UserAddressUpdateReq req) {
        long userId = StpUtil.getLoginIdAsLong();
        userAddressService.update(userId, id, req);
        return R.ok();
    }

    /** 删除地址。 */
    @DeleteMapping("/{id}")
    @SaCheckLogin
    public R<Void> delete(@PathVariable Long id) {
        long userId = StpUtil.getLoginIdAsLong();
        userAddressService.delete(userId, id);
        return R.ok();
    }

    /** 设为默认地址（G5 原子取消原默认 + 本条置默认）。 */
    @PostMapping("/{id}/set-default")
    @SaCheckLogin
    public R<Void> setDefault(@PathVariable Long id) {
        long userId = StpUtil.getLoginIdAsLong();
        userAddressService.setDefault(userId, id);
        return R.ok();
    }
}
