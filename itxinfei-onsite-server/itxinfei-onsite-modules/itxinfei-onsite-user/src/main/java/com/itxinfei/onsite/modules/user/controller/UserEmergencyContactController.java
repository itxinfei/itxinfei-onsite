/**
 * 作者：心飞为你飞
 * 主页：https://gitee.com/itxinfei
 * 仓库：https://gitee.com/itxinfei/onsite
 * 描述：C 端安全中心-紧急联系人接口（08 §5.28 user/safety/emergency-contacts 5 接口，G2）。
 */
package com.itxinfei.onsite.modules.user.controller;

import java.util.List;

import cn.dev33.satoken.annotation.SaCheckLogin;
import cn.dev33.satoken.stp.StpUtil;
import com.itxinfei.onsite.common.web.R;
import com.itxinfei.onsite.modules.user.dto.EmergencyContactCreateReq;
import com.itxinfei.onsite.modules.user.dto.EmergencyContactResp;
import com.itxinfei.onsite.modules.user.dto.EmergencyContactUpdateReq;
import com.itxinfei.onsite.modules.user.service.EmergencyContactService;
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
 * C 端安全中心-紧急联系人接口（08 §5.28 user/safety/emergency-contacts 5 接口，G2）。
 *
 * <p>Controller 薄：参数校验 + 调 Service + 组装返回，业务逻辑全在 Service。
 * 均需登录态（@SaCheckLogin）；C 端不在 RBAC 权限点体系内（08 行1104 注，无 safety:* 映射）。
 *
 * @author itxinfei-onsite
 * @since 1.0.0
 */
@Tag(name = "C 端安全中心-紧急联系人")
@RestController
@RequestMapping("/api/v1/user/safety/emergency-contacts")
public class UserEmergencyContactController {

    private final EmergencyContactService emergencyContactService;

    public UserEmergencyContactController(EmergencyContactService emergencyContactService) {
        this.emergencyContactService = emergencyContactService;
    }

    /** 新增紧急联系人（上限 3 条，超限 10002 兜底·O-63 登记待补码）。 */
    @PostMapping
    @SaCheckLogin
    public R<String> create(@Valid @RequestBody EmergencyContactCreateReq req) {
        long userId = StpUtil.getLoginIdAsLong();
        return R.ok(String.valueOf(emergencyContactService.create(userId, req)));
    }

    /** 我的紧急联系人列表（展示仅姓名+关系+尾号脱敏，31 §7.1）。 */
    @GetMapping
    @SaCheckLogin
    public R<List<EmergencyContactResp>> list() {
        long userId = StpUtil.getLoginIdAsLong();
        return R.ok(emergencyContactService.list(userId));
    }

    /** 编辑联系人。 */
    @PutMapping("/{id}")
    @SaCheckLogin
    public R<Void> update(@PathVariable Long id, @Valid @RequestBody EmergencyContactUpdateReq req) {
        long userId = StpUtil.getLoginIdAsLong();
        emergencyContactService.update(userId, id, req);
        return R.ok();
    }

    /** 删除联系人（软删；删默认联系人需前端二次确认，09 §6.2.6）。 */
    @DeleteMapping("/{id}")
    @SaCheckLogin
    public R<Void> delete(@PathVariable Long id) {
        long userId = StpUtil.getLoginIdAsLong();
        emergencyContactService.delete(userId, id);
        return R.ok();
    }

    /** 设为默认联系人（每用户最多 1 条默认）。 */
    @PostMapping("/{id}/set-default")
    @SaCheckLogin
    public R<Void> setDefault(@PathVariable Long id) {
        long userId = StpUtil.getLoginIdAsLong();
        emergencyContactService.setDefault(userId, id);
        return R.ok();
    }
}
