/**
 * 作者：心飞为你飞
 * 主页：https://gitee.com/itxinfei
 * 仓库：https://gitee.com/itxinfei/onsite
 * 描述：C 端认证服务单测（08 §2.1）。
 */
package com.itxinfei.onsite.modules.auth.service.impl;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doReturn;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.time.Duration;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.redisson.api.RAtomicLong;
import org.redisson.api.RBucket;
import org.redisson.api.RedissonClient;

import com.itxinfei.onsite.common.error.BusinessException;
import com.itxinfei.onsite.modules.auth.dto.MobileLoginReq;
import com.itxinfei.onsite.modules.auth.dto.SmsSendReq;
import com.itxinfei.onsite.modules.auth.error.UserAuthErrorCode;
import com.itxinfei.onsite.modules.user.api.UserApi;

/**
 * C 端认证服务单测（08 §2.1）。
 *
 * <p>覆盖：短信验证码下发频控（60s 冷却）、手机号登录验证码校验（失效/错误/超限作废）。
 * miniLogin/mobileLogin 成功路径依赖 Sa-Token 静态上下文，留集成测试覆盖。
 *
 * @author itxinfei-onsite
 * @since 1.0.0
 */
class UserAuthServiceImplTest {

    private static final String MOBILE = "13800138000";

    private UserApi userApi;
    private RedissonClient redissonClient;
    private UserAuthServiceImpl service;

    @BeforeEach
    void setUp() {
        userApi = mock(UserApi.class);
        redissonClient = mock(RedissonClient.class);
        service = new UserAuthServiceImpl(userApi, redissonClient);
    }

    // ==================== smsSend ====================

    @Test
    void smsSendStoresCodeWhenNotLocked() {
        RBucket<String> lockBucket = mock(RBucket.class);
        doReturn(lockBucket).when(redissonClient).getBucket("itxinfei-onsite:sms:send:lock:" + MOBILE);
        when(lockBucket.setIfAbsent("1", Duration.ofSeconds(60))).thenReturn(true);
        RBucket<String> codeBucket = mock(RBucket.class);
        doReturn(codeBucket).when(redissonClient).getBucket("itxinfei-onsite:sms:code:" + MOBILE);

        service.smsSend(new SmsSendReq(MOBILE));

        verify(codeBucket).set(anyString(), eq(Duration.ofSeconds(300)));
    }

    @Test
    void smsSendRejectsFrequentRequest() {
        RBucket<String> lockBucket = mock(RBucket.class);
        doReturn(lockBucket).when(redissonClient).getBucket("itxinfei-onsite:sms:send:lock:" + MOBILE);
        when(lockBucket.setIfAbsent("1", Duration.ofSeconds(60))).thenReturn(false);

        assertThatThrownBy(() -> service.smsSend(new SmsSendReq(MOBILE)))
                .isInstanceOf(BusinessException.class)
                .satisfies(ex -> assertThat(((BusinessException) ex).getErrorCode())
                        .isEqualTo(UserAuthErrorCode.SMS_SEND_TOO_FREQUENT));
    }

    // ==================== mobileLogin 验证码校验 ====================

    @Test
    void mobileLoginRejectsExpiredCode() {
        RBucket<String> codeBucket = mock(RBucket.class);
        doReturn(codeBucket).when(redissonClient).getBucket("itxinfei-onsite:sms:code:" + MOBILE);
        when(codeBucket.get()).thenReturn(null);

        assertThatThrownBy(() -> service.mobileLogin(new MobileLoginReq(MOBILE, "123456")))
                .isInstanceOf(BusinessException.class)
                .satisfies(ex -> assertThat(((BusinessException) ex).getErrorCode())
                        .isEqualTo(UserAuthErrorCode.SMS_CODE_ERROR));
    }

    @Test
    void mobileLoginRejectsWrongCodeAndCountsFailure() {
        RBucket<String> codeBucket = mock(RBucket.class);
        doReturn(codeBucket).when(redissonClient).getBucket("itxinfei-onsite:sms:code:" + MOBILE);
        when(codeBucket.get()).thenReturn("123456");
        RAtomicLong failAtomic = mock(RAtomicLong.class);
        doReturn(failAtomic).when(redissonClient).getAtomicLong("itxinfei-onsite:sms:fail:" + MOBILE);
        when(failAtomic.incrementAndGet()).thenReturn(1L); // 首次失败

        assertThatThrownBy(() -> service.mobileLogin(new MobileLoginReq(MOBILE, "000000")))
                .isInstanceOf(BusinessException.class)
                .satisfies(ex -> assertThat(((BusinessException) ex).getErrorCode())
                        .isEqualTo(UserAuthErrorCode.SMS_CODE_ERROR))
                .hasMessageContaining("剩余 4 次");
        // 失败计数原子自增并刷新 TTL
        verify(failAtomic).incrementAndGet();
        verify(failAtomic).expire(eq(Duration.ofSeconds(300)));
        // 未达上限不删验证码
        verify(codeBucket, never()).delete();
    }

    @Test
    void mobileLoginInvalidatesCodeAfterMaxFailures() {
        RBucket<String> codeBucket = mock(RBucket.class);
        doReturn(codeBucket).when(redissonClient).getBucket("itxinfei-onsite:sms:code:" + MOBILE);
        when(codeBucket.get()).thenReturn("123456");
        RAtomicLong failAtomic = mock(RAtomicLong.class);
        doReturn(failAtomic).when(redissonClient).getAtomicLong("itxinfei-onsite:sms:fail:" + MOBILE);
        when(failAtomic.incrementAndGet()).thenReturn(5L); // 第 5 次失败触发作废

        assertThatThrownBy(() -> service.mobileLogin(new MobileLoginReq(MOBILE, "000000")))
                .isInstanceOf(BusinessException.class);
        // 达上限：删除验证码防爆破
        verify(codeBucket).delete();
    }
}