/**
 * 作者：心飞为你飞
 * 主页：https://gitee.com/itxinfei
 * 仓库：https://gitee.com/itxinfei/onsite
 * 描述：地址越权防护单测（11 Week5 行 131 场景 2：用户 A 不可改/删用户 B 地址）。
 */
package com.itxinfei.onsite.modules.user.service.impl;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.math.BigDecimal;
import java.util.List;

import com.baomidou.mybatisplus.core.MybatisConfiguration;
import com.baomidou.mybatisplus.core.metadata.TableInfoHelper;
import com.itxinfei.onsite.common.error.BusinessException;
import com.itxinfei.onsite.infrastructure.config.ConfigService;
import com.itxinfei.onsite.modules.user.dto.UserAddressCreateReq;
import com.itxinfei.onsite.modules.user.dto.UserAddressResp;
import com.itxinfei.onsite.modules.user.dto.UserAddressUpdateReq;
import com.itxinfei.onsite.modules.user.entity.UserAddress;
import com.itxinfei.onsite.modules.user.error.UserErrorCode;
import com.itxinfei.onsite.modules.user.mapper.UserAddressMapper;

import org.apache.ibatis.builder.MapperBuilderAssistant;
import org.mockito.ArgumentCaptor;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/**
 * 地址越权防护单测（11 Week5 行 131 场景 2：用户 A 不可改/删用户 B 地址）。
 *
 * <p>核心断言：requireOwned 以 id+userId 双条件查询，跨用户查不到即抛
 * ADDRESS_NOT_FOUND(20033 兜底)，不存在与无权不可区分。
 *
 * @author itxinfei-onsite
 * @since 1.0.0
 */
class UserAddressServiceImplTest {

    private static final Long USER_A = 100L;
    private static final Long USER_B = 200L;
    private static final Long ADDR_ID = 9L;

    private UserAddressMapper mapper;
    private ConfigService configService;
    private UserAddressServiceImpl service;

    @BeforeEach
    void setUp() {
        mapper = mock(UserAddressMapper.class);
        configService = mock(ConfigService.class);
        service = new UserAddressServiceImpl(mapper, configService);
    }

    /** MP Lambda 缓存初始化：纯单测不启动 Spring，LambdaWrapper 取列名需实体 TableInfo。 */
    @BeforeAll
    static void initTableInfo() {
        MapperBuilderAssistant assistant = new MapperBuilderAssistant(new MybatisConfiguration(), "");
        TableInfoHelper.initTableInfo(assistant, UserAddress.class);
    }

    private UserAddress ownedBy(Long userId) {
        UserAddress addr = new UserAddress();
        addr.setId(ADDR_ID);
        addr.setUserId(userId);
        addr.setName("张三");
        addr.setMobile("13812345678");
        addr.setIsDefault(0);
        return addr;
    }

    @Test
    void updateRejectsForeignAddress() {
        // 跨用户：id+userId 双条件查不到 → null
        when(mapper.selectOne(any())).thenReturn(null);
        assertThatThrownBy(() -> service.update(USER_A, ADDR_ID,
                new UserAddressUpdateReq("李四", null, null, null, null, null, null, null, null, null)))
                .isInstanceOf(BusinessException.class)
                .satisfies(ex -> assertThat(((BusinessException) ex).getErrorCode())
                        .isEqualTo(UserErrorCode.ADDRESS_NOT_FOUND));
        verify(mapper, never()).update(any(), any());
    }

    @Test
    void deleteRejectsForeignAddress() {
        when(mapper.selectOne(any())).thenReturn(null);
        assertThatThrownBy(() -> service.delete(USER_A, ADDR_ID))
                .isInstanceOf(BusinessException.class)
                .satisfies(ex -> assertThat(((BusinessException) ex).getErrorCode())
                        .isEqualTo(UserErrorCode.ADDRESS_NOT_FOUND));
        verify(mapper, never()).deleteById(anyLong());
    }

