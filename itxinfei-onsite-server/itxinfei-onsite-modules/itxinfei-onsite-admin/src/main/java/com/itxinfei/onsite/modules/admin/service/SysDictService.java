/**
 * 作者：心飞为你飞
 * 主页：https://gitee.com/itxinfei
 * 仓库：https://gitee.com/itxinfei/onsite
 * 描述：数据字典服务（08 §5.11 /sys/dict/{type}、/sys/dict/{type}/batch）。
 */
package com.itxinfei.onsite.modules.admin.service;

import java.util.List;

import com.itxinfei.onsite.modules.admin.dto.DictBatchUpdateReq;
import com.itxinfei.onsite.modules.admin.dto.SysDictResp;

/**
 * 数据字典服务（08 §5.11 /sys/dict/{type}、/sys/dict/{type}/batch）。
 *
 * @author itxinfei-onsite
 * @since 1.0.0
 */
public interface SysDictService {

    /** 按类型查字典项（sort_order 升序，含 is_active 供管理端筛选）。 */
    List<SysDictResp> listByType(String dictType);

    /** 按 (dict_type, dict_code) 应用层 upsert 批量更新（不物理删除既有项）。 */
    void batchUpdate(String dictType, DictBatchUpdateReq req, String ip, String userAgent);
}