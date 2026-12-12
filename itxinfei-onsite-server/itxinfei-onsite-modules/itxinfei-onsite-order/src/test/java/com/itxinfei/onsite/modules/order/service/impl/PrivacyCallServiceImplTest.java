/**
 * 作者：心飞为你飞
 * 主页：https://gitee.com/itxinfei
 * 仓库：https://gitee.com/itxinfei/onsite
 * 描述：C 端虚拟号拨打服务单测（08 §2.5，隐私号 AXB，M1 Mock 通道）。
 */
package com.itxinfei.onsite.modules.order.service.impl;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.time.LocalDateTime;

import com.baomidou.mybatisplus.core.MybatisConfiguration;
import com.baomidou.mybatisplus.core.metadata.TableInfoHelper;
import com.itxinfei.onsite.common.error.BusinessException;
import com.itxinfei.onsite.common.error.ParamException;
import com.itxinfei.onsite.modules.order.dto.PrivacyCallResp;
import com.itxinfei.onsite.modules.order.entity.Order;
import com.itxinfei.onsite.modules.order.entity.PrivacyNumberBind;
import com.itxinfei.onsite.modules.order.enums.OrderStatus;
import com.itxinfei.onsite.modules.order.error.OrderErrorCode;
import com.itxinfei.onsite.modules.order.mapper.OrderMapper;
import com.itxinfei.onsite.modules.order.mapper.PrivacyNumberBindMapper;
import com.itxinfei.onsite.modules.order.support.PrivacyNoCipher;
import com.itxinfei.onsite.modules.therapist.api.TherapistApi;
import com.itxinfei.onsite.modules.therapist.api.dto.TherapistDTO;
import com.itxinfei.onsite.modules.user.api.UserApi;
import com.itxinfei.onsite.modules.user.api.dto.UserDTO;

import org.apache.ibatis.builder.MapperBuilderAssistant;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

/**
 * C 端虚拟号拨打服务单测（08 §2.5；AXB M1 Mock）。
 *
 * @author itxinfei-onsite
 * @since 1.0.0
 */
class PrivacyCallServiceImplTest {

    private static final Long USER_ID = 100L;
    private static final String ORDER_NO = "XF20261113001";
    private static final Long ORDER_ID = 12_345L;

    private OrderMapper orderMapper;
    private PrivacyNumberBindMapper privacyNumberBindMapper;
    private UserApi userApi;
    private TherapistApi therapistApi;
    private PrivacyNoCipher privacyNoCipher;
    private PrivacyCallServiceImpl service;

    /** MP Lambda 缓存初始化。 */
    @BeforeAll
    static void initTableInfo() {
        MapperBuilderAssistant assistant = new MapperBuilderAssistant(new MybatisConfiguration(), "");
        TableInfoHelper.initTableInfo(assistant, Order.class);
        TableInfoHelper.initTableInfo(assistant, PrivacyNumberBind.class);
    }

    @BeforeEach
    void setUp() {
        orderMapper = mock(OrderMapper.class);
        privacyNumberBindMapper = mock(PrivacyNumberBindMapper.class);
        userApi = mock(UserApi.class);
        therapistApi = mock(TherapistApi.class);
        privacyNoCipher = mock(PrivacyNoCipher.class);
        when(privacyNoCipher.encrypt(anyString())).thenAnswer(i -> "ENC-" + i.getArgument(0));
        service = new PrivacyCallServiceImpl(orderMapper, privacyNumberBindMapper,
                userApi, therapistApi, privacyNoCipher);
    }

    private Order ownedOrder() {
        Order order = new Order();
        order.setId(ORDER_ID);
        order.setOrderNo(ORDER_NO);
        order.setUserId(USER_ID);
        order.setTherapistId(300L);
        order.setStatus(OrderStatus.IN_SERVICE.getValue());
        return order;
    }

    private UserDTO user(String mobile) {
        UserDTO u = new UserDTO();
        u.setId(USER_ID);
        u.setMobile(mobile);
        return u;
    }

