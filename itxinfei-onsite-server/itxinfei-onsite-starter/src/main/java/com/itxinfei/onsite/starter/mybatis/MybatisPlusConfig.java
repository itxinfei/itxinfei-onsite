/**
 * 作者：心飞为你飞
 * 主页：https://gitee.com/itxinfei
 * 仓库：https://gitee.com/itxinfei/onsite
 * 描述：MyBatis-Plus 配置：分页插件（MySQL 方言）。
 */
package com.itxinfei.onsite.starter.mybatis;

import com.baomidou.mybatisplus.annotation.DbType;
import com.baomidou.mybatisplus.extension.plugins.MybatisPlusInterceptor;
import com.baomidou.mybatisplus.extension.plugins.inner.PaginationInnerInterceptor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * MyBatis-Plus 配置：分页插件（MySQL 方言）。
 * 雪花 ID、逻辑删除由 {@link BasePO} 注解与 application.yaml 全局配置承载。
 *
 * @author itxinfei-onsite
 * @since 1.0.0
 */
@Configuration
public class MybatisPlusConfig {

    /**
     * 内置插件链：当前仅分页拦截器，乐观锁/多租户等按域需求再追加。
     */
    @Bean
    public MybatisPlusInterceptor mybatisPlusInterceptor() {
        MybatisPlusInterceptor interceptor = new MybatisPlusInterceptor();
        interceptor.addInnerInterceptor(new PaginationInnerInterceptor(DbType.MYSQL));
        return interceptor;
    }
}
