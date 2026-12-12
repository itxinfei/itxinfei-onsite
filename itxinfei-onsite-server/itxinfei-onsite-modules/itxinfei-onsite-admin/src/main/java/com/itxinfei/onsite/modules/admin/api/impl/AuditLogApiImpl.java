/**
 * 作者：心飞为你飞
 * 主页：https://gitee.com/itxinfei
 * 仓库：https://gitee.com/itxinfei/onsite
 * 描述：AuditLogApi 实现：委托 AuditLogService，自动取 admin 登录态与请求上下文。
 */
package com.itxinfei.onsite.modules.admin.api.impl;

import org.springframework.stereotype.Service;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import com.itxinfei.onsite.modules.admin.api.AuditLogApi;
import com.itxinfei.onsite.modules.admin.service.AuditLogService;

/**
 * {@link AuditLogApi} 实现：委托 AuditLogService 异步留痕。
 *
 * <p>IP/UA 取当前请求上下文（非 Web 上下文为 null）；操作人由 AuditLogService
 * 内部取当前 admin 登录态（O-39①）。
 *
 * @author itxinfei-onsite
 * @since 1.0.0
 */
@Service
public class AuditLogApiImpl implements AuditLogApi {

    private final AuditLogService auditLogService;

    public AuditLogApiImpl(AuditLogService auditLogService) {
        this.auditLogService = auditLogService;
    }

    @Override
    public void record(String action, String targetType, String targetId, Object requestBody) {
        String ip = null;
        String userAgent = null;
        ServletRequestAttributes attrs =
                (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
        if (attrs != null) {
            ip = attrs.getRequest().getRemoteAddr();
            userAgent = attrs.getRequest().getHeader("User-Agent");
        }
        auditLogService.record(action, targetType, targetId, requestBody, ip, userAgent);
    }
}
