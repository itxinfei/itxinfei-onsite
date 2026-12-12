/**
 * 作者：心飞为你飞
 * 主页：https://gitee.com/itxinfei
 * 仓库：https://gitee.com/itxinfei/onsite
 * 描述：配置项视图对象（ConfigService.listByGroup 返回，35 §2.1）。
 */
package com.itxinfei.onsite.infrastructure.config.vo;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * 配置项视图对象（ConfigService.listByGroup 返回，35 §2.1）。
 *
 * @author itxinfei-onsite
 * @since 1.0.0
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class ConfigItemVO {

    /** 配置键。 */
    private String configKey;

    /** 可读中文名。 */
    private String configName;

    /** 当前值。 */
    private String configValue;

    /** 值类型：1-6。 */
    private Integer valueType;

    /** 允许范围/正则/枚举值集。 */
    private String allowedRange;

    /** 系统默认值。 */
    private String defaultValue;

    /** 所属模块分组。 */
    private String configGroup;

    /** 参数用途说明。 */
    private String description;

    /** 是否支持热更新。 */
    private Integer isHotReload;
}
