/**
 * 作者：心飞为你飞
 * 主页：https://gitee.com/itxinfei
 * 仓库：https://gitee.com/itxinfei/onsite
 * 描述：字典项（08 §5.11 GET /api/v1/admin/sys/dict/{type}）。
 */
package com.itxinfei.onsite.modules.admin.dto;

/**
 * 字典项（08 §5.11 GET /api/v1/admin/sys/dict/{type}）。
 *
 * <p>ID 出参序列化为 String（10 §2）。
 *
 * @author itxinfei-onsite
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