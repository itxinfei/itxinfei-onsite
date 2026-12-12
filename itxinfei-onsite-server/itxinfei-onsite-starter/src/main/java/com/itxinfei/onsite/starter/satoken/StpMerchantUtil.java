/**
 * 作者：心飞为你飞
 * 主页：https://gitee.com/itxinfei
 * 仓库：https://gitee.com/itxinfei/onsite
 * 描述：商户端 Sa-Token 多账号体系工具（13 §16.1 / Sa-Token 多账号模式）。
 */
package com.itxinfei.onsite.starter.satoken;

import cn.dev33.satoken.SaManager;
import cn.dev33.satoken.stp.StpLogic;
import cn.dev33.satoken.stp.parameter.SaLogoutParameter;

/**
 * 商户端 Sa-Token 多账号体系工具（13 §16.1 / Sa-Token 多账号模式）。
 *
 * <p>独立 {@link StpLogic}(type="merchant")，与 C 端默认 {@code StpUtil}、运营端
 * {@code StpAdminUtil} 的 token 互不干扰：商户端登录/登出/鉴权全走本工具；
 * Controller 侧可用 {@code @SaCheckLogin(type = "merchant")} 注解校验。
 *
 * <p>loginId = merchant_staff.id（子账号 ID）；商户归属（merchantId）登录后查 staff 获取。
 *
 * <p><b>下沉说明</b>：商户端代操作场景下，order / therapist / catalog 均需读取商户登录态
 * （08 §3 双主体鉴权、§4 商户端接口），若本工具留在 {@code itxinfei-onsite-merchant}，这些模块须反向
 * 依赖 merchant 内部包，违反模块边界（AGENTS §6.1）。故置于基础设施层 {@code itxinfei-onsite-starter}，
 * 与 {@link StpAdminUtil} 同构，各模块共用同一 StpLogic 实例。
 *
 * @author itxinfei-onsite
 * @since 1.0.0
 */
public final class StpMerchantUtil {

    public static final StpLogic stpLogic = new StpLogic("merchant");

    static {
        // 注册到 SaManager，使 @SaCheckLogin(type = "merchant") 注解可路由到本 Logic
        // Sa-Token 1.46 API：setStpLogic 已移除，改用 putStpLogic（javap 实测 SaManager 方法签名确认）
        SaManager.putStpLogic(stpLogic);
    }

    private StpMerchantUtil() {
    }

    /** 商户子账号登录。 */
    public static void login(Object id) {
        stpLogic.login(id);
    }

    /** 商户子账号登出。 */
    public static void logout() {
        stpLogic.logout();
    }

    /** 校验登录态，未登录抛异常。 */
    public static void checkLogin() {
        stpLogic.checkLogin();
    }

    /** 获取当前登录子账号 ID（long）。 */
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

    /** 按子账号 ID 踢下线。 */
    public static void kickout(Object loginId) {
        stpLogic.kickout(loginId, new SaLogoutParameter());
    }

    /**
     * 获取当前登录子账号所属商户 ID（登录时写入 Session）。
     *
     * <p>Controller 侧免查 DB 即可拿到商户归属边界。
     */
    public static Long getMerchantId() {
        return (Long) stpLogic.getSession().get("merchantId");
    }

    /** 登录后写入商户 ID 到 Session（供 {@link #getMerchantId()} 读取）。 */
    public static void setMerchantId(Long merchantId) {
        stpLogic.getSession().set("merchantId", merchantId);
    }
}
