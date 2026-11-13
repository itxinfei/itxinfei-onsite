package com.xinfei.xfdj.modules.admin.dto;

/**
 * 字典项（08 §5.11 GET /api/v1/admin/sys/dict/{type}）。
 *
 * <p>ID 出参序列化为 String（10 §2）。
 *
 * @author xfdj
 * @since 1.0.0
 */
public record SysDictResp(
        String id,
        String dictCode,
        String dictValue,
        Integer sortOrder,
        Integer isActive
) {
}