/**
 * 作者：心飞为你飞
 * 主页：https://gitee.com/itxinfei
 * 仓库：https://gitee.com/itxinfei/onsite
 * 描述：字典批量更新单项（08 §5.11 PUT /api/v1/admin/sys/dict/{type}/batch）。
 */
package com.itxinfei.onsite.modules.admin.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/**
 * 字典批量更新单项（08 §5.11 PUT /api/v1/admin/sys/dict/{type}/batch）。
 *
 * <p>按 (dict_type, dict_code) 应用层 upsert（sys_dict 无唯一键，DDL 仅 idx_type）；
 * 未出现在请求中的既有项不删除（M1 批量更新＝新增/改值，物理删除保护见 40015 待后续端点）。
 *
 * @author itxinfei-onsite
 * @since 1.0.0
 */
public record DictItemReq(
        @NotBlank(message = "字典编码不能为空")
        @Size(max = 32, message = "字典编码长度不能超过 32 位")
        String dictCode,

        @NotBlank(message = "字典值不能为空")
        @Size(max = 128, message = "字典值长度不能超过 128 位")
        String dictValue,

        Integer sortOrder,

        Integer isActive
) {
}