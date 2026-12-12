/**
 * 作者：心飞为你飞
 * 主页：https://gitee.com/itxinfei
 * 仓库：https://gitee.com/itxinfei/onsite
 * 描述：操作审计服务（08 §5.11 GET /sys/log/audit 查询；O-39① 应用侧异步写 audit_log）。
 */
package com.itxinfei.onsite.modules.admin.service;

import java.time.LocalDateTime;

import com.itxinfei.onsite.common.web.PageResult;
import com.itxinfei.onsite.modules.admin.dto.AuditLogResp;

/**
 * 操作审计服务（08 §5.11 GET /sys/log/audit 查询；O-39① 应用侧异步写 audit_log）。
 *
 * @author itxinfei-onsite
 * @since 1.0.0
 */
public interface AuditLogService {

    /** 多维筛选分页查询审计日志（33 §8.4.1，city_id 无对应列不承载）。 */
    PageResult<AuditLogResp> query(Integer operatorType, Long operatorId, String action,
                                   String targetType, String targetId, String ip,
                                   LocalDateTime startTime, LocalDateTime endTime,
                                   int page, int pageSize);

    /**
     * 异步留痕（线程池写 audit_log，连续失败落本地补偿文件＋告警，O-39①/40010）。
     * 操作人取当前 admin 登录态；requestBody 须由调用方脱敏（禁含密码/明文 PII）。
     */
    void record(String action, String targetType, String targetId, Object requestBody,
                String ip, String userAgent);
}