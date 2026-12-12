/**
 * 作者：心飞为你飞
 * 主页：https://gitee.com/itxinfei
 * 仓库：https://gitee.com/itxinfei/onsite
 * 描述：心飞到家模块化单体唯一启动类（13 §16.1）。
 */
package com.itxinfei.onsite;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

/**
 * 心飞到家模块化单体唯一启动类（13 §16.1）。
 * 扫描根包 com.itxinfei.onsite，覆盖 common/starter/modules 全部组件。
 *
 * <p>{@code @EnableScheduling}：M1 定时任务基建（派单超时兜底等，11 Week5），
 * M2 切换 XXL-Job 后可移除。
 *
 * @author itxinfei-onsite
 * @since 1.0.0
 */
@EnableScheduling
@SpringBootApplication(scanBasePackages = "com.itxinfei.onsite")
public class OnsiteApplication {
    public static void main(String[] args) {
        SpringApplication.run(OnsiteApplication.class, args);
    }
}