    @Test
    void setDefaultRejectsForeignAddress() {
        when(mapper.selectOne(any())).thenReturn(null);
        assertThatThrownBy(() -> service.setDefault(USER_A, ADDR_ID))
                .isInstanceOf(BusinessException.class)
                .satisfies(ex -> assertThat(((BusinessException) ex).getErrorCode())
                        .isEqualTo(UserErrorCode.ADDRESS_NOT_FOUND));
        verify(mapper, never()).updateById(any(UserAddress.class));
    }

    @Test
    void deleteAllowsOwnAddress() {
        when(mapper.selectOne(any())).thenReturn(ownedBy(USER_A));
        service.delete(USER_A, ADDR_ID);
        verify(mapper).deleteById(ADDR_ID);
    }

    @Test
    void foreignAndMissingBothReportSameCode() {
        // 防探测：不存在与无权同报 20034（24 v1.6，O-60 关闭）
        when(mapper.selectOne(any())).thenReturn(null);
        String updateCode = catchCode(() -> service.update(USER_A, ADDR_ID,
                new UserAddressUpdateReq(null, null, null, null, null, null, null, null, null, null)));
        String deleteCode = catchCode(() -> service.delete(USER_A, ADDR_ID));
        assertThat(updateCode).isEqualTo(deleteCode).isEqualTo("20034");
    }

    // ===== list / create / update / setDefault 正常路径与上限分支 =====

    private UserAddressCreateReq createReq(Boolean isDefault) {
        return new UserAddressCreateReq("张三", "13812345678", "浙江省", "杭州市", "西湖区", "文三路",
                "文三路 100 号", new BigDecimal("120.12"), new BigDecimal("30.26"), isDefault);
    }

    private void givenInsertAssignsId(Long id) {
        doAnswer(inv -> {
            ((UserAddress) inv.getArgument(0)).setId(id);
            return 1;
        }).when(mapper).insert(any(UserAddress.class));
    }

    @Test
    void listReturnsMappedResponses() {
        UserAddress addr = new UserAddress();
        addr.setId(ADDR_ID);
        addr.setUserId(USER_A);
        addr.setName("张三");
        addr.setMobile("13812345678");
        addr.setProvince("浙江省");
        addr.setCity("杭州市");
        addr.setDistrict("西湖区");
        addr.setStreet("文三路");
        addr.setAddress("文三路 100 号");
        addr.setLongitude(new BigDecimal("120.12"));
        addr.setLatitude(new BigDecimal("30.26"));
        addr.setIsDefault(1);
        when(mapper.selectList(any())).thenReturn(List.of(addr));

        List<UserAddressResp> result = service.list(USER_A);

        assertThat(result).hasSize(1);
        UserAddressResp resp = result.get(0);
        assertThat(resp.id()).isEqualTo(String.valueOf(ADDR_ID));
        assertThat(resp.name()).isEqualTo("张三");
        assertThat(resp.mobile()).isEqualTo("13812345678");
        assertThat(resp.province()).isEqualTo("浙江省");
        assertThat(resp.city()).isEqualTo("杭州市");
        assertThat(resp.district()).isEqualTo("西湖区");
        assertThat(resp.street()).isEqualTo("文三路");
        assertThat(resp.address()).isEqualTo("文三路 100 号");
        assertThat(resp.longitude()).isEqualByComparingTo("120.12");
        assertThat(resp.latitude()).isEqualByComparingTo("30.26");
        assertThat(resp.isDefault()).isEqualTo(1);
    }

    @Test
    void createNonDefaultInsertsWithoutClearingOldDefault() {
        when(configService.getInt("user.address_max_count", 10)).thenReturn(10);
        when(mapper.selectCount(any())).thenReturn(0L);
        givenInsertAssignsId(ADDR_ID);

        Long id = service.create(USER_A, createReq(false));

        assertThat(id).isEqualTo(ADDR_ID);
        ArgumentCaptor<UserAddress> captor = ArgumentCaptor.forClass(UserAddress.class);
        verify(mapper).insert(captor.capture());
        UserAddress saved = captor.getValue();
        assertThat(saved.getUserId()).isEqualTo(USER_A);
        assertThat(saved.getName()).isEqualTo("张三");
        assertThat(saved.getMobile()).isEqualTo("13812345678");
        assertThat(saved.getProvince()).isEqualTo("浙江省");
        assertThat(saved.getCity()).isEqualTo("杭州市");
        assertThat(saved.getDistrict()).isEqualTo("西湖区");
        assertThat(saved.getStreet()).isEqualTo("文三路");
        assertThat(saved.getAddress()).isEqualTo("文三路 100 号");
        assertThat(saved.getLongitude()).isEqualByComparingTo("120.12");
        assertThat(saved.getLatitude()).isEqualByComparingTo("30.26");
        assertThat(saved.getIsDefault()).isZero();
        verify(mapper, never()).update(any(), any());
    }

