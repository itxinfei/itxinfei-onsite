/**
 * 作者：心飞为你飞
 * 主页：https://gitee.com/itxinfei
 * 仓库：https://gitee.com/itxinfei/onsite
 * 描述：系统配置服务实现（35 §2 服务层）。
 */
package com.itxinfei.onsite.infrastructure.config.impl;

import java.math.BigDecimal;
import java.time.Duration;
import java.util.List;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.itxinfei.onsite.common.error.BusinessException;
import com.itxinfei.onsite.infrastructure.config.ConfigService;
import com.itxinfei.onsite.infrastructure.config.entity.SysConfig;
import com.itxinfei.onsite.infrastructure.config.error.ConfigErrorCode;
import com.itxinfei.onsite.infrastructure.config.mapper.SysConfigMapper;
import com.itxinfei.onsite.infrastructure.config.vo.ConfigItemVO;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.redisson.api.RBucket;
import org.redisson.api.RedissonClient;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tools.jackson.databind.ObjectMapper;

/**
 * 系统配置服务实现（35 §2 服务层）。
 *
 * <p>缓存策略（35 §2.2）：Redis {@code itxinfei-onsite:sys_config:{key}} 为主（TTL 300s），
 * cache miss 回源 DB，DB 异常兜底默认值并打 ERROR 日志（35 §2.3）。
 * 热更：update/resetToDefault 写库后立即删缓存键，TTL 兜底防并发 miss。
 * Redis 异常时降级回源 DB，不阻断配置读取。
 *
 * @author itxinfei-onsite
 * @since 1.0.0
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class ConfigServiceImpl implements ConfigService {

    /** 缓存 TTL：300s（5min，35 §2.2）。 */
    private static final long CACHE_TTL_SECONDS = 300L;

    /** Redis key：itxinfei-onsite: 全局强制前缀（AGENTS §3.9）+ sys_config:（35 §2.2）。 */
    private static final String REDIS_KEY_PREFIX = "itxinfei-onsite:sys_config:";

    private final SysConfigMapper sysConfigMapper;
    private final RedissonClient redissonClient;
    private final ObjectMapper objectMapper;

    @Override
    public String get(String key, String defaultVal) {
        // 1. Redis 优先读取
        try {
            RBucket<String> bucket = redissonClient.getBucket(redisKey(key));
            String cached = bucket.get();
            if (cached != null) {
                return cached;
            }
        } catch (Exception e) {
            // Redis 异常降级回源 DB，不阻断配置读取（35 §2.3）
            log.warn("ConfigService Redis 读取失败，降级回源 DB: key={}", key, e);
        }
        // 2. 回源 DB
        try {
            SysConfig config = selectByKey(key);
            if (config == null) {
                // 键不存在：get 带 defaultVal 兜底，不抛 90025（90025 仅 update/resetToDefault 用）
                return defaultVal;
            }
            String value = config.getConfigValue();
            cachePut(key, value);
            return value;
        } catch (Exception e) {
            log.error("ConfigService DB 回源失败，兜底默认值: key={}", key, e);
            return defaultVal;
        }
    }

    @Override
    public int getInt(String key, int defaultVal) {
        String value = get(key, String.valueOf(defaultVal));
        try {
            return Integer.parseInt(value);
        } catch (NumberFormatException e) {
            log.warn("ConfigService INT 解析失败，回退默认值: key={}, value={}", key, value);
            return defaultVal;
        }
    }

    @Override
    public boolean getBool(String key, boolean defaultVal) {
        String value = get(key, String.valueOf(defaultVal));
        if ("true".equalsIgnoreCase(value)) {
            return true;
        }
        if ("false".equalsIgnoreCase(value)) {
            return false;
        }
        log.warn("ConfigService BOOLEAN 解析失败，回退默认值: key={}, value={}", key, value);
        return defaultVal;
    }

    @Override
    public BigDecimal getDecimal(String key, BigDecimal defaultVal) {
        String value = get(key, defaultVal.toPlainString());
        try {
            return new BigDecimal(value);
        } catch (NumberFormatException e) {
            log.warn("ConfigService DECIMAL 解析失败，回退默认值: key={}, value={}", key, value);
            return defaultVal;
        }
    }

    @Override
    public <T extends Enum<T>> T getEnum(String key, Class<T> enumType, T defaultVal) {
        String value = get(key, defaultVal.name());
        try {
            return Enum.valueOf(enumType, value);
        } catch (IllegalArgumentException e) {
            // 不在 allowed_range 内，对齐 35 §2.1 抛 90024
            throw new BusinessException(ConfigErrorCode.CONFIG_VALUE_INVALID,
                    "配置参数值不合法: key=" + key + ", value=" + value);
        }
    }

    @Override
    public <T> T getJson(String key, Class<T> clazz, T defaultVal) {
        String value = get(key, "");
        if (value == null || value.isEmpty()) {
            return defaultVal;
        }
        try {
            return objectMapper.readValue(value, clazz);
        } catch (Exception e) {
            log.warn("ConfigService JSON 反序列化失败，回退默认值: key={}", key, e);
            return defaultVal;
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void update(String key, String value, Long operatorId, String reason) {
        SysConfig config = requireByKey(key);
        if (!validate(key, value)) {
            throw new BusinessException(ConfigErrorCode.CONFIG_VALUE_INVALID,
                    "配置参数值不合法: key=" + key + ", value=" + value);
        }
        SysConfig update = new SysConfig();
        update.setId(config.getId());
        update.setConfigValue(value);
        update.setUpdatedBy(operatorId);
        update.setUpdatedReason(reason);
        sysConfigMapper.updateById(update);
        evictCache(key);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void resetToDefault(String key, Long operatorId) {
        SysConfig config = requireByKey(key);
        SysConfig update = new SysConfig();
        update.setId(config.getId());
        update.setConfigValue(config.getDefaultValue());
        update.setUpdatedBy(operatorId);
        update.setUpdatedReason("重置为出厂默认值");
        sysConfigMapper.updateById(update);
        evictCache(key);
    }

    @Override
    public List<ConfigItemVO> listByGroup(String group) {
        LambdaQueryWrapper<SysConfig> wrapper = new LambdaQueryWrapper<SysConfig>()
                .eq(SysConfig::getConfigGroup, group)
                .orderByAsc(SysConfig::getId);
        return sysConfigMapper.selectList(wrapper).stream()
                .map(this::toVO)
                .toList();
    }

    @Override
    public boolean validate(String key, String value) {
        SysConfig config = selectByKey(key);
        if (config == null) {
            return false;
        }
        Integer type = config.getValueType();
        if (type == null) {
            return true;
        }
        String range = config.getAllowedRange();
        return switch (type) {
            case 2 -> validateInt(value, range);      // INT
            case 3 -> validateBoolean(value);         // BOOLEAN
            case 4 -> validateDecimal(value, range);  // DECIMAL
            case 5 -> validateJson(value);            // JSON
            case 6 -> validateEnum(value, range);     // ENUM
            default -> true;                          // 1 STRING 不校验范围
        };
    }

    // ===== 内部方法 =====

    /** 按 config_key 查未删除配置（@TableLogic 自动过滤 deleted=0）。 */
    private SysConfig selectByKey(String key) {
        return sysConfigMapper.selectOne(new LambdaQueryWrapper<SysConfig>()
                .eq(SysConfig::getConfigKey, key));
    }

    /** 按 key 查配置，不存在抛 90025（update/resetToDefault 用）。 */
    private SysConfig requireByKey(String key) {
        SysConfig config = selectByKey(key);
        if (config == null) {
            throw new BusinessException(ConfigErrorCode.CONFIG_KEY_NOT_FOUND,
                    "配置参数键不存在: " + key);
        }
        return config;
    }

    private String redisKey(String key) {
        return REDIS_KEY_PREFIX + key;
    }

    private void cachePut(String key, String value) {
        try {
            RBucket<String> bucket = redissonClient.getBucket(redisKey(key));
            bucket.set(value, Duration.ofSeconds(CACHE_TTL_SECONDS));
        } catch (Exception e) {
            log.warn("ConfigService Redis 回写失败: key={}", key, e);
        }
    }

    private void evictCache(String key) {
        try {
            redissonClient.getBucket(redisKey(key)).delete();
        } catch (Exception e) {
            log.warn("ConfigService Redis 缓存删除失败: key={}", key, e);
        }
    }

    private ConfigItemVO toVO(SysConfig c) {
        ConfigItemVO vo = new ConfigItemVO();
        vo.setConfigKey(c.getConfigKey());
        vo.setConfigName(c.getConfigName());
        vo.setConfigValue(c.getConfigValue());
        vo.setValueType(c.getValueType());
        vo.setAllowedRange(c.getAllowedRange());
        vo.setDefaultValue(c.getDefaultValue());
        vo.setConfigGroup(c.getConfigGroup());
        vo.setDescription(c.getDescription());
        vo.setIsHotReload(c.getIsHotReload());
        return vo;
    }

    /** INT 校验：可解析 + allowed_range "min-max"。 */
    private boolean validateInt(String value, String range) {
        int v;
        try {
            v = Integer.parseInt(value);
        } catch (NumberFormatException e) {
            return false;
        }
        return inRange(v, range);
    }

    /** BOOLEAN 校验：值必须是 true/false。 */
    private boolean validateBoolean(String value) {
        return "true".equalsIgnoreCase(value) || "false".equalsIgnoreCase(value);
    }

    /** DECIMAL 校验：可解析 + allowed_range "min-max"。 */
    private boolean validateDecimal(String value, String range) {
        BigDecimal v;
        try {
            v = new BigDecimal(value);
        } catch (NumberFormatException e) {
            return false;
        }
        if (range == null || range.isEmpty()) {
            return true;
        }
        String[] parts = range.split("-");
        if (parts.length != 2) {
            return true;
        }
        try {
            BigDecimal min = new BigDecimal(parts[0]);
            BigDecimal max = new BigDecimal(parts[1]);
            return v.compareTo(min) >= 0 && v.compareTo(max) <= 0;
        } catch (NumberFormatException e) {
            return true;
        }
    }

    /** JSON 校验：可解析为 JSON。 */
    private boolean validateJson(String value) {
        try {
            objectMapper.readTree(value);
            return true;
        } catch (Exception e) {
            return false;
        }
    }

    /** ENUM 校验：值在 allowed_range 逗号分隔枚举值集内。 */
    private boolean validateEnum(String value, String range) {
        if (range == null || range.isEmpty()) {
            return true;
        }
        for (String allowed : range.split(",")) {
            if (allowed.trim().equals(value)) {
                return true;
            }
        }
        return false;
    }

    /** INT 范围校验："min-max"。 */
    private boolean inRange(int v, String range) {
        if (range == null || range.isEmpty()) {
            return true;
        }
        String[] parts = range.split("-");
        if (parts.length != 2) {
            return true;
        }
        try {
            int min = Integer.parseInt(parts[0]);
            int max = Integer.parseInt(parts[1]);
            return v >= min && v <= max;
        } catch (NumberFormatException e) {
            return true;
        }
    }
}
