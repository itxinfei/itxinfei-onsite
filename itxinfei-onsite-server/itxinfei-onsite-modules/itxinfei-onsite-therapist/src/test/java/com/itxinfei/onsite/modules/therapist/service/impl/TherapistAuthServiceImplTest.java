/**
 * 作者：心飞为你飞
 * 主页：https://gitee.com/itxinfei
 * 仓库：https://gitee.com/itxinfei/onsite
 * 描述：技师端认证服务单测（08 §3.1）。
 */
package com.itxinfei.onsite.modules.therapist.service.impl;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.mockStatic;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.time.Duration;
import java.util.List;

import org.apache.ibatis.builder.MapperBuilderAssistant;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.MockedStatic;
import org.redisson.api.RAtomicLong;
import org.redisson.api.RBucket;
import org.redisson.api.RedissonClient;

import com.baomidou.mybatisplus.core.MybatisConfiguration;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.TableInfoHelper;
import com.itxinfei.onsite.common.error.BusinessException;
import com.itxinfei.onsite.modules.therapist.dto.TherapistFaceVerifyReq;
import com.itxinfei.onsite.modules.therapist.dto.TherapistFaceVerifyResp;
import com.itxinfei.onsite.modules.therapist.dto.TherapistLoginReq;
import com.itxinfei.onsite.modules.therapist.dto.TherapistLoginResp;
import com.itxinfei.onsite.modules.therapist.dto.TherapistMiniLoginReq;
import com.itxinfei.onsite.modules.therapist.dto.TherapistSmsSendReq;
import com.itxinfei.onsite.modules.therapist.entity.Therapist;
import com.itxinfei.onsite.modules.therapist.error.TherapistErrorCode;
import com.itxinfei.onsite.modules.therapist.mapper.TherapistMapper;
import com.itxinfei.onsite.starter.satoken.StpTherapistUtil;

/**
 * 技师端认证服务单测（08 §3.1）。
 *
 * <p>覆盖：smsSend 冷却锁/正常下发/mobile 脱敏分支、login 验证码校验（缺失/错误计数/达上限清除）、
 * miniLogin（openid=mock_+code 派生、新建草稿昵称兜底）、已有账号登录不重建、
 * faceVerify 会话校验与落库、buildDraft 私有方法经公有入口间接覆盖。
 *
 * @author itxinfei-onsite
 * @since 1.0.0
 */
class TherapistAuthServiceImplTest {

    private static final String MOBILE = "13800001234";
    private static final Long THERAPIST_ID = 8001L;

    @SuppressWarnings("unchecked")
    private RBucket<String> bucket;
    private RAtomicLong atomicLong;
    private TherapistMapper therapistMapper;
    private RedissonClient redissonClient;
    private TherapistAuthServiceImpl service;

    @BeforeAll
    static void initTableInfo() {
        MapperBuilderAssistant assistant = new MapperBuilderAssistant(new MybatisConfiguration(), "");
        TableInfoHelper.initTableInfo(assistant, Therapist.class);
    }

    @BeforeEach
    @SuppressWarnings("unchecked")
    void setUp() {
        therapistMapper = mock(TherapistMapper.class);
        redissonClient = mock(RedissonClient.class);
        bucket = mock(RBucket.class);
        atomicLong = mock(RAtomicLong.class);
        when(redissonClient.getBucket(anyString())).thenAnswer(inv -> bucket);
        when(redissonClient.getAtomicLong(anyString())).thenAnswer(inv -> atomicLong);
        service = new TherapistAuthServiceImpl(therapistMapper, redissonClient);
    }

    private Therapist existingTherapist() {
        Therapist t = new Therapist();
        t.setId(THERAPIST_ID);
        t.setMobile(MOBILE);
        t.setName("王师傅");
        t.setStatus(1);
        t.setCityId(1);
        return t;
    }

    // --- smsSend ---

    @Test
    void smsSendRejectsWhenCooldownLockHeld() {
        when(bucket.setIfAbsent(eq("1"), any(Duration.class))).thenReturn(false);

        assertThatThrownBy(() -> service.smsSend(new TherapistSmsSendReq(MOBILE)))
                .isInstanceOf(BusinessException.class)
                .satisfies(ex -> assertThat(((BusinessException) ex).getErrorCode())
                        .isEqualTo(TherapistErrorCode.SMS_SEND_TOO_FREQUENT));
        verify(bucket, never()).set(anyString(), any(Duration.class));
    }

    @Test
    void smsSendWritesCodeWhenLockAcquired() {
        when(bucket.setIfAbsent(eq("1"), any(Duration.class))).thenReturn(true);

        service.smsSend(new TherapistSmsSendReq(MOBILE));

        ArgumentCaptor<String> codeCaptor = ArgumentCaptor.forClass(String.class);
        verify(bucket).set(codeCaptor.capture(), eq(Duration.ofSeconds(300)));
        assertThat(codeCaptor.getValue()).matches("\\d{6}");
    }

