/**
 * 作者：心飞为你飞
 * 主页：https://gitee.com/itxinfei
 * 仓库：https://gitee.com/itxinfei/onsite
 * 描述：Spring Modulith 模块结构门禁（02 §9 验证项 #9）。
 */
package com.itxinfei.onsite;

import org.junit.jupiter.api.Test;
import org.springframework.modulith.core.ApplicationModules;

/**
 * Spring Modulith 模块结构门禁（02 §9 验证项 #9）。
 * <p>纯静态结构分析，不启动 Spring 容器、不依赖数据库：
 * 校验模块包边界与跨模块仅经 api 包访问的约定（13 §16.1）。
 * Week2 起业务模块挂载后，本测试自动成为结构回归门禁。
 */
class OnsiteModulithTests {

    private final ApplicationModules modules = ApplicationModules.of(OnsiteApplication.class);

    @Test
    void verifiesModularStructure() {
        modules.verify();
    }
}