    @Test
    void createDefaultClearsOldDefaultBeforeInsert() {
        when(configService.getInt("user.address_max_count", 10)).thenReturn(10);
        when(mapper.selectCount(any())).thenReturn(0L);
        givenInsertAssignsId(ADDR_ID);

        service.create(USER_A, createReq(true));

        verify(mapper).update(any(), any());
        ArgumentCaptor<UserAddress> captor = ArgumentCaptor.forClass(UserAddress.class);
        verify(mapper).insert(captor.capture());
        assertThat(captor.getValue().getIsDefault()).isEqualTo(1);
    }

    @Test
    void createRejectsWhenLimitExceeded() {
        when(configService.getInt("user.address_max_count", 10)).thenReturn(10);
        when(mapper.selectCount(any())).thenReturn(10L);

        assertThatThrownBy(() -> service.create(USER_A, createReq(null)))
                .isInstanceOf(BusinessException.class)
                .satisfies(ex -> assertThat(((BusinessException) ex).getErrorCode())
                        .isEqualTo(UserErrorCode.ADDRESS_LIMIT_EXCEEDED));
        verify(mapper, never()).insert(any(UserAddress.class));
    }

    @Test
    void createPassesWhenCountUnknown() {
        when(configService.getInt("user.address_max_count", 10)).thenReturn(10);
        when(mapper.selectCount(any())).thenReturn(null);
        givenInsertAssignsId(ADDR_ID);

        assertThat(service.create(USER_A, createReq(null))).isEqualTo(ADDR_ID);
        verify(mapper).insert(any(UserAddress.class));
    }

    @Test
    void updateAppliesAllFieldsAndSetsDefaultAtomically() {
        when(mapper.selectOne(any())).thenReturn(ownedBy(USER_A));
        UserAddressUpdateReq req = new UserAddressUpdateReq("李四", "13900000000", "江苏省", "南京市", "玄武区",
                "中山路", "中山路 1 号", new BigDecimal("118.79"), new BigDecimal("32.06"), true);

        service.update(USER_A, ADDR_ID, req);

        // G5：一次清除原默认 + 一次更新本条，共 2 次 update
        verify(mapper, times(2)).update(any(), any());
        verify(mapper, never()).updateById(any(UserAddress.class));
    }

    @Test
    void updatePartialFieldsKeepsNullUntouched() {
        when(mapper.selectOne(any())).thenReturn(ownedBy(USER_A));
        UserAddressUpdateReq req = new UserAddressUpdateReq("王五", null, null, null, null, null, null, null, null, null);

        service.update(USER_A, ADDR_ID, req);

        verify(mapper).update(any(), any());
        verify(mapper, never()).updateById(any(UserAddress.class));
    }

    @Test
    void setDefaultClearsOldDefaultThenMarksGivenAsDefault() {
        when(mapper.selectOne(any())).thenReturn(ownedBy(USER_A));

        service.setDefault(USER_A, ADDR_ID);

        verify(mapper).update(any(), any());
        ArgumentCaptor<UserAddress> captor = ArgumentCaptor.forClass(UserAddress.class);
        verify(mapper).updateById(captor.capture());
        assertThat(captor.getValue().getId()).isEqualTo(ADDR_ID);
        assertThat(captor.getValue().getIsDefault()).isEqualTo(1);
    }

    private String catchCode(Runnable action) {
        try {
            action.run();
            throw new AssertionError("应抛 BusinessException");
        } catch (BusinessException ex) {
            return String.valueOf(ex.getErrorCode().getCode());
        }
    }
}