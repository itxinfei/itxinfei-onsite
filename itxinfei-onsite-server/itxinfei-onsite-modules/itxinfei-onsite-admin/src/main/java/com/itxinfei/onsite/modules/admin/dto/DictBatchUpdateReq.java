/**
 * 作者：心飞为你飞
 * 主页：https://gitee.com/itxinfei
 * 仓库：https://gitee.com/itxinfei/onsite
 * 描述：字典批量更新请求（08 §5.11 PUT /api/v1/admin/sys/dict/{type}/batch）。
 */
package com.itxinfei.onsite.modules.admin.dto;

import java.util.List;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;

/**
 * 字典批量更新请求（08 §5.11 PUT /api/v1/admin/sys/dict/{type}/batch）。
 *
 * @author itxinfei-onsite
 * @since 1.0.0
 */
public record DictBatchUpdateReq(
        @NotEmpty(message = "字典项列表不能为空")
        @Valid
        List<DictItemReq> items
) {
}