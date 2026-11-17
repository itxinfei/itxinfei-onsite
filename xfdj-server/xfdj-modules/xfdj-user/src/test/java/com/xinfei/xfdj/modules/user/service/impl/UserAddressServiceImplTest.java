/**
 * 作者：心飞为你飞
 * 主页：https://gitee.com/itxinfei
 * 仓库：https://gitee.com/itxinfei/xfdj
 * 描述：地址越权防护单测（11 Week5 行 131 场景 2：用户 A 不可改/删用户 B 地址）。
 */
package com.xinfei.xfdj.modules.user.service.impl;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.baomidou.mybatisplus.core.MybatisConfiguration;
import com.baomidou.mybatisplus.core.metadata.TableInfoHelper;
import com.xinfei.xfdj.common.error.BusinessException;
import com.xinfei.xfdj.infrastructure.config.ConfigService;
import com.xinfei.xfdj.modules.user.dto.UserAddressUpdateReq;
import com.xinfei.xfdj.modules.user.entity.UserAddress;
import com.xinfei.xfdj.modules.user.error.UserErrorCode;
import com.xinfei.xfdj.modules.user.mapper.UserAddressMapper;

import org.apache.ibatis.builder.MapperBuilderAssistant;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/**
 * 地址越权防护单测（11 Week5 行 131 场景 2：用户 A 不可改/删用户 B 地址）。
 *
 * <p>核心断言：requireOwned 以 id+userId 双条件查询，跨用户查不到即抛
 * ADDRESS_NOT_FOUND(20033 兜底)，不存在与无权不可区分。
 *
 * @author xfdj
 * @since 1.0.0
 */
class UserAddressServiceImplTest {

    private static final Long USER_A = 100L;
    private static final Long USER_B = 200L;
    private static final Long ADDR_ID = 9L;

    private UserAddressMapper mapper;
    private UserAddressServiceImpl service;

    @BeforeEach
    void setUp() {
        mapper = mock(UserAddressMapper.class);
        service = new UserAddressServiceImpl(mapper, mock(ConfigService.class));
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

    private String catchCode(Runnable action) {
        try {
            action.run();
            throw new AssertionError("应抛 BusinessException");
        } catch (BusinessException ex) {
            return String.valueOf(ex.getErrorCode().getCode());
        }
    }
}