/**
 * 作者：心飞为你飞
 * 主页：https://gitee.com/itxinfei
 * 仓库：https://gitee.com/itxinfei/onsite
 * 描述：运营端接口鉴权结构门禁（水平越权回归防护）。
 */
package com.itxinfei.onsite;

import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.List;

import cn.dev33.satoken.annotation.SaCheckLogin;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.config.BeanDefinition;
import org.springframework.context.annotation.ClassPathScanningCandidateComponentProvider;
import org.springframework.core.type.filter.AnnotationTypeFilter;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * 运营端接口鉴权结构门禁（水平越权回归防护）。
 *
 * <p>背景：运营端接口按业务域分散在 order / catalog / ticket 模块（08 §5.5-§5.10），
 * 历史实现曾统一误用 C 端默认登录态 {@code @SaCheckLogin}，导致任意 C 端用户可越权访问
 * 强制派单、财务看板、退款审核等运营接口（08 §1.2 口径为「运营账号独立 token」）。
 *
 * <p>本测试不启动 Spring 容器、不依赖数据库：扫描全部 {@code @RestController}，
 * 对类级路由前缀为 {@code /api/v1/admin} 的控制器，强制其每个 {@code @SaCheckLogin}
 * 的 {@code type} 必须为 {@code "admin"}。新增运营端 Controller 若漏指定 type，本测试即失败。
 *
 * <p>与 {@link OnsiteModulithTests} 同为静态结构门禁；运行时兜底由
 * {@code SaTokenConfig} 的全局 admin 前缀拦截提供（双保险）。
 *
 * @author itxinfei-onsite
 * @since 1.0.0
 */
class AdminApiAuthStructureTests {

    private static final String ADMIN_ROUTE_PREFIX = "/api/v1/admin";

    /** 预期运营端鉴权方法总数下限（9 个 Controller、29 处注解），防止扫描器静默失效。 */
    private static final int MIN_EXPECTED_CHECK_METHODS = 25;

    @Test
    void adminApisMustUseAdminLoginType() throws Exception {
        List<String> violations = new ArrayList<>();
        int checkedMethods = 0;

        ClassPathScanningCandidateComponentProvider scanner =
                new ClassPathScanningCandidateComponentProvider(false);
        scanner.addIncludeFilter(new AnnotationTypeFilter(RestController.class));

        for (BeanDefinition bd : scanner.findCandidateComponents("com.itxinfei.onsite.modules")) {
            Class<?> controller = Class.forName(bd.getBeanClassName());
            if (!isAdminController(controller)) {
                continue;
            }
            for (Method method : controller.getDeclaredMethods()) {
                SaCheckLogin annotation = method.getAnnotation(SaCheckLogin.class);
                if (annotation == null) {
                    continue;
                }
                checkedMethods++;
                if (!"admin".equals(annotation.type())) {
                    violations.add(controller.getSimpleName() + "#" + method.getName()
                            + " -> type=\"" + annotation.type() + "\"");
                }
            }
        }

        assertTrue(checkedMethods >= MIN_EXPECTED_CHECK_METHODS,
                "扫描到的运营端鉴权方法数异常偏少（" + checkedMethods + " < "
                        + MIN_EXPECTED_CHECK_METHODS + "），扫描器可能失效，需排查");
        assertTrue(violations.isEmpty(),
                "运营端接口必须使用 @SaCheckLogin(type = \"admin\")，违规项：" + violations);
    }

    /**
     * 判断控制器类级路由是否属于运营端前缀。
     *
     * <p>兼容 {@code @RequestMapping(value=...)} 与 {@code @RequestMapping(path=...)} 两种写法。
     */
    private boolean isAdminController(Class<?> controller) {
        RequestMapping mapping = controller.getAnnotation(RequestMapping.class);
        if (mapping == null) {
            return false;
        }
        String[] value = mapping.value().length > 0 ? mapping.value() : mapping.path();
        return value.length > 0 && value[0].startsWith(ADMIN_ROUTE_PREFIX);
    }
}