    @Test
    void smsSendMasksShortMobile() {
        when(bucket.setIfAbsent(eq("1"), any(Duration.class))).thenReturn(true);

        // mobile 长度 < 7，走 maskMobile 的 "***" 分支（日志不抛异常即可）
        service.smsSend(new TherapistSmsSendReq("123"));

        verify(bucket).set(anyString(), any(Duration.class));
    }

    // --- login ---

    @Test
    void loginFailsWhenCodeMissing() {
        when(bucket.get()).thenReturn(null);

        assertThatThrownBy(() -> service.login(new TherapistLoginReq(MOBILE, "123456")))
                .isInstanceOf(BusinessException.class)
                .satisfies(ex -> assertThat(((BusinessException) ex).getErrorCode())
                        .isEqualTo(TherapistErrorCode.SMS_CODE_ERROR))
                .hasMessageContaining("失效");
        verify(therapistMapper, never()).insert(any(Therapist.class));
    }

    @Test
    void loginFailsWhenCodeMismatchBelowMax() {
        when(bucket.get()).thenReturn("654321");
        when(atomicLong.incrementAndGet()).thenReturn(2L);

        assertThatThrownBy(() -> service.login(new TherapistLoginReq(MOBILE, "123456")))
                .isInstanceOf(BusinessException.class)
                .satisfies(ex -> assertThat(((BusinessException) ex).getErrorCode())
                        .isEqualTo(TherapistErrorCode.SMS_CODE_ERROR))
                .hasMessageContaining("剩余 3 次");
        // 未达上限不清除验证码桶，仅累计失败计数
        verify(bucket, never()).delete();
        verify(atomicLong).expire(eq(Duration.ofSeconds(300)));
    }

    @Test
    void loginClearsCodeWhenFailuresReachMax() {
        when(bucket.get()).thenReturn("654321");
        when(atomicLong.incrementAndGet()).thenReturn(5L);

        assertThatThrownBy(() -> service.login(new TherapistLoginReq(MOBILE, "123456")))
                .isInstanceOf(BusinessException.class)
                .satisfies(ex -> assertThat(((BusinessException) ex).getErrorCode())
                        .isEqualTo(TherapistErrorCode.SMS_CODE_ERROR));
        // 达到上限删除验证码桶
        verify(bucket).delete();
    }

    @Test
    void loginCreatesDraftForNewMobile() {
        when(bucket.get()).thenReturn("123456");
        when(therapistMapper.selectList(any(LambdaQueryWrapper.class))).thenReturn(List.of());

        try (MockedStatic<StpTherapistUtil> stp = mockStatic(StpTherapistUtil.class)) {
            stp.when(StpTherapistUtil::getTokenValue).thenReturn("tok-new");
            stp.when(StpTherapistUtil::getTokenTimeout).thenReturn(7200L);

            TherapistLoginResp resp = service.login(new TherapistLoginReq(MOBILE, "123456"));

            assertThat(resp.token()).isEqualTo("tok-new");
            assertThat(resp.expiresIn()).isEqualTo(7200L);
            assertThat(resp.isNew()).isTrue();
            assertThat(resp.therapistId()).isNotBlank();

            ArgumentCaptor<Therapist> captor = ArgumentCaptor.forClass(Therapist.class);
            verify(therapistMapper).insert(captor.capture());
            Therapist draft = captor.getValue();
            assertThat(draft.getMobile()).isEqualTo(MOBILE);
            assertThat(draft.getStatus()).isZero();
            assertThat(draft.getOnlineStatus()).isZero();
            assertThat(draft.getGender()).isZero();
            assertThat(draft.getCityId()).isZero();
            // nickname=null → 名称兜底为 "技师"+ID 后 4 位
            assertThat(draft.getName()).startsWith("技师").hasSize(6);
            stp.verify(() -> StpTherapistUtil.login(draft.getId()));
        }
        verify(bucket).delete();
        verify(atomicLong).delete();
    }

    @Test
    void loginReusesExistingTherapist() {
        when(bucket.get()).thenReturn("123456");
        when(therapistMapper.selectList(any(LambdaQueryWrapper.class)))
                .thenReturn(List.of(existingTherapist()));

        try (MockedStatic<StpTherapistUtil> stp = mockStatic(StpTherapistUtil.class)) {
            stp.when(StpTherapistUtil::getTokenValue).thenReturn("tok-old");
            stp.when(StpTherapistUtil::getTokenTimeout).thenReturn(600L);

            TherapistLoginResp resp = service.login(new TherapistLoginReq(MOBILE, "123456"));

            assertThat(resp.isNew()).isFalse();
            assertThat(resp.therapistId()).isEqualTo(String.valueOf(THERAPIST_ID));
            stp.verify(() -> StpTherapistUtil.login(THERAPIST_ID));
        }
        verify(therapistMapper, never()).insert(any(Therapist.class));
    }

