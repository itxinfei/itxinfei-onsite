/**
 * 作者：心飞为你飞
 * 主页：https://gitee.com/itxinfei
 * 仓库：https://gitee.com/itxinfei/onsite
 * 描述：技师端 Sa-Token 多账号体系工具（13 §16.1 / Sa-Token 多账号模式；08 §3 M1 双主体）。
 */
package com.itxinfei.onsite.starter.satoken;

import cn.dev33.satoken.SaManager;
import cn.dev33.satoken.stp.StpLogic;

/**
 * 技师端 Sa-Token 多账号体系工具（13 §16.1 / Sa-Token 多账号模式；08 §3 M1 双主体）。
 *
 * <p>独立 {@link StpLogic}(type="therapist")，与 C 端默认 {@code StpUtil}、商户端
 * {@link StpMerchantUtil}、运营端 {@link StpAdminUtil} 的 token 互不干扰。
 *
 * <p><b>M1 双主体</b>（08 §3 章头拍板）：技师端接口接受两类登录态——
 * <ul>
 *   <li>技师本人：本工具 loginId = therapist.id；</li>
 *   <li>商户代操作：{@link StpMerchantUtil} 登录态 + 目标技师参数（归属校验见
 *       {@code TherapistContext}）。</li>
 * </ul>
 * 故 Controller 侧不用 {@code @SaCheckLogin(type="therapist")} 单主体注解，
 * 而由 {@link SaTokenConfig} 对 {@code /api/v1/therapist/**} 做「双主体任一」兜底。
 *
 * <p><b>下沉说明</b>：与 {@link StpMerchantUtil}/{@link StpAdminUtil} 同构，置于基础设施层
 * {@code itxinfei-onsite-starter}，therapist / order 模块共用同一 StpLogic 实例。
 *
 * @author itxinfei-onsite
 * @since 1.0.0
 */
public final class StpTherapistUtil {

    public static final StpLogic stpLogic = new StpLogic("therapist");

    static {
        // 注册到 SaManager，使 @SaCheckLogin(type = "therapist") 可路由到本 Logic（同 StpMerchantUtil 范式）
        SaManager.putStpLogic(stpLogic);
    }

    private StpTherapistUtil() {
    }

    /** 技师登录。 */
    public static void login(Object id) {
        stpLogic.login(id);
    }

    /** 技师登出。 */
    public static void logout() {
        stpLogic.logout();
    }

    /** 校验登录态，未登录抛异常。 */
    public static void checkLogin() {
        stpLogic.checkLogin();
    }

    /** 获取当前登录技师 ID（long）。 */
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
