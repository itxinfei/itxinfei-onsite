/**
 * 作者：心飞为你飞
 * 主页：https://gitee.com/itxinfei
 * 仓库：https://gitee.com/itxinfei/onsite
 * 描述：系统配置服务（35 §2 服务层）。
 */
package com.itxinfei.onsite.infrastructure.config;

import java.math.BigDecimal;
import java.util.List;

import com.itxinfei.onsite.infrastructure.config.vo.ConfigItemVO;

/**
 * 系统配置服务（35 §2 服务层）。
 *
 * <p>业务参数的唯一读取入口：Redis 缓存为主 → cache miss 回源 DB → DB 异常兜底默认值（35 §2.2/§2.3）。
 * 业务代码禁止直接读 {@code sys_config} 表（07 表注），一律经本接口。
 *
 * @author itxinfei-onsite
 * @since 1.0.0
 */
public interface ConfigService {

    /**
     * 获取配置值（带 fallback 默认值）。
     *
     * @param key          配置键（对齐 sys_config.config_key）
     * @param defaultVal   业务方明写的兜底值（拒绝开发臆造）
     * @return 配置值；键不存在或 DB 异常时返回 defaultVal
     */
    String get(String key, String defaultVal);

    /** INT 快捷方法。 */
    int getInt(String key, int defaultVal);

    /** BOOLEAN 快捷方法。 */
    boolean getBool(String key, boolean defaultVal);

    /** DECIMAL 快捷方法。 */
    BigDecimal getDecimal(String key, BigDecimal defaultVal);

    /** ENUM 快捷方法（白名单校验；不在 allowed_range 内则抛 90024）。 */
    <T extends Enum<T>> T getEnum(String key, Class<T> enumType, T defaultVal);

    /** JSON 快捷方法。 */
    <T> T getJson(String key, Class<T> clazz, T defaultVal);

    /** 运营后台 CRUD 专用：修改参数值（写入 DB + 失效缓存）。 */
    void update(String key, String value, Long operatorId, String reason);

    /** 重置为出厂默认值。 */
    void resetToDefault(String key, Long operatorId);

    /** 批量按分组查询（运营后台页面渲染）。 */
    List<ConfigItemVO> listByGroup(String group);

    /** 参数值校验（运营后台 UI 调用）。 */
    boolean validate(String key, String value);
}
