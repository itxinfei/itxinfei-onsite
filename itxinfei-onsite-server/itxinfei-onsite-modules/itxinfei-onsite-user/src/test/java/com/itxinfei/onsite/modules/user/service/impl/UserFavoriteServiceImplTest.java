/**
 * 作者：心飞为你飞
 * 主页：https://gitee.com/itxinfei
 * 仓库：https://gitee.com/itxinfei/onsite
 * 描述：技师收藏单测（08 §2.9 toggle/list）。
 */
package com.itxinfei.onsite.modules.user.service.impl;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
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

import com.baomidou.mybatisplus.core.MybatisConfiguration;
import com.baomidou.mybatisplus.core.metadata.TableInfoHelper;
import com.itxinfei.onsite.modules.user.dto.FavoriteToggleResp;
import com.itxinfei.onsite.modules.user.dto.UserFavoriteResp;
import com.itxinfei.onsite.modules.user.entity.UserFavorite;
import com.itxinfei.onsite.modules.user.mapper.UserFavoriteMapper;

/**
 * 技师收藏单测（08 §2.9 toggle/list）。
 *
 * <p>覆盖：toggle 幂等切换（收藏→取消/未收藏→收藏）、收藏列表。
 *
 * @author itxinfei-onsite
 * @since 1.0.0
 */
class UserFavoriteServiceImplTest {

    private static final Long USER_A = 100L;
    private static final Long THERAPIST_A = 300L;

    private UserFavoriteMapper userFavoriteMapper;
    private UserFavoriteServiceImpl service;

    @BeforeEach
    void setUp() {
        userFavoriteMapper = mock(UserFavoriteMapper.class);
        service = new UserFavoriteServiceImpl(userFavoriteMapper);
    }

    @BeforeAll
    static void initTableInfo() {
        MapperBuilderAssistant assistant = new MapperBuilderAssistant(new MybatisConfiguration(), "");
        TableInfoHelper.initTableInfo(assistant, UserFavorite.class);
    }

    @Test
    void toggleAddsWhenNotFavorited() {
        when(userFavoriteMapper.selectOne(any())).thenReturn(null);
        FavoriteToggleResp resp = service.toggle(USER_A, THERAPIST_A);
        assertThat(resp.favorited()).isTrue();
        assertThat(resp.therapistId()).isEqualTo("300");
        verify(userFavoriteMapper).insert(any(UserFavorite.class));
    }

    @Test
    void toggleRemovesWhenAlreadyFavorited() {
        UserFavorite existing = new UserFavorite();
        existing.setId(1L);
        existing.setUserId(USER_A);
        existing.setTherapistId(THERAPIST_A);
        when(userFavoriteMapper.selectOne(any())).thenReturn(existing);

        FavoriteToggleResp resp = service.toggle(USER_A, THERAPIST_A);

        assertThat(resp.favorited()).isFalse();
        verify(userFavoriteMapper).deleteById(1L);
        verify(userFavoriteMapper, never()).insert(any(UserFavorite.class));
    }

    @Test
    void listReturnsUserFavorites() {
        UserFavorite f = new UserFavorite();
        f.setId(1L);
        f.setUserId(USER_A);
        f.setTherapistId(THERAPIST_A);
        f.setCreatedAt(LocalDateTime.of(2026, 11, 14, 10, 0));
        when(userFavoriteMapper.selectList(any())).thenReturn(List.of(f));

        List<UserFavoriteResp> list = service.list(USER_A);

        assertThat(list).hasSize(1);
        assertThat(list.get(0).therapistId()).isEqualTo("300");
    }
}