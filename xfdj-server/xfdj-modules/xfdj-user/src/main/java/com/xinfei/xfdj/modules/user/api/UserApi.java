package com.xinfei.xfdj.modules.user.api;

import com.xinfei.xfdj.modules.user.entity.User;

/**
 * 用户域对外 API（Spring Modulith 跨模块契约，13 §16.1）。
 *
 * <p>归 xfdj-user 模块暴露；xfdj-auth 等其他模块须经本接口操作用户，
 * 不得直接注入 {@code UserMapper}（AGENTS.md §6.1 模块所有权）。
 *
 * @author xfdj
 * @since 1.0.0
 */
public interface UserApi {

    /** 按 ID 查询用户。 */
    User getById(Long id);

    /** 按微信 openid 查询用户（uk_openid 唯一）。 */
    User getByOpenid(String openid);

    /** 按手机号查询用户（uk_mobile 唯一）。 */
    User getByMobile(String mobile);

    /** 新增用户（登录注册场景，应用侧生成雪花 ID）。 */
    void insert(User user);

    /** 按 ID 更新用户（非空字段更新）。 */
    void updateById(User user);
}
