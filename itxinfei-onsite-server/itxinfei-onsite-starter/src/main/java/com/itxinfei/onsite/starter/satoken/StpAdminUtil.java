/**
 * 作者：心飞为你飞
 * 主页：https://gitee.com/itxinfei
 * 仓库：https://gitee.com/itxinfei/onsite
 * 描述：运营端 Sa-Token 多账号体系工具（13 §16.1 / Sa-Token 多账号模式）。
 */
package com.itxinfei.onsite.starter.satoken;

import cn.dev33.satoken.SaManager;
import cn.dev33.satoken.stp.StpLogic;

/**
 * 运营端 Sa-Token 多账号体系工具（13 §16.1 / Sa-Token 多账号模式）。
 *
 * <p>独立 {@link StpLogic}(type="admin")，与 C 端默认 {@code StpUtil}、商户端
 * {@code StpMerchantUtil} 的 token 互不干扰；运营端登录/登出/鉴权全走本工具，
 * Controller 侧用 {@code @SaCheckLogin(type = "admin")} 校验。
 *
 * <p>loginId = sys_user.id；RBAC 角色/权限经 admin 模块 {@code AdminStpInterfaceImpl} 加载。
 *
 * <p><b>下沉说明</b>：运营端接口分散在 order / catalog / ticket 等业务模块
 * （08 §5.5-§5.10 按域归属），若本工具留在 {@code itxinfei-onsite-admin}，这些模块须反向依赖 admin；
 * 而 admin 后续 S2/S3 需引用 OrderApi/MerchantApi（45 §8 O-68），将形成循环依赖。
 * 故置于基础设施层 {@code itxinfei-onsite-starter}，各模块共用同一 StpLogic 实例，
 * RBAC 实现仍归 admin 模块（按 loginType 过滤，与本工具位置无关）。
 *
 * @author itxinfei-onsite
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
