package com.xinfei.xfdj.modules.admin.dto;

import java.util.List;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;

/**
 * 字典批量更新请求（08 §5.11 PUT /api/v1/admin/sys/dict/{type}/batch）。
 *
 * @author xfdj
 * @since 1.0.0
 */
public record DictBatchUpdateReq(
        @NotEmpty(message = "字典项列表不能为空")
        @Valid
        List<DictItemReq> items
) {
}