    private TherapistDTO therapist(String mobile) {
        TherapistDTO t = new TherapistDTO();
        t.setId(300L);
        t.setName("王技师");
        t.setMobile(mobile);
        return t;
    }

    private void stubParties(String userMobile, String techMobile) {
        when(userApi.getById(USER_ID)).thenReturn(user(userMobile));
        when(therapistApi.getById(300L)).thenReturn(therapist(techMobile));
    }

    // ==================== 归属校验 ====================

    @Test
    void privacyCallRejectsMissingOrder() {
        when(orderMapper.findByNo("NOT_EXIST")).thenReturn(null);

        assertThatThrownBy(() -> service.privacyCall(USER_ID, "NOT_EXIST"))
                .isInstanceOf(BusinessException.class)
                .satisfies(e -> assertThat(((BusinessException) e).getErrorCode())
                        .isEqualTo(OrderErrorCode.ORDER_NOT_FOUND));
    }

    @Test
    void privacyCallRejectsForeignOrder() {
        Order foreign = ownedOrder();
        foreign.setUserId(999L);
        when(orderMapper.findByNo(ORDER_NO)).thenReturn(foreign);

        assertThatThrownBy(() -> service.privacyCall(USER_ID, ORDER_NO))
                .isInstanceOf(BusinessException.class)
                .satisfies(e -> assertThat(((BusinessException) e).getErrorCode())
                        .isEqualTo(OrderErrorCode.ORDER_NOT_FOUND));
    }

    @Test
    void privacyCallRejectsUnassignedOrder() {
        Order order = ownedOrder();
        order.setTherapistId(null);
        when(orderMapper.findByNo(ORDER_NO)).thenReturn(order);

        assertThatThrownBy(() -> service.privacyCall(USER_ID, ORDER_NO))
                .isInstanceOf(ParamException.class)
                .hasMessageContaining("尚未分配技师");
    }

    // ==================== 绑定失败域 ====================

    @Test
    void privacyCallFailsWhenUserMissing() {
        when(orderMapper.findByNo(ORDER_NO)).thenReturn(ownedOrder());
        when(userApi.getById(USER_ID)).thenReturn(null);
        when(therapistApi.getById(300L)).thenReturn(therapist("13900000000"));

        assertThatThrownBy(() -> service.privacyCall(USER_ID, ORDER_NO))
                .isInstanceOf(BusinessException.class)
                .satisfies(e -> assertThat(((BusinessException) e).getErrorCode())
                        .isEqualTo(OrderErrorCode.PRIVACY_BIND_FAILED));
    }

    @Test
    void privacyCallFailsWhenUserMobileBlank() {
        when(orderMapper.findByNo(ORDER_NO)).thenReturn(ownedOrder());
        stubParties(null, "13900000000");

        assertThatThrownBy(() -> service.privacyCall(USER_ID, ORDER_NO))
                .isInstanceOf(BusinessException.class)
                .satisfies(e -> assertThat(((BusinessException) e).getErrorCode())
                        .isEqualTo(OrderErrorCode.PRIVACY_BIND_FAILED));
    }

    @Test
    void privacyCallFailsWhenTherapistMissingOrMobileBlank() {
        when(orderMapper.findByNo(ORDER_NO)).thenReturn(ownedOrder());
        when(userApi.getById(USER_ID)).thenReturn(user("13800000000"));
        when(therapistApi.getById(300L)).thenReturn(null);

        assertThatThrownBy(() -> service.privacyCall(USER_ID, ORDER_NO))
                .isInstanceOf(BusinessException.class)
                .satisfies(e -> assertThat(((BusinessException) e).getErrorCode())
                        .isEqualTo(OrderErrorCode.PRIVACY_BIND_FAILED));

        when(therapistApi.getById(300L)).thenReturn(therapist(null));
        assertThatThrownBy(() -> service.privacyCall(USER_ID, ORDER_NO))
                .isInstanceOf(BusinessException.class)
                .satisfies(e -> assertThat(((BusinessException) e).getErrorCode())
                        .isEqualTo(OrderErrorCode.PRIVACY_BIND_FAILED));
    }

