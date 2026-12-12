/**
 * 作者：心飞为你飞
 * 主页：https://gitee.com/itxinfei
 * 仓库：https://gitee.com/itxinfei/onsite
 * 描述：C 端浏览足迹接口（08 §2.9 足迹 list/report/delete）。
 */
package com.itxinfei.onsite.modules.user.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import cn.dev33.satoken.annotation.SaCheckLogin;
import cn.dev33.satoken.stp.StpUtil;
import com.itxinfei.onsite.common.web.R;
import com.itxinfei.onsite.modules.user.dto.FootprintReportReq;
import com.itxinfei.onsite.modules.user.dto.FootprintResp;
import com.itxinfei.onsite.modules.user.service.UserFootprintService;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * C 端浏览足迹接口（08 §2.9 足迹 list/report/delete）。
 *
 * <p>Controller 薄：参数校验 + 调 Service + 组装返回，业务逻辑全在 Service。
 * 均需登录态（@SaCheckLogin）；ID 出参转 String（AGENTS §3.8）。
 *
 * @author itxinfei-onsite
 * @since 1.0.0
 */
@Tag(name = "C 端个人中心-浏览足迹")
@RestController
@RequestMapping("/api/v1/user/footprint")
public class UserFootprintController {

    private final UserFootprintService userFootprintService;

    public UserFootprintController(UserFootprintService userFootprintService) {
        this.userFootprintService = userFootprintService;
    }

    /** 足迹上报（G4：type=project/technician + targetId + 浏览时长秒，幂等）。 */
    @PostMapping
    @SaCheckLogin
    public R<Void> report(@Valid @RequestBody FootprintReportReq req) {
        long userId = StpUtil.getLoginIdAsLong();
        userFootprintService.report(userId, req);
        return R.ok();
    }

    /** 足迹列表（分页 · 30 天 · 支持按类型过滤 project/technician）。 */
    @GetMapping("/list")
    @SaCheckLogin
    public R<IPage<FootprintResp>> list(@RequestParam(required = false) Integer type,
                                        @RequestParam(defaultValue = "1") long pageNum,
                                        @RequestParam(defaultValue = "10") long pageSize) {
        long userId = StpUtil.getLoginIdAsLong();
        return R.ok(userFootprintService.list(userId, type, pageNum, pageSize));
    }

    /** 删除单条足迹（G4：id 属于本人）。 */
    @DeleteMapping("/{id}")
    @SaCheckLogin
    public R<Void> delete(@PathVariable Long id) {
        long userId = StpUtil.getLoginIdAsLong();
        userFootprintService.delete(userId, id);
        return R.ok();
    }
}
