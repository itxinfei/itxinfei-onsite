/**
 * 作者：心飞为你飞
 * 主页：https://gitee.com/itxinfei
 * 仓库：https://gitee.com/itxinfei/onsite
 * 描述：技师端身份鉴权结构门禁（X-Therapist-Id 伪造越权回归防护）。
 */
package com.itxinfei.onsite;

import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.List;

import com.itxinfei.onsite.starter.satoken.TherapistContext;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.config.BeanDefinition;
import org.springframework.context.annotation.ClassPathScanningCandidateComponentProvider;
import org.springframework.core.type.filter.AnnotationTypeFilter;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * 技师端身份鉴权结构门禁（X-Therapist-Id 伪造越权回归防护）。
 *
 * <p>背景：技师端 8 个业务 Controller 曾无登录态校验，身份直接取自请求头
 * {@code X-Therapist-Id}（任意人可伪造越权操作他人订单/资料，45 §8 O-78）。
 * 现身份统一由 {@link TherapistContext} 从 Sa-Token 会话解析（技师本人 token，
 * 或商户 token + 目标技师归属校验）。
 *
 * <p>本测试不启动 Spring 容器、不依赖数据库：扫描全部 {@code @RestController}，
 * 对类级前缀为 {@code /api/v1/therapist} 且非认证小节的控制器，强制其必须注入
 * {@link TherapistContext}（禁止退回静态 header 取值）。新增技师端 Controller 若漏注入，本测试即失败。
 *
 * <p>运行时兜底由 {@code SaTokenConfig} 的 therapist 前缀「双主体任一」拦截提供（双保险）。
 *
 * @author itxinfei-onsite
 * @since 1.0.0
 */
class TherapistApiAuthStructureTests {

    private static final String THERAPIST_ROUTE_PREFIX = "/api/v1/therapist";

    /** 认证小节：登录类接口免双主体注解，face-verify 走 method 级注解，故排除结构注入断言。 */
    private static final String THERAPIST_AUTH_PREFIX = "/api/v1/therapist/auth";

    /** 预期受检技师端业务 Controller 数下限（therapist 5 + order 4），防止扫描器静默失效。 */
    private static final int MIN_EXPECTED_CONTROLLERS = 8;

    @Test
    void therapistApisMustResolveIdentityFromContext() throws Exception {
        List<String> violations = new ArrayList<>();
        int checkedControllers = 0;

        ClassPathScanningCandidateComponentProvider scanner =
                new ClassPathScanningCandidateComponentProvider(false);
        scanner.addIncludeFilter(new AnnotationTypeFilter(RestController.class));

        for (BeanDefinition bd : scanner.findCandidateComponents("com.itxinfei.onsite.modules")) {
            Class<?> controller = Class.forName(bd.getBeanClassName());
            if (!isTherapistBusinessController(controller)) {
                continue;
            }
            checkedControllers++;
            if (!hasTherapistContextInjection(controller)) {
                violations.add(controller.getSimpleName());
            }
        }

        assertTrue(checkedControllers >= MIN_EXPECTED_CONTROLLERS,
                "扫描到的技师端业务 Controller 数异常偏少（" + checkedControllers + " < "
                        + MIN_EXPECTED_CONTROLLERS + "），扫描器可能失效，需排查");
        assertTrue(violations.isEmpty(),
                "技师端 Controller 必须注入 TherapistContext 解析身份（禁止静态 header 取值），违规项：" + violations);
    }

    /**
     * 判断是否为技师端业务控制器（前缀 /api/v1/therapist 且非 /auth）。
     *
     * <p>C 端浏览接口前缀为 /api/v1/user/therapist，不以本前缀开头，自然排除。
     */
    private boolean isTherapistBusinessController(Class<?> controller) {
        RequestMapping mapping = controller.getAnnotation(RequestMapping.class);
        if (mapping == null) {
            return false;
        }
        String[] value = mapping.value().length > 0 ? mapping.value() : mapping.path();
        if (value.length == 0) {
            return false;
        }
        String prefix = value[0];
        return prefix.startsWith(THERAPIST_ROUTE_PREFIX) && !prefix.startsWith(THERAPIST_AUTH_PREFIX);
    }

    /**
     * 是否注入 {@link TherapistContext}（字段或构造参数任一）。
     */
    private boolean hasTherapistContextInjection(Class<?> controller) {
        for (Field field : controller.getDeclaredFields()) {
            if (field.getType() == TherapistContext.class) {
                return true;
            }
        }
        for (java.lang.reflect.Constructor<?> constructor : controller.getDeclaredConstructors()) {
            for (Class<?> paramType : constructor.getParameterTypes()) {
                if (paramType == TherapistContext.class) {
                    return true;
                }
            }
        }
        return false;
    }
}
