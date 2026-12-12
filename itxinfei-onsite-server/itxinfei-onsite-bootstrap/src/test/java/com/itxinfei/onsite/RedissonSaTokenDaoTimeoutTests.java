/**
 * 作者：心飞为你飞
 * 主页：https://gitee.com/itxinfei
 * 仓库：https://gitee.com/itxinfei/onsite
 * 描述：RedissonSaTokenDao 超时单位门禁（Sa-Token timeout 语义为秒，第 216 批修复毫秒误用）。
 */
package com.itxinfei.onsite;

import java.util.concurrent.TimeUnit;

import com.itxinfei.onsite.starter.satoken.RedissonSaTokenDao;
import org.junit.jupiter.api.Test;
import org.redisson.api.RBucket;
import org.redisson.api.RedissonClient;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.doReturn;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * {@link RedissonSaTokenDao} 超时单位回归测试。
 *
 * <p>背景：Sa-Token 的 {@code timeout} 参数单位是<b>秒</b>（08 §2.1 token 绝对有效期 7 天，O-38 裁决），
 * 而 Redisson 的 {@code set/expire} 需显式时间单位。原实现统一按 {@link TimeUnit#MILLISECONDS} 写入，
 * 使 {@code sa-token.timeout=604800} 实际只落 604.8 秒（约 10 分钟）TTL——长时压测中表现为
 * 会话批量过期、鉴权接口大面积 401（45 §8 O-118 关联证据）。
 *
 * <p>本测试不依赖 Redis / Spring 容器，仅以 Mockito 断言单位与换算口径，防止再次退化。
 *
 * @author itxinfei-onsite
 * @since 1.0.0
 */
class RedissonSaTokenDaoTimeoutTests {

    private static final long SEVEN_DAYS_SECONDS = 604800L;

    private RedissonClient redissonClient() {
        return mock(RedissonClient.class);
    }

    @Test
    void setShouldWriteTtlInSeconds() {
        RedissonClient client = redissonClient();
        @SuppressWarnings("unchecked")
        RBucket<String> bucket = mock(RBucket.class);
        doReturn(bucket).when(client).getBucket(anyString());
        RedissonSaTokenDao dao = new RedissonSaTokenDao();
        inject(client, dao);

        dao.set("satoken:test", "v", SEVEN_DAYS_SECONDS);

        verify(bucket).set("v", SEVEN_DAYS_SECONDS, TimeUnit.SECONDS);
    }

    @Test
    void setShouldNotWriteTtlWhenNeverExpire() {
        RedissonClient client = redissonClient();
        @SuppressWarnings("unchecked")
        RBucket<String> bucket = mock(RBucket.class);
        doReturn(bucket).when(client).getBucket(anyString());
        RedissonSaTokenDao dao = new RedissonSaTokenDao();
        inject(client, dao);

        dao.set("satoken:test", "v", -1L);

        verify(bucket).set("v");
        verify(bucket, never()).set("v", -1L, TimeUnit.SECONDS);
    }

    @Test
    void updateTimeoutShouldExpireInSeconds() {
        RedissonClient client = redissonClient();
        @SuppressWarnings("unchecked")
        RBucket<String> bucket = mock(RBucket.class);
        doReturn(bucket).when(client).getBucket(anyString());
        RedissonSaTokenDao dao = new RedissonSaTokenDao();
        inject(client, dao);

        dao.updateTimeout("satoken:test", SEVEN_DAYS_SECONDS);

        verify(bucket).expire(SEVEN_DAYS_SECONDS, TimeUnit.SECONDS);
    }

    @Test
    void getTimeoutShouldConvertRedisMillisToSeconds() {
        RedissonClient client = redissonClient();
        @SuppressWarnings("unchecked")
        RBucket<String> bucket = mock(RBucket.class);
        doReturn(bucket).when(client).getBucket(anyString());
        when(bucket.isExists()).thenReturn(true);
        when(bucket.remainTimeToLive()).thenReturn(SEVEN_DAYS_SECONDS * 1000);
        RedissonSaTokenDao dao = new RedissonSaTokenDao();
        inject(client, dao);

        assertEquals(SEVEN_DAYS_SECONDS, dao.getTimeout("satoken:test"));
    }

    @Test
    void getTimeoutShouldReportMissingKey() {
        RedissonClient client = redissonClient();
        @SuppressWarnings("unchecked")
        RBucket<String> bucket = mock(RBucket.class);
        doReturn(bucket).when(client).getBucket(anyString());
        when(bucket.isExists()).thenReturn(false);
        RedissonSaTokenDao dao = new RedissonSaTokenDao();
        inject(client, dao);

        assertEquals(-2L, dao.getTimeout("satoken:test"));
    }

    /** 反射注入 mock 客户端（DAO 字段为包级可见的 @Autowired 私有字段，测试同包不可达，故反射）。 */
    private void inject(RedissonClient client, RedissonSaTokenDao dao) {
        try {
            var field = RedissonSaTokenDao.class.getDeclaredField("redissonClient");
            field.setAccessible(true);
            field.set(dao, client);
        } catch (ReflectiveOperationException e) {
            throw new IllegalStateException(e);
        }
    }
}
