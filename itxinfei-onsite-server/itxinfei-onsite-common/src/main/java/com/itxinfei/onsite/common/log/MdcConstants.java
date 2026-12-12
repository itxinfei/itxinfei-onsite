/**
 * 作者：心飞为你飞
 * 主页：https://gitee.com/itxinfei
 * 仓库：https://gitee.com/itxinfei/onsite
 * 描述：MDC 键名常量。
 */
package com.itxinfei.onsite.common.log;

/**
 * MDC 键名常量。
 *
 * @author itxinfei-onsite
 * @since 1.0.0
 */
public final class MdcConstants {

    /** 链路追踪 ID 在 MDC 与响应头中的键名（对齐 08 §1.3 traceId 字段）。 */
    public static final String TRACE_ID = "traceId";

    /** 上游透传 traceId 的请求/响应头。 */
    public static final String TRACE_ID_HEADER = "X-Trace-Id";

    private MdcConstants() {
    }
}