    // --- miniLogin ---

    @Test
    void miniLoginDerivesOpenidAndBuildsAccount() {
        when(therapistMapper.selectList(any(LambdaQueryWrapper.class))).thenReturn(List.of());

        try (MockedStatic<StpTherapistUtil> stp = mockStatic(StpTherapistUtil.class)) {
            stp.when(StpTherapistUtil::getTokenValue).thenReturn("tok-mini");
            stp.when(StpTherapistUtil::getTokenTimeout).thenReturn(3600L);

            TherapistLoginResp resp = service.miniLogin(
                    new TherapistMiniLoginReq("js_code_abc", "小飞", "https://avatar/a.png"));

            // mobile=wx_mock_+code 由插入草稿的 mobile 字段校验（见下）
            ArgumentCaptor<Therapist> captor = ArgumentCaptor.forClass(Therapist.class);
            verify(therapistMapper).insert(captor.capture());
            assertThat(captor.getValue().getName()).isEqualTo("小飞");
            assertThat(captor.getValue().getAvatar()).isEqualTo("https://avatar/a.png");
            assertThat(captor.getValue().getMobile()).isEqualTo("wx_mock_js_code_abc");
            assertThat(resp.isNew()).isTrue();
            stp.verify(() -> StpTherapistUtil.login(captor.getValue().getId()));
        }
    }

    @Test
    void miniLoginWithBlankNicknameFallsBackToIdSuffix() {
        when(therapistMapper.selectList(any(LambdaQueryWrapper.class))).thenReturn(List.of());

        try (MockedStatic<StpTherapistUtil> stp = mockStatic(StpTherapistUtil.class)) {
            stp.when(StpTherapistUtil::getTokenValue).thenReturn("tok");
            stp.when(StpTherapistUtil::getTokenTimeout).thenReturn(1L);

            service.miniLogin(new TherapistMiniLoginReq("c1", "   ", null));

            ArgumentCaptor<Therapist> captor = ArgumentCaptor.forClass(Therapist.class);
            verify(therapistMapper).insert(captor.capture());
            Therapist draft = captor.getValue();
            String idStr = String.valueOf(draft.getId());
            assertThat(draft.getName()).isEqualTo("技师" + idStr.substring(idStr.length() - 4));
            assertThat(draft.getAvatar()).isNull();
        }
    }

    // --- faceVerify ---

    @Test
    void faceVerifyUpdatesTherapistAndReturnsVerified() {
        when(therapistMapper.selectById(THERAPIST_ID)).thenReturn(existingTherapist());

        try (MockedStatic<StpTherapistUtil> stp = mockStatic(StpTherapistUtil.class)) {
            stp.when(StpTherapistUtil::getLoginIdAsLong).thenReturn(THERAPIST_ID);

            TherapistFaceVerifyResp resp = service.faceVerify(
                    new TherapistFaceVerifyReq("王师傅", "110101199001011234"));

            assertThat(resp.isVerified()).isTrue();
            assertThat(resp.verifyType()).isEqualTo(2);

            ArgumentCaptor<Therapist> captor = ArgumentCaptor.forClass(Therapist.class);
            verify(therapistMapper).updateById(captor.capture());
            assertThat(captor.getValue().getName()).isEqualTo("王师傅");
            assertThat(captor.getValue().getIdCardNo()).isEqualTo("110101199001011234");
            assertThat(captor.getValue().getAuthFace()).isEqualTo(1);
            stp.verify(StpTherapistUtil::checkLogin);
        }
    }

    @Test
    void faceVerifyRejectsMissingTherapist() {
        when(therapistMapper.selectById(THERAPIST_ID)).thenReturn(null);

        try (MockedStatic<StpTherapistUtil> stp = mockStatic(StpTherapistUtil.class)) {
            stp.when(StpTherapistUtil::getLoginIdAsLong).thenReturn(THERAPIST_ID);

            assertThatThrownBy(() -> service.faceVerify(
                    new TherapistFaceVerifyReq("王师傅", "110101199001011234")))
                    .isInstanceOf(BusinessException.class)
                    .satisfies(ex -> assertThat(((BusinessException) ex).getErrorCode())
                            .isEqualTo(TherapistErrorCode.NOT_FOUND));
            verify(therapistMapper, never()).updateById(any(Therapist.class));
        }
    }
}
