/**
 * 作者：心飞为你飞
 * 主页：https://gitee.com/itxinfei
 * 仓库：https://gitee.com/itxinfei/onsite
 * 描述：traceId 过滤器：上游透传则沿用，否则生成；写入 MDC 供日志与统一返回体使用，响应头回写，请求结束清理。
 */
package com.itxinfei.onsite.common.web;

import java.io.IOException;
import java.util.UUID;

import com.itxinfei.onsite.common.log.MdcConstants;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.slf4j.MDC;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;
import org.springframework.web.filter.OncePerRequestFilter;

/**
 * traceId 过滤器：上游透传则沿用，否则生成；写入 MDC 供日志与统一返回体使用，响应头回写，请求结束清理。
 *
 * @author itxinfei-onsite
 * @since 1.0.0
 */
@Component
@Order(Ordered.HIGHEST_PRECEDENCE)
public class TraceIdFilter extends OncePerRequestFilter {

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response,
                                    FilterChain filterChain) throws ServletException, IOException {
        String traceId = request.getHeader(MdcConstants.TRACE_ID_HEADER);
        if (!StringUtils.hasText(traceId)) {
            traceId = UUID.randomUUID().toString().replace("-", "");
        }
        MDC.put(MdcConstants.TRACE_ID, traceId);
        response.setHeader(MdcConstants.TRACE_ID_HEADER, traceId);
        try {
            filterChain.doFilter(request, response);
        } finally {
            MDC.remove(MdcConstants.TRACE_ID);
        }
    }
}
