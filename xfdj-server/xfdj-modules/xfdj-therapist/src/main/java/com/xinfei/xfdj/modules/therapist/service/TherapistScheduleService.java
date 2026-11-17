/**
 * 作者：心飞为你飞
 * 主页：https://gitee.com/itxinfei
 * 仓库：https://gitee.com/itxinfei/xfdj
 * 描述：技师排班领域服务（08 §3.6）。
 */
package com.xinfei.xfdj.modules.therapist.service;

import com.xinfei.xfdj.modules.therapist.dto.ScheduleBatchUpdateReq;
import com.xinfei.xfdj.modules.therapist.dto.ScheduleDayResp;
import com.xinfei.xfdj.modules.therapist.dto.ScheduleRestReq;

/**
 * 技师排班领域服务（08 §3.6）。
 *
 * <p>排班以「日 + 时段」为粒度，batch-update 为按日覆盖语义。
 * 时段冲突由 uk_therapist_slot 唯一键兜底，业务层预先校验区间相交。
 *
 * @author xfdj
 * @since 1.0.0
 */
public interface TherapistScheduleService {

    /**
     * 查询某日排班（08 §3.6 GET /schedule?date=）。
     *
     * @param therapistId 技师 ID
     * @param date        日期 yyyy-MM-dd
     * @return 当日全部时段（按开始时间升序）
     */
    ScheduleDayResp getSchedules(Long therapistId, String date);

    /**
     * 批量设置排班（08 §3.6 POST /schedule/batch-update，按日覆盖）。
     *
     * @param therapistId 技师 ID
     * @param req         日期 + 时段列表
     */
    void batchUpdate(Long therapistId, ScheduleBatchUpdateReq req);

    /**
     * 设置休息（08 §3.6 POST /schedule/rest，批量清空指定日期排班）。
     *
     * @param therapistId 技师 ID
     * @param req         休息日期列表
     */
    void rest(Long therapistId, ScheduleRestReq req);
}