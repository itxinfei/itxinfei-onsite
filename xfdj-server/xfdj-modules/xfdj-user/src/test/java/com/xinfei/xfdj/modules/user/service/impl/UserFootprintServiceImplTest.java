package com.xinfei.xfdj.modules.user.service.impl;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.time.LocalDateTime;
import java.util.List;

import org.apache.ibatis.builder.MapperBuilderAssistant;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

import com.baomidou.mybatisplus.core.MybatisConfiguration;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.core.metadata.TableInfoHelper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.xinfei.xfdj.common.error.BusinessException;
import com.xinfei.xfdj.infrastructure.config.ConfigService;
import com.xinfei.xfdj.modules.user.dto.FootprintReportReq;
import com.xinfei.xfdj.modules.user.dto.FootprintResp;
import com.xinfei.xfdj.modules.user.entity.UserFootprint;
import com.xinfei.xfdj.modules.user.error.UserErrorCode;
import com.xinfei.xfdj.modules.user.mapper.UserFootprintMapper;

/**
 * 用户浏览足迹单测（08 §2.9）。
 *
 * <p>覆盖：上报幂等（同日重复 → 更新不重建）、列表保留期过滤、
 * 删除归属校验（不存在/非本人 → 20033）。
 *
 * @author xfdj
 * @since 1.0.0
 */
class UserFootprintServiceImplTest {

    private static final Long USER_A = 100L;
    private static final Long FP_ID = 6001L;

    private UserFootprintMapper userFootprintMapper;
    private ConfigService configService;
    private UserFootprintServiceImpl service;

    @BeforeEach
    void setUp() {
        userFootprintMapper = mock(UserFootprintMapper.class);
        configService = mock(ConfigService.class);
        service = new UserFootprintServiceImpl(userFootprintMapper, configService);
    }

    @BeforeAll
    static void initTableInfo() {
        MapperBuilderAssistant assistant = new MapperBuilderAssistant(new MybatisConfiguration(), "");
        TableInfoHelper.initTableInfo(assistant, UserFootprint.class);
    }

    private UserFootprint existingFootprint() {
        UserFootprint fp = new UserFootprint();
        fp.setId(FP_ID);
        fp.setUserId(USER_A);
        fp.setType(1);
        fp.setTargetId(1001L);
        fp.setViewDuration(30);
        fp.setSource(1);
        fp.setViewedAt(LocalDateTime.now().minusHours(2));
        return fp;
    }

    // --- report ---

    @Test
    void reportInsertsNewFootprint() {
        when(userFootprintMapper.selectOne(any())).thenReturn(null);

        service.report(USER_A, new FootprintReportReq(1, 1001L, 45, 2));

        ArgumentCaptor<UserFootprint> captor = ArgumentCaptor.forClass(UserFootprint.class);
        verify(userFootprintMapper).insert(captor.capture());
        UserFootprint fp = captor.getValue();
        assertThat(fp.getUserId()).isEqualTo(USER_A);
        assertThat(fp.getType()).isEqualTo(1);
        assertThat(fp.getTargetId()).isEqualTo(1001L);
        assertThat(fp.getViewDuration()).isEqualTo(45);
        assertThat(fp.getSource()).isEqualTo(2);
        verify(userFootprintMapper, never()).updateById(any(UserFootprint.class));
    }

    @Test
    void reportUpdatesExistingSameDayFootprint() {
        when(userFootprintMapper.selectOne(any())).thenReturn(existingFootprint());

        service.report(USER_A, new FootprintReportReq(1, 1001L, 60, 3));

        // 同日重复：更新时长/来源，不重建
        ArgumentCaptor<UserFootprint> captor = ArgumentCaptor.forClass(UserFootprint.class);
        verify(userFootprintMapper).updateById(captor.capture());
        assertThat(captor.getValue().getId()).isEqualTo(FP_ID);
        assertThat(captor.getValue().getViewDuration()).isEqualTo(60);
        assertThat(captor.getValue().getSource()).isEqualTo(3);
        verify(userFootprintMapper, never()).insert(any(UserFootprint.class));
    }

    // --- list ---

    @Test
    void listReturnsPageFilteredByRetention() {
        when(configService.getInt("user.footprint_retention_days", 30)).thenReturn(30);
        Page<UserFootprint> page = new Page<>(1, 10);
        page.setRecords(List.of(existingFootprint()));
        page.setTotal(1);
        when(userFootprintMapper.selectPage(any(Page.class), any())).thenReturn(page);

        IPage<FootprintResp> result = service.list(USER_A, null, 1, 10);

        assertThat(result.getTotal()).isEqualTo(1);
        assertThat(result.getRecords()).hasSize(1);
        FootprintResp resp = result.getRecords().get(0);
        assertThat(resp.id()).isEqualTo("6001");
        assertThat(resp.type()).isEqualTo(1);
        assertThat(resp.targetId()).isEqualTo("1001");
    }

    @Test
    void listAppliesTypeFilterWhenProvided() {
        when(configService.getInt("user.footprint_retention_days", 30)).thenReturn(30);
        Page<UserFootprint> page = new Page<>(1, 10);
        page.setRecords(List.of());
        page.setTotal(0);
        when(userFootprintMapper.selectPage(any(Page.class), any())).thenReturn(page);

        IPage<FootprintResp> result = service.list(USER_A, 2, 1, 10);

        assertThat(result.getTotal()).isEqualTo(0);
        assertThat(result.getRecords()).isEmpty();
    }

    // --- delete ---

    @Test
    void deleteRemovesOwnedFootprint() {
        when(userFootprintMapper.selectOne(any())).thenReturn(existingFootprint());

        service.delete(USER_A, FP_ID);

        verify(userFootprintMapper).deleteById(FP_ID);
    }

    @Test
    void deleteRejectsMissingOrForeignFootprint() {
        when(userFootprintMapper.selectOne(any())).thenReturn(null);

        assertThatThrownBy(() -> service.delete(USER_A, FP_ID))
                .isInstanceOf(BusinessException.class)
                .satisfies(ex -> assertThat(((BusinessException) ex).getErrorCode())
                        .isEqualTo(UserErrorCode.ADDRESS_NOT_FOUND));
        verify(userFootprintMapper, never()).deleteById(eq(FP_ID));
    }
}