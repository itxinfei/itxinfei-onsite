package com.xinfei.xfdj;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * 心飞到家模块化单体唯一启动类（13 §16.1）。
 * 扫描根包 com.xinfei.xfdj，覆盖 common/starter/modules 全部组件。
 *
 * @author xfdj
 * @since 1.0.0
 */
@SpringBootApplication(scanBasePackages = "com.xinfei.xfdj")
public class XfdjApplication {

    public static void main(String[] args) {
        SpringApplication.run(XfdjApplication.class, args);
    }
}
