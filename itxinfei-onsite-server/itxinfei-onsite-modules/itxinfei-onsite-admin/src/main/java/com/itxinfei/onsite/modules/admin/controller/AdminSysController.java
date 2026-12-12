/**
 * 作者：心飞为你飞
 * 主页：https://gitee.com/itxinfei
 * 仓库：https://gitee.com/itxinfei/onsite
 * 描述：运营端系统管理接口（08 §5.11，7 端点；第 8 端点 city/open 属城市配置后续分片）。
 */
package com.itxinfei.onsite.modules.admin.controller;

import java.time.LocalDateTime;
import java.util.List;

import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.itxinfei.onsite.common.web.PageResult;
import com.itxinfei.onsite.common.web.R;
import com.itxinfei.onsite.modules.admin.dto.AuditLogResp;
import com.itxinfei.onsite.modules.admin.dto.DictBatchUpdateReq;
import com.itxinfei.onsite.modules.admin.dto.RolePermissionAssignReq;
import com.itxinfei.onsite.modules.admin.dto.SysDictResp;
import com.itxinfei.onsite.modules.admin.dto.SysRoleListResp;
import com.itxinfei.onsite.modules.admin.dto.SysUserCreateReq;
import com.itxinfei.onsite.modules.admin.dto.SysUserListResp;
import com.itxinfei.onsite.modules.admin.service.AuditLogService;
import com.itxinfei.onsite.modules.admin.service.SysDictService;
import com.itxinfei.onsite.modules.admin.service.SysRoleService;
import com.itxinfei.onsite.modules.admin.service.SysUserService;

import cn.dev33.satoken.annotation.SaCheckLogin;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

/**
 * 运营端系统管理接口（08 §5.11，7 端点；第 8 端点 city/open 属城市配置后续分片）。
 *
 * <p>M1 简化：仅 {@code @SaCheckLogin(type="admin")} 校验登录态，按钮级
 * {@code @SaCheckPermission}（system:user/role/dict/audit-log）M2 补（同 AdminTicketController 范式）。
 * 写操作（建账号/分配权限/批量字典）异步留痕 audit_log（O-39①），IP/UA 于请求线程采集后传服务层。
 *
 * @author itxinfei-onsite
 * @since 1.0.0
 */
@Tag(name = "运营端-系统管理")
@RestController
@RequestMapping("/api/v1/admin/sys")
@RequiredArgsConstructor
public class AdminSysController {

    private final SysUserService sysUserService;
    private final SysRoleService sysRoleService;
    private final SysDictService sysDictService;
    private final AuditLogService auditLogService;

    /** 运营账号列表（keyword 模糊账号/姓名/手机号，status 精确）。 */
    @GetMapping("/user/list")
    @SaCheckLogin(type = "admin")
    public R<PageResult<SysUserListResp>> userList(@RequestParam(required = false) String keyword,
                                                   @RequestParam(required = false) Integer status,
                                                   @RequestParam(defaultValue = "1") int page,
                                                   @RequestParam(defaultValue = "20") int pageSize) {
        return R.ok(sysUserService.list(keyword, status, page, pageSize));
    }

    /** 创建运营账号（BCrypt 摘要＋角色绑定）。 */
    @PostMapping("/user/create")
    @SaCheckLogin(type = "admin")
    public R<String> userCreate(@Valid @RequestBody SysUserCreateReq req, HttpServletRequest request) {
        return R.ok(sysUserService.create(req, resolveIp(request), request.getHeader("User-Agent")));
    }

    /** 角色列表（含各角色已绑权限 ID，供权限树回显）。 */
    @GetMapping("/role/list")
    @SaCheckLogin(type = "admin")
    public R<List<SysRoleListResp>> roleList() {
        return R.ok(sysRoleService.list());
    }

    /** 分配角色权限（全量覆盖式，请求内重复 ID 归 40005）。 */
    @PutMapping("/role/{id}/permissions")
    @SaCheckLogin(type = "admin")
    public R<Void> assignPermissions(@PathVariable Long id,
                                     @Valid @RequestBody RolePermissionAssignReq req,
                                     HttpServletRequest request) {
        sysRoleService.assignPermissions(id, req, resolveIp(request), request.getHeader("User-Agent"));
        return R.ok();
    }

    /** 按类型查字典项（sort_order 升序，含 is_active 供管理端筛选）。 */
    @GetMapping("/dict/{type}")
    @SaCheckLogin(type = "admin")
    public R<List<SysDictResp>> dictList(@PathVariable String type) {
        return R.ok(sysDictService.listByType(type));
    }

    /** 批量更新字典（按 type+code 应用层 upsert，不物理删除既有项）。 */
    @PutMapping("/dict/{type}/batch")
    @SaCheckLogin(type = "admin")
    public R<Void> dictBatch(@PathVariable String type,
                             @Valid @RequestBody DictBatchUpdateReq req,
                             HttpServletRequest request) {
        sysDictService.batchUpdate(type, req, resolveIp(request), request.getHeader("User-Agent"));
        return R.ok();
    }

    /** 操作审计日志（多维筛选分页，created_at 倒序；33 §8.4.1）。 */
    @GetMapping("/log/audit")
    @SaCheckLogin(type = "admin")
    public R<PageResult<AuditLogResp>> auditLog(@RequestParam(required = false) Integer operatorType,
                                                @RequestParam(required = false) Long operatorId,
                                                @RequestParam(required = false) String action,
                                                @RequestParam(required = false) String targetType,
                                                @RequestParam(required = false) String targetId,
                                                @RequestParam(required = false) String ip,
                                                @RequestParam(required = false)
                                                @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss") LocalDateTime startTime,
                                                @RequestParam(required = false)
                                                @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss") LocalDateTime endTime,
                                                @RequestParam(defaultValue = "1") int page,
                                                @RequestParam(defaultValue = "20") int pageSize) {
        return R.ok(auditLogService.query(operatorType, operatorId, action, targetType, targetId, ip,
                startTime, endTime, page, pageSize));
    }

    /** 取客户端 IP（优先 X-Forwarded-For 首段，兜底 remoteAddr）。 */
    private String resolveIp(HttpServletRequest request) {
        String xff = request.getHeader("X-Forwarded-For");
        if (xff != null && !xff.isBlank()) {
            return xff.split(",")[0].trim();
        }
        return request.getRemoteAddr();
    }
}