    @Test
    void privacyCallWrapsUnexpectedExceptionAsBindFailed() {
        when(orderMapper.findByNo(ORDER_NO)).thenReturn(ownedOrder());
        when(userApi.getById(USER_ID)).thenThrow(new IllegalStateException("rpc down"));

        assertThatThrownBy(() -> service.privacyCall(USER_ID, ORDER_NO))
                .isInstanceOf(BusinessException.class)
                .satisfies(e -> assertThat(((BusinessException) e).getErrorCode())
                        .isEqualTo(OrderErrorCode.PRIVACY_BIND_FAILED));
    }

    // ==================== 绑定成功 ====================

    @Test
    void privacyCallInsertsNewBindWithMockAxbNumber() {
        when(orderMapper.findByNo(ORDER_NO)).thenReturn(ownedOrder());
        stubParties("13800000000", "13911112222");
        when(privacyNumberBindMapper.selectOne(any())).thenReturn(null);

        PrivacyCallResp resp = service.privacyCall(USER_ID, ORDER_NO);

        assertThat(resp.axbNo()).isEqualTo("9510012345"); // 12345 % 100000
        assertThat(resp.expireAt()).isAfter(LocalDateTime.now().plusHours(23));

        ArgumentCaptor<PrivacyNumberBind> captor = ArgumentCaptor.forClass(PrivacyNumberBind.class);
        verify(privacyNumberBindMapper).insert(captor.capture());
        PrivacyNumberBind bind = captor.getValue();
        assertThat(bind.getOrderId()).isEqualTo(ORDER_ID);
        assertThat(bind.getBindType()).isEqualTo(1);
        assertThat(bind.getUserRealNo()).isEqualTo("ENC-13800000000");
        assertThat(bind.getTargetRealNo()).isEqualTo("ENC-13911112222");
        assertThat(bind.getProvider()).isEqualTo(1);
        assertThat(bind.getSubSid()).isEqualTo("MOCK-" + ORDER_ID);
        assertThat(bind.getStatus()).isEqualTo(1);
        assertThat(bind.getExpireAt()).isNotNull();
    }

    @Test
    void privacyCallRefreshesExistingBindIdempotently() {
        when(orderMapper.findByNo(ORDER_NO)).thenReturn(ownedOrder());
        stubParties("13800000000", "13911112222");

        PrivacyNumberBind existing = new PrivacyNumberBind();
        existing.setId(1L);
        existing.setOrderId(ORDER_ID);
        existing.setBindType(1);
        existing.setStatus(2); // 曾解绑
        when(privacyNumberBindMapper.selectOne(any())).thenReturn(existing);

        PrivacyCallResp resp = service.privacyCall(USER_ID, ORDER_NO);

        assertThat(resp.axbNo()).isEqualTo("9510012345");
        verify(privacyNumberBindMapper).updateById(existing);
        assertThat(existing.getStatus()).isEqualTo(1);
        assertThat(existing.getAxbNo()).isEqualTo("9510012345");
        assertThat(existing.getUserRealNo()).isEqualTo("ENC-13800000000");
        assertThat(existing.getTargetRealNo()).isEqualTo("ENC-13911112222");
        assertThat(existing.getExpireAt()).isAfter(LocalDateTime.now().plusHours(23));
    }

    @Test
    void privacyCallAcceptsShortMobileForLogMasking() {
        when(orderMapper.findByNo(ORDER_NO)).thenReturn(ownedOrder());
        stubParties("123", "13911112222");
        when(privacyNumberBindMapper.selectOne(any())).thenReturn(null);

        PrivacyCallResp resp = service.privacyCall(USER_ID, ORDER_NO);

        assertThat(resp.axbNo()).isEqualTo("9510012345");
        verify(privacyNumberBindMapper).insert(any(PrivacyNumberBind.class));
    }
}
