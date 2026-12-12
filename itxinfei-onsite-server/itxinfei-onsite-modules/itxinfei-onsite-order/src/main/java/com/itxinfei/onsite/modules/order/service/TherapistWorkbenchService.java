/**
 * 作者：心飞为你飞
 * 主页：https://gitee.com/itxinfei
 * 仓库：https://gitee.com/itxinfei/onsite
 * 描述：技师工作台领域服务（08 §3.3）。
 */
package com.itxinfei.onsite.modules.order.service;

import com.itxinfei.onsite.modules.order.dto.WorkbenchResp;

/**
 * 技师工作台领域服务（08 §3.3）。
 *
 * <p>放 itxinfei-onsite-order 模块：工作台核心数据（单量/收入/待办）来自 order 表，
 * order 模块已依赖 therapist，无循环依赖。
 *
 * @author itxinfei-onsite
 * @since 1.0.0
 */
public interface TherapistWorkbenchService {

    /**
     * 工作台数据汇总（08 §3.3 GET /api/v1/therapist/workbench）。
     *
     * @param therapistId 技师 ID
     * @return 今日/本月单量收入 + 待办 + 评分
     */
    WorkbenchResp getWorkbench(Long therapistId);
}