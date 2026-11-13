package com.xinfei.xfdj.starter.satoken;

import cn.dev33.satoken.interceptor.SaInterceptor;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

/**
 * Sa-Token 配置：注册全局拦截器。
 * Week1 仅完成装配（启动无报错）；按端（user/therapist/merchant/admin）的路由鉴权规则
 * 在 Week2 认证模块落地时在此追加 StpUtil 校验与多端 StpLogic 拆分。
 *
 * @author xfdj
 * @since 1.0.0
 */
@Configuration
public class SaTokenConfig implements WebMvcConfigurer {

    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        registry.addInterceptor(new SaInterceptor())
                .addPathPatterns("/**")
                // 支付回调由签名/幂等机制保证安全，无需登录态（08 §7 回调契约）
                .excludePathPatterns("/api/v1/common/callback/**");
    }
}
