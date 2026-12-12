/**
 * 作者：心飞为你飞
 * 主页：https://gitee.com/itxinfei
 * 仓库：https://gitee.com/itxinfei/onsite
 * 描述：操作审计服务实现（O-39① 应用侧异步写 audit_log，不引入 Kafka/Canal/ClickHouse）。
 */
package com.itxinfei.onsite.modules.admin.service.impl;

import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.time.LocalDateTime;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

import org.springframework.stereotype.Service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import tools.jackson.core.JacksonException;
import tools.jackson.databind.ObjectMapper;
import com.itxinfei.onsite.common.web.PageResult;
import com.itxinfei.onsite.modules.admin.dto.AuditLogResp;
import com.itxinfei.onsite.modules.admin.entity.AuditLog;
import com.itxinfei.onsite.modules.admin.error.AdminErrorCode;
import com.itxinfei.onsite.modules.admin.mapper.AuditLogMapper;
import com.itxinfei.onsite.starter.satoken.StpAdminUtil;
import com.itxinfei.onsite.modules.admin.service.AuditLogService;

import jakarta.annotation.PreDestroy;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

/**
 * 操作审计服务实现（O-39① 应用侧异步写 audit_log，不引入 Kafka/Canal/ClickHouse）。
 *
 * <p>record：请求线程内构建留痕（登录态/操作时间此刻定格），投递 admin 本地单线程池异步写库；
 * 连续两次失败落本地补偿文件＋error 告警（40010），不回传前端、不阻断主业务。
 * query：多维筛选分页（33 §8.4.1），created_at 倒序。
 *
 * @author itxinfei-onsite
 * @since 1.0.0
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class AuditLogServiceImpl implements AuditLogService {

    /** 操作者类型：1 运营（本模块仅产生运营留痕）。 */
    private static final int OPERATOR_TYPE_ADMIN = 1;

    /** 异步写库连续失败时的本地补偿文件（JSON Lines，待人工/定时回放）。 */
    private static final String COMPENSATION_FILE = "logs/audit-compensation.jsonl";

    private final AuditLogMapper auditLogMapper;
    private final ObjectMapper objectMapper;

    /** admin 本地单线程异步写池（守护线程，不阻塞 JVM 退出；不启用共享层 @EnableAsync）。 */
    private final ExecutorService auditExecutor = Executors.newSingleThreadExecutor(r -> {
        Thread t = new Thread(r, "admin-audit-writer");
        t.setDaemon(true);
        return t;
    });

    @Override
    public PageResult<AuditLogResp> query(Integer operatorType, Long operatorId, String action,
                                          String targetType, String targetId, String ip,
                                          LocalDateTime startTime, LocalDateTime endTime,
                                          int page, int pageSize) {
        LambdaQueryWrapper<AuditLog> wrapper = new LambdaQueryWrapper<AuditLog>()
                .eq(operatorType != null, AuditLog::getOperatorType, operatorType)
                .eq(operatorId != null, AuditLog::getOperatorId, operatorId)
                .eq(action != null && !action.isBlank(), AuditLog::getAction, action)
                .eq(targetType != null && !targetType.isBlank(), AuditLog::getTargetType, targetType)
                .eq(targetId != null && !targetId.isBlank(), AuditLog::getTargetId, targetId)
                .like(ip != null && !ip.isBlank(), AuditLog::getIp, ip)
                .ge(startTime != null, AuditLog::getCreatedAt, startTime)
                .le(endTime != null, AuditLog::getCreatedAt, endTime)
                .orderByDesc(AuditLog::getCreatedAt);
        Page<AuditLog> result = auditLogMapper.selectPage(new Page<>(page, pageSize), wrapper);
        List<AuditLogResp> list = result.getRecords().stream()
                .map(a -> new AuditLogResp(
                        String.valueOf(a.getId()),
                        a.getOperatorType(),
                        String.valueOf(a.getOperatorId()),
                        a.getAction(),
                        a.getTargetType(),
                        a.getTargetId(),
                        a.getIp(),
                        a.getCreatedAt()))
                .toList();
        return PageResult.of(result.getTotal(), page, pageSize, list);
    }

    @Override
    public void record(String action, String targetType, String targetId, Object requestBody,
                       String ip, String userAgent) {
        try {
            // 登录态与操作时间在请求线程定格：异步线程无 Sa-Token 上下文，且写库延迟不应改变操作时间
            AuditLog entry = new AuditLog();
            entry.setOperatorType(OPERATOR_TYPE_ADMIN);
            entry.setOperatorId(StpAdminUtil.getLoginIdAsLong());
            entry.setAction(action);
            entry.setTargetType(targetType);
            entry.setTargetId(targetId);
            entry.setIp(ip);
            entry.setUserAgent(userAgent);
            entry.setRequestBody(requestBody == null ? null : toJson(requestBody));
            entry.setCreatedAt(LocalDateTime.now());
            auditExecutor.submit(() -> writeWithRetry(entry));
        } catch (Exception e) {
            log.error("[AUDIT] 留痕构建失败 code={} action={}",
                    AdminErrorCode.AUDIT_LOG_TIMEOUT.getCode(), action, e);
        }
    }

    /** 异步写库：首次失败重试一次，再失败落补偿文件＋告警（40010）。 */
    private void writeWithRetry(AuditLog entry) {
        try {
            auditLogMapper.insert(entry);
            return;
        } catch (Exception first) {
            log.warn("[AUDIT] 首次写入失败，重试一次 action={} targetId={}",
                    entry.getAction(), entry.getTargetId(), first);
        }
        try {
            auditLogMapper.insert(entry);
        } catch (Exception second) {
            log.error("[AUDIT] 审计日志写入失败 code={} action={} targetId={}，落本地补偿文件",
                    AdminErrorCode.AUDIT_LOG_TIMEOUT.getCode(), entry.getAction(), entry.getTargetId(), second);
            compensate(entry);
        }
    }

    /** 补偿：追加一行 JSON 到本地文件（append-only，回放去重由后续定时任务负责）。 */
    private void compensate(AuditLog entry) {
        try {
            Path path = Path.of(COMPENSATION_FILE);
            if (path.getParent() != null) {
                Files.createDirectories(path.getParent());
            }
            Files.writeString(path, toJson(entry) + System.lineSeparator(),
                    StandardOpenOption.CREATE, StandardOpenOption.APPEND);
        } catch (Exception e) {
            log.error("[AUDIT] 补偿文件写入失败 code={} action={}，审计留痕丢失",
                    AdminErrorCode.AUDIT_LOG_TIMEOUT.getCode(), entry.getAction(), e);
        }
    }

    @PreDestroy
    public void shutdown() {
        auditExecutor.shutdown();
    }

    /** 序列化为 JSON 字符串。 */
    private String toJson(Object obj) {
        try {
            return objectMapper.writeValueAsString(obj);
        } catch (JacksonException e) {
            throw new IllegalStateException("JSON 序列化失败", e);
        }
    }
}