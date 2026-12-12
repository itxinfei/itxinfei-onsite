/**
 * 作者：心飞为你飞
 * 主页：https://gitee.com/itxinfei
 * 仓库：https://gitee.com/itxinfei/onsite
 * 描述：技师端安全中心-紧急联系人接口（08 §5.28 therapist/safety/emergency-contacts 5 接口，O-115 乙案）。
 */
package com.itxinfei.onsite.modules.therapist.controller;

import java.util.List;

import com.itxinfei.onsite.common.web.R;
import com.itxinfei.onsite.modules.therapist.dto.TherapistEmergencyContactCreateReq;
import com.itxinfei.onsite.modules.therapist.dto.TherapistEmergencyContactResp;
import com.itxinfei.onsite.modules.therapist.dto.TherapistEmergencyContactUpdateReq;
import com.itxinfei.onsite.modules.therapist.service.TherapistEmergencyContactService;
import com.itxinfei.onsite.starter.satoken.TherapistContext;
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
 * 技师端安全中心-紧急联系人接口（08 §5.28 {@code /api/v1/therapist/safety/emergency-contacts*} 5 接口）。
 *
 * <p>与 C 端同构、承载改 {@code therapist_emergency_contact}（O-115 乙案）。
 * Controller 薄：参数校验 + 调 Service + 组装返回；身份经 {@link TherapistContext}
 * 从 Sa-Token 会话取（O-78），不挂 RBAC 权限点（08 行1179 注 + 第 209 批用户裁定：留 M2）。
 *
 * @author itxinfei-onsite
 * @since 1.0.0
 */
@Tag(name = "技师端安全中心-紧急联系人")
@RestController
@RequestMapping("/api/v1/therapist/safety/emergency-contacts")
public class TherapistSafetyContactController {

    private final TherapistEmergencyContactService emergencyContactService;
    private final TherapistContext therapistContext;

    public TherapistSafetyContactController(TherapistEmergencyContactService emergencyContactService,
                                            TherapistContext therapistContext) {
        this.emergencyContactService = emergencyContactService;
        this.therapistContext = therapistContext;
    }

    /** 新增紧急联系人（上限 3 条，超限 10002 兜底·O-63 登记待补码）。 */
    @PostMapping
    public R<String> create(@Valid @RequestBody TherapistEmergencyContactCreateReq req) {
        long therapistId = therapistContext.requireTherapistId();
        return R.ok(String.valueOf(emergencyContactService.create(therapistId, req)));
    }

    /** 我的紧急联系人列表（展示仅姓名+关系+尾号脱敏）。 */
    @GetMapping
    public R<List<TherapistEmergencyContactResp>> list() {
        long therapistId = therapistContext.requireTherapistId();
        return R.ok(emergencyContactService.list(therapistId));
    }

    /** 编辑联系人。 */
    @PutMapping("/{id}")
    public R<Void> update(@PathVariable Long id, @Valid @RequestBody TherapistEmergencyContactUpdateReq req) {
        long therapistId = therapistContext.requireTherapistId();
        emergencyContactService.update(therapistId, id, req);
        return R.ok();
    }

    /** 删除联系人（软删；删默认联系人需前端二次确认）。 */
    @DeleteMapping("/{id}")
    public R<Void> delete(@PathVariable Long id) {
        long therapistId = therapistContext.requireTherapistId();
        emergencyContactService.delete(therapistId, id);
        return R.ok();
    }

    /** 设为默认联系人（每技师最多 1 条默认）。 */
    @PostMapping("/{id}/set-default")
    public R<Void> setDefault(@PathVariable Long id) {
        long therapistId = therapistContext.requireTherapistId();
        emergencyContactService.setDefault(therapistId, id);
        return R.ok();
    }
}
