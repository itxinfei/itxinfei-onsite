/**
 * 作者：心飞为你飞
 * 主页：https://gitee.com/itxinfei
 * 仓库：https://gitee.com/itxinfei/onsite
 * 描述：系统配置实体（07 §6.2 sys_config 表）。
 */
package com.itxinfei.onsite.infrastructure.config.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.itxinfei.onsite.starter.mybatis.BasePO;
import lombok.Getter;
import lombok.Setter;

/**
 * 系统配置实体（07 §6.2 {@code sys_config} 表）。
 *
 * <p>业务参数的唯一种子来源（07 表注）；应用经 {@code ConfigService} 读取，禁止直接读表。
 * 继承 {@link BasePO}：雪花主键 + 微秒时间列 + 逻辑删除（07 §2 全局约定）。
 *
 * @author itxinfei-onsite
 * @since 1.0.0
 */
@Getter
@Setter
@TableName("sys_config")
public class SysConfig extends BasePO {

    /** 配置键（全局唯一，格式 {module}.{name}，uk_config_key）。 */
    private String configKey;

    /** 可读中文名。 */
    private String configName;

    /** 当前值（字符串表达，按 value_type 转换）。 */
    private String configValue;

    /** 值类型：1=STRING/2=INT/3=BOOLEAN/4=DECIMAL/5=JSON/6=ENUM（07 §6.2）。 */
    private Integer valueType;

    /** 允许范围/正则/枚举值集（例 INT 5-60、BOOLEAN true/false、ENUM A,B）。 */
    private String allowedRange;

    /** 系统默认值（用于重置）。 */
    private String defaultValue;

    /** 所属模块分组（config_group）。 */
    private String configGroup;

    /** 参数用途、生效场景、边界说明。 */
    private String description;

    /** 是否支持热更新（0=需重启，1=热更）。 */
    private Integer isHotReload;

    /** 最后修改人（sys_user.id）。 */
    private Long updatedBy;

    /** 修改原因（审计留痕）。 */
    private String updatedReason;
}
