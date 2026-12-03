/**
 * 作者：心飞为你飞
 * 主页：https://gitee.com/itxinfei
 * 仓库：https://gitee.com/itxinfei/xfdj
 * 描述：技师工作台接口（08 §3.3）。
 */
package com.itxinfei.xfdj.modules.order.controller;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.itxinfei.xfdj.common.web.R;
import com.itxinfei.xfdj.modules.order.dto.WorkbenchResp;
import com.itxinfei.xfdj.modules.order.service.TherapistWorkbenchService;
import com.itxinfei.xfdj.modules.therapist.api.TherapistApi;
import com.itxinfei.xfdj.starter.satoken.TherapistContext;

/**
 * 技师工作台接口（08 §3.3）。
 *
 * <p>放 xfdj-order 模块：工作台数据源为 order 表（单量/收入/待办），
 * 与 TherapistOrderController 同理。
 *
 * @author xfdj
 * @since 1.0.0
 */
@RestController
@RequestMapping("/api/v1/therapist")
public class TherapistWorkbenchController {

    private final TherapistWorkbenchService workbenchService;
    private final TherapistApi therapistApi;
    private final TherapistContext therapistContext;

    public TherapistWorkbenchController(TherapistWorkbenchService workbenchService,
                                        TherapistApi therapistApi,
                                        TherapistContext therapistContext) {
        this.workbenchService = workbenchService;
        this.therapistApi = therapistApi;
        this.therapistContext = therapistContext;
    }

    /** 工作台数据（今日单量、收入、待办，08 §3.3）。 */
    @GetMapping("/workbench")
    public R<WorkbenchResp> workbench() {
        long therapistId = therapistContext.requireTherapistId();
        return R.ok(workbenchService.getWorkbench(therapistId));
    }

    /** 上线接单（online_status 0→1，08 §3.3）。 */
    @PostMapping("/online")
    public R<Void> online() {
        long therapistId = therapistContext.requireTherapistId();
        therapistApi.updateOnlineStatus(therapistId, 1);
        return R.ok();
    }

    /** 下线停止接单（online_status →0，08 §3.3）。 */
    @PostMapping("/offline")
    public R<Void> offline() {
        long therapistId = therapistContext.requireTherapistId();
        therapistApi.updateOnlineStatus(therapistId, 0);
        return R.ok();
    }
}