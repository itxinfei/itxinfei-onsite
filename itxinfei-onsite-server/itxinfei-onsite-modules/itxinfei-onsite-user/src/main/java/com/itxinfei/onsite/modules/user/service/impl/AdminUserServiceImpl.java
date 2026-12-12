/**
 * 作者：心飞为你飞
 * 主页：https://gitee.com/itxinfei
 * 仓库：https://gitee.com/itxinfei/onsite
 * 描述：运营端用户管理服务实现（08 §5.3）。
 */
package com.itxinfei.onsite.modules.user.service.impl;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.itxinfei.onsite.common.error.ParamException;
import com.itxinfei.onsite.common.web.PageResult;
import com.itxinfei.onsite.modules.user.dto.AdminUserDetailResp;
import com.itxinfei.onsite.modules.user.dto.AdminUserListResp;
import com.itxinfei.onsite.modules.user.entity.User;
import com.itxinfei.onsite.modules.user.mapper.UserMapper;
import com.itxinfei.onsite.modules.user.service.AdminUserService;

/**
 * 运营端用户管理服务实现（08 §5.3）。
 *
 * <p>PII 脱敏：手机号前 3 + **** + 后 4（对齐全仓 maskMobile 范式）；
 * 身份证号不回传，仅以 realNameVerified 标识是否实名。冻结/解冻写 SLF4J 上下文日志留痕
 * （audit_log service 归 admin 模块，跨模块直调违反 AGENTS §6.1，故本模块用日志留痕，
 * 与 AdminOrderMonitorServiceImpl 同范式）。
 *
 * @author itxinfei-onsite
 * @since 1.0.0
 */
@Service
public class AdminUserServiceImpl implements AdminUserService {

    private static final Logger log = LoggerFactory.getLogger(AdminUserServiceImpl.class);

    private final UserMapper userMapper;

    public AdminUserServiceImpl(UserMapper userMapper) {
        this.userMapper = userMapper;
    }

    @Override
    public PageResult<AdminUserListResp> list(String keyword, Integer status, int page, int pageSize) {
        LambdaQueryWrapper<User> wrapper = new LambdaQueryWrapper<User>()
                .eq(status != null, User::getStatus, status)
                .and(keyword != null && !keyword.isBlank(), w -> w
                        .like(User::getMobile, keyword)
                        .or().like(User::getNickname, keyword)
                        .or().like(User::getRealName, keyword))
                .orderByDesc(User::getCreatedAt);
        Page<User> result = userMapper.selectPage(new Page<>(page, pageSize), wrapper);
        var list = result.getRecords().stream()
                .map(u -> new AdminUserListResp(
                        String.valueOf(u.getId()),
                        maskMobile(u.getMobile()),
                        u.getNickname(),
                        u.getRealName(),
                        u.getGender(),
                        u.getFaceVerify(),
                        u.getStatus(),
                        u.getCancelStatus(),
                        u.getRegisterCityId(),
                        u.getLastLoginAt(),
                        u.getCreatedAt()))
                .toList();
        return PageResult.of(result.getTotal(), page, pageSize, list);
    }

    @Override
    public AdminUserDetailResp detail(Long id) {
        User u = userMapper.selectById(id);
        if (u == null) {
            throw new ParamException("用户不存在");
        }
        // 订单数/累计消费依赖 OrderApi（O-68 未就绪），暂 0 占位，不发明跨域直连
        return new AdminUserDetailResp(
                String.valueOf(u.getId()),
                maskMobile(u.getMobile()),
                u.getNickname(),
                u.getAvatar(),
                u.getGender(),
                u.getRealName(),
                u.getIdCardNo() != null && !u.getIdCardNo().isBlank() ? 1 : 0,
                u.getFaceVerify(),
                u.getStatus(),
                u.getCancelStatus(),
                u.getRegisterCityId(),
                u.getFirstLoginAt(),
                u.getLastLoginAt(),
                u.getCreatedAt(),
                0,
                0L);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void changeStatus(Long id, Integer status) {
        if (status == null || (status != 0 && status != 1)) {
            throw new ParamException("用户状态非法（仅 0 禁用 / 1 正常）");
        }
        User existing = userMapper.selectById(id);
        if (existing == null) {
            throw new ParamException("用户不存在");
        }
        User update = new User();
        update.setId(id);
        update.setStatus(status);
        userMapper.updateById(update);
        // 敏感操作留痕（禁打印手机号/PII，仅记 ID 与状态变更）
        log.info("[运营端用户状态变更] userId={} {} -> {}", id, existing.getStatus(), status);
    }

    /** 手机号脱敏：前 3 + **** + 后 4（对齐全仓 maskMobile 范式），null/短串兜底。 */
    private String maskMobile(String mobile) {
        if (mobile == null || mobile.length() < 7) {
            return mobile;
        }
        return mobile.substring(0, 3) + "****" + mobile.substring(mobile.length() - 4);
    }
}
