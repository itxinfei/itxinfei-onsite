/**
 * 作者：心飞为你飞
 * 主页：https://gitee.com/itxinfei
 * 仓库：https://gitee.com/itxinfei/onsite
 * 描述：命名为 saTokenDao 以匹配 Sa-Token 的注入 bean 名，确保本实现替换框架默认内存实现
 */
package com.itxinfei.onsite.starter.satoken;

import cn.dev33.satoken.SaManager;
import cn.dev33.satoken.dao.SaTokenDao;
import cn.dev33.satoken.json.SaJsonTemplate;
import cn.dev33.satoken.session.SaSession;
import org.redisson.api.RBucket;
import org.redisson.api.RedissonClient;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Primary;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.TimeUnit;

/**
 * 基于 Redisson 的 Sa-Token 数据访问实现：把 token / session / 扩展对象统一落到 Redis。
 *
 * <p>项目已通过 {@code redisson-spring-boot-starter} 接入 Redis（见 itxinfei-onsite-starter pom），
 * 故这里复用同一 {@link RedissonClient}，不额外引入 spring-data-redis / jedis 客户端，
 * 避免与既有 Redisson 产生双客户端版本与 Bean 冲突（dev/test 单实例、忽略 HA 前提下的最小改动）。
 *
 * <p>实现语义对齐 {@code SaTokenDaoDefaultImpl}：
 * <ul>
 *   <li>{@code NEVER_EXPIRE = -1} 表示永不过期（不设 TTL）；</li>
 *   <li>{@code NOT_VALUE_EXPIRE = -2} 表示 key 不存在；</li>
 *   <li>session / object 系列方法统一经 Sa-Token 自身的 {@link SaJsonTemplate} 序列化，
 *       与框架内部存储口径一致；session 以 {@code SaSession#getId()} 为 key 落库。</li>
 * </ul>
 *
 * @author itxinfei-onsite
 * @since 1.0.0
 */
/**
 * 命名为 {@code saTokenDao} 以匹配 Sa-Token 的注入 bean 名，确保本实现替换框架默认内存实现
 * （Sa-Token 默认 {@code SaTokenDao} 为 {@code @ConditionalOnMissingBean(name="saTokenDao")}，同名即接管）。
 */
@Primary
@Component("saTokenDao")
public class RedissonSaTokenDao implements SaTokenDao {

    @Autowired
    private RedissonClient redissonClient;

    private SaJsonTemplate jsonTemplate() {
        return SaManager.getSaJsonTemplate();
    }

    /** 按 timeout 语义写入 Redis（NEVER_EXPIRE 不设 TTL；Sa-Token 的 timeout 单位是秒，见 08 §2.1 token 有效期口径）。 */
    private void applyTimeout(RBucket<String> bucket, String value, long timeout) {
        if (timeout == NEVER_EXPIRE) {
            bucket.set(value);
        } else {
            bucket.set(value, timeout, TimeUnit.SECONDS);
        }
    }

    /** update 系列：保留既有 TTL 写入新值（无 TTL 则持久化，已过期/不存在则按无 TTL 写入）。 */
    private void updateKeepTtl(RBucket<String> bucket, String value) {
        long ttl = bucket.remainTimeToLive();
        if (ttl == -1) {
            bucket.set(value);
        } else if (ttl > 0) {
            bucket.set(value, ttl, TimeUnit.MILLISECONDS);
        } else {
            bucket.set(value);
        }
    }

    private long readTimeout(RBucket<String> bucket) {
        if (!bucket.isExists()) {
            return NOT_VALUE_EXPIRE;
        }
        // Redisson 返回剩余毫秒，Sa-Token 的 timeout 语义是秒：必须换算，否则 getTimeout 放大 1000 倍。
        long remainMs = bucket.remainTimeToLive();
        return remainMs == -1 ? NEVER_EXPIRE : TimeUnit.MILLISECONDS.toSeconds(remainMs);
    }

    // ---------- 字符串（token 值 / 映射） ----------

    @Override
    public String get(String key) {
        return redissonClient.<String>getBucket(key).get();
    }

    @Override
    public void set(String key, String value, long timeout) {
        applyTimeout(redissonClient.getBucket(key), value, timeout);
    }

    @Override
    public void update(String key, String value) {
        updateKeepTtl(redissonClient.getBucket(key), value);
    }

    @Override
    public void delete(String key) {
        redissonClient.getBucket(key).delete();
    }

    @Override
    public long getTimeout(String key) {
        return readTimeout(redissonClient.getBucket(key));
    }

    @Override
    public void updateTimeout(String key, long timeout) {
        RBucket<String> bucket = redissonClient.getBucket(key);
        if (timeout == NEVER_EXPIRE) {
            bucket.clearExpire();
        } else {
            bucket.expire(timeout, TimeUnit.SECONDS);
        }
    }

    // ---------- 通用对象 ----------

    @Override
    public Object getObject(String key) {
        return getObject(key, Object.class);
    }

    @Override
    public <T> T getObject(String key, Class<T> clazz) {
        String value = redissonClient.<String>getBucket(key).get();
        if (value == null) {
            return null;
        }
        return jsonTemplate().jsonToObject(value, clazz);
    }

    @Override
    public void setObject(String key, Object object, long timeout) {
        applyTimeout(redissonClient.getBucket(key), jsonTemplate().objectToJson(object), timeout);
    }

    @Override
    public void updateObject(String key, Object object) {
        updateKeepTtl(redissonClient.getBucket(key), jsonTemplate().objectToJson(object));
    }

    @Override
    public void deleteObject(String key) {
        redissonClient.getBucket(key).delete();
    }

    @Override
    public long getObjectTimeout(String key) {
        return readTimeout(redissonClient.getBucket(key));
    }

    @Override
    public void updateObjectTimeout(String key, long timeout) {
        updateTimeout(key, timeout);
    }

    // ---------- Session ----------

    @Override
    public SaSession getSession(String sessionId) {
        return getObject(sessionId, SaSession.class);
    }

    @Override
    public void setSession(SaSession session, long timeout) {
        setObject(session.getId(), session, timeout);
    }

    @Override
    public void updateSession(SaSession session) {
        updateObject(session.getId(), session);
    }

    @Override
    public void deleteSession(String sessionId) {
        deleteObject(sessionId);
    }

    @Override
    public long getSessionTimeout(String sessionId) {
        return getObjectTimeout(sessionId);
    }

    @Override
    public void updateSessionTimeout(String sessionId, long timeout) {
        updateObjectTimeout(sessionId, timeout);
    }

    // ---------- 模糊查询（返回命中 key 对应的数据值） ----------

    @Override
    public List<String> searchData(String prefix, String keyword, int start, int size, boolean sortType) {
        List<String> values = new ArrayList<>();
        Iterable<String> keys = redissonClient.getKeys().getKeysByPattern(prefix + "*");
        for (String key : keys) {
            String value = redissonClient.<String>getBucket(key).get();
            if (value == null) {
                continue;
            }
            if (keyword == null || keyword.isEmpty() || value.contains(keyword)) {
                values.add(value);
            }
        }
        values.sort((a, b) -> sortType ? a.compareTo(b) : b.compareTo(a));
        int total = values.size();
        int from = Math.min(start, total);
        int to = Math.min(from + size, total);
        return values.subList(from, to);
    }

    @Override
    public void init() {
        // RedissonClient 由 Spring 管理，无需额外初始化
    }

    @Override
    public void destroy() {
        // RedissonClient 由 Spring 管理，无需额外销毁
    }
}
