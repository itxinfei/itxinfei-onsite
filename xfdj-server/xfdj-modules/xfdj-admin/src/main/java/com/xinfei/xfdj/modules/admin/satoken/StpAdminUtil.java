package com.xinfei.xfdj.modules.admin.satoken;

import cn.dev33.satoken.SaManager;
import cn.dev33.satoken.stp.StpLogic;

/**
 * 运营端 Sa-Token 多账号体系工具（13 §16.1 / Sa-Token 多账号模式）。
 *
 * <p>独立 {@link StpLogic}(type="admin")，与 C 端默认 {@code StpUtil}、商户端
 * {@code StpMerchantUtil} 的 token 互不干扰；运营端登录/登出/鉴权全走本工具，
 * Controller 侧用 {@code @SaCheckLogin(type = "admin")} 校验。
 *
 * <p>loginId = sys_user.id；RBAC 角色/权限经 {@code AdminStpInterfaceImpl} 加载。
 *
 * @author xfdj
 * @since 1.0.0
 */
public final class StpAdminUtil {

    public static final StpLogic stpLogic = new StpLogic("admin");

    static {
        // 注册到 SaManager，使 @SaCheckLogin(type = "admin") 注解可路由到本 Logic
        // Sa-Token 1.46 API：setStpLogic 已移除，改用 putStpLogic（同 StpMerchantUtil 范式）
        SaManager.putStpLogic(stpLogic);
    }

    private StpAdminUtil() {
    }

    /** 运营账号登录。 */
    public static void login(Object id) {
        stpLogic.login(id);
    }

    /** 运营账号登出。 */
    public static void logout() {
        stpLogic.logout();
    }

    /** 校验登录态，未登录抛异常。 */
    public static void checkLogin() {
        stpLogic.checkLogin();
    }

    /** 获取当前登录管理员 ID（long）。 */
    public static long getLoginIdAsLong() {
        return stpLogic.getLoginIdAsLong();
    }

    /** 获取当前 token 值。 */
    public static String getTokenValue() {
        return stpLogic.getTokenValue();
    }

    /** 获取 token 剩余有效期（秒）。 */
    public static long getTokenTimeout() {
        return stpLogic.getTokenTimeout();
    }
}