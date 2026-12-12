/**
 * 作者：心飞为你飞
 * 主页：https://gitee.com/itxinfei
 * 仓库：https://gitee.com/itxinfei/onsite
 * 描述：分页返回体（08 §1.5）：total / pageNum / pageSize / list。
 */
package com.itxinfei.onsite.common.web;

import java.util.Collections;
import java.util.List;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 分页返回体（08 §1.5）：total / pageNum / pageSize / list。
 *
 * @param <T> 列表元素类型
 * @author itxinfei-onsite
 * @since 1.0.0
 */
@Getter
@AllArgsConstructor
public class PageResult<T> {

    /** 总条数。 */
    private final long total;

    /** 当前页码（从 1 开始）。 */
    private final long pageNum;

    /** 每页条数。 */
    private final long pageSize;

    /** 当前页数据。 */
    private final List<T> list;

    /**
     * 构造分页结果；空页统一返回空集合（13 §3.2 禁止 null 传播）。
     */
    public static <T> PageResult<T> of(long total, long pageNum, long pageSize, List<T> list) {
        return new PageResult<>(total, pageNum, pageSize, list == null ? Collections.emptyList() : list);
    }
}
