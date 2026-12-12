/**
 * 作者：心飞为你飞
 * 主页：https://gitee.com/itxinfei
 * 仓库：https://gitee.com/itxinfei/onsite
 * 描述：Sa-Token 配置：注册全局拦截器与按端路由鉴权规则。
 */
package com.itxinfei.onsite.starter.satoken;

import cn.dev33.satoken.interceptor.SaInterceptor;
import cn.dev33.satoken.router.SaRouter;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

/**
 * Sa-Token 配置：注册全局拦截器与按端路由鉴权规则。
 *
 * <p>各端鉴权以方法级注解为准（C 端 {@code @SaCheckLogin}、商户端
 * {@code @SaCheckLogin(type="merchant")}、运营端 {@code @SaCheckLogin(type="admin")}）；
 * 本配置额外做<b>全局兜底</b>，防止后续新增 Controller 漏加注解导致越权：
 * <ul>
 *   <li>运营端前缀强制 admin 登录态（历史缺陷：order/catalog/ticket 模块的运营接口曾误用
 *       C 端默认登录态，见 45 §8 登记）；</li>
 *   <li>技师端前缀强制「双主体任一」登录态（08 §3：技师本人 therapist token，
 *       或商户 merchant token 代操作）。M1 收口 X-Therapist-Id 伪造越权（45 §8 O-78）。</li>
 * </ul>
 *
 * <p>免登录态排除项：各端登录/认证接口；技师入驻首步资质上传（尚无技师记录，
 * 允许匿名建草稿，见 TherapistOnboardingController）；支付回调（08 §7，签名/幂等保证安全）。
 *
 * @author itxinfei-onsite
 * @since 1.0.0
 */
@Configuration
public class SaTokenConfig implements WebMvcConfigurer {

    /** 运营端路由前缀（08 §1.1 版本前缀 /api/v1/{user|therapist|merchant|admin}）。 */
    private static final String ADMIN_PREFIX = "/api/v1/admin/**";

    /** 运营端登录接口：唯一免登录态的运营路由。 */
    private static final String ADMIN_LOGIN_PATH = "/api/v1/admin/auth/login";

    /** 技师端路由前缀。 */
    private static final String THERAPIST_PREFIX = "/api/v1/therapist/**";

    /** 技师端认证登录类接口：M1 未登录态可用（08 §3.1）。 */
    private static final String THERAPIST_AUTH_PREFIX = "/api/v1/therapist/auth/**";

    /** 技师入驻首步资质上传：允许匿名（无 therapist 记录时自动建草稿，见 45 §8 O-78 残余风险登记）。 */
    private static final String THERAPIST_QUALIFICATION_PATH = "/api/v1/therapist/onboarding/quality/**";

    /** 支付回调：由签名/幂等机制保证安全，无需登录态（08 §7 回调契约）。 */
    private static final String CALLBACK_PREFIX = "/api/v1/common/callback/**";

    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        // 运营端前缀强制 admin 登录态（纵深防御，与注解双保险）
        registry.addInterceptor(new SaInterceptor(router -> SaRouter
                        .match(ADMIN_PREFIX)
                        .notMatch(ADMIN_LOGIN_PATH)
                        .check(r -> StpAdminUtil.checkLogin())))
                .addPathPatterns("/**")
                .excludePathPatterns(CALLBACK_PREFIX);

        // 技师端前缀强制「双主体任一」登录态（08 §3 M1 双主体）
        registry.addInterceptor(new SaInterceptor(router -> SaRouter
                        .match(THERAPIST_PREFIX)
                        .notMatch(THERAPIST_AUTH_PREFIX)
                        .notMatch(THERAPIST_QUALIFICATION_PATH)
                        .check(r -> {
                            if (!StpTherapistUtil.stpLogic.isLogin()
                                    && !StpMerchantUtil.stpLogic.isLogin()) {
                                // 抛 Sa-Token 标准未登录异常（与 admin 兜底同口径）
                                StpTherapistUtil.checkLogin();
                            }
                        })))
                .addPathPatterns("/**")
                .excludePathPatterns(CALLBACK_PREFIX);
    }
}
