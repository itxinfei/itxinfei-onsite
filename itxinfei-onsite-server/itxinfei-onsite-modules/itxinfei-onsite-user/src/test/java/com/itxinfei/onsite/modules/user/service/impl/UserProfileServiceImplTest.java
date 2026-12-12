/**
 * 作者：心飞为你飞
 * 主页：https://gitee.com/itxinfei
 * 仓库：https://gitee.com/itxinfei/onsite
 * 描述：个人资料单测（08 §2.9）。
 */
package com.itxinfei.onsite.modules.user.service.impl;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import com.itxinfei.onsite.common.error.BusinessException;
import com.itxinfei.onsite.modules.user.api.UserApi;
import com.itxinfei.onsite.modules.user.dto.ProfileUpdateReq;
import com.itxinfei.onsite.modules.user.dto.UserProfileResp;
import com.itxinfei.onsite.modules.user.api.dto.UserDTO;
import com.itxinfei.onsite.modules.user.error.UserErrorCode;

/**
 * 个人资料单测（08 §2.9）。
 *
 * <p>覆盖：资料查询（mobile 脱敏）、资料更新（仅可改字段）。
 *
 * @author itxinfei-onsite
 * @since 1.0.0
 */
class UserProfileServiceImplTest {

    private static final Long USER_A = 100L;

    private UserApi userApi;
    private UserProfileServiceImpl service;

    @BeforeEach
    void setUp() {
        userApi = mock(UserApi.class);
        service = new UserProfileServiceImpl(userApi);
    }

    private UserDTO sampleUser() {
        UserDTO user = new UserDTO();
        user.setId(USER_A);
        user.setMobile("13800138000");
        user.setNickname("小明");
        user.setGender(1);
        user.setFaceVerify(1);
        user.setStatus(1);
        return user;
    }

    @Test
    void getProfileMasksMobile() {
        when(userApi.getById(USER_A)).thenReturn(sampleUser());
        UserProfileResp resp = service.getProfile(USER_A);
        assertThat(resp.mobile()).isEqualTo("138****8000"); // 脱敏
        assertThat(resp.nickname()).isEqualTo("小明");
        assertThat(resp.id()).isEqualTo("100");
    }

    @Test
    void getProfileRejectsMissingUser() {
        when(userApi.getById(USER_A)).thenReturn(null);
        assertThatThrownBy(() -> service.getProfile(USER_A))
                .isInstanceOf(BusinessException.class)
                .satisfies(ex -> assertThat(((BusinessException) ex).getErrorCode())
                        .isEqualTo(UserErrorCode.TOKEN_INVALID));
    }

    @Test
    void updateProfileUpdatesMutableFieldsOnly() {
        UserDTO user = sampleUser();
        when(userApi.getById(USER_A)).thenReturn(user);

        service.updateProfile(USER_A, new ProfileUpdateReq("新昵称", "new-avatar.png", 2));

        assertThat(user.getNickname()).isEqualTo("新昵称");
        assertThat(user.getAvatar()).isEqualTo("new-avatar.png");
        assertThat(user.getGender()).isEqualTo(2);
        verify(userApi).updateById(any(UserDTO.class));
    }

    @Test
    void updateProfileSkipsNullFields() {
        UserDTO user = sampleUser();
        user.setNickname("原昵称");
        user.setGender(1);
        when(userApi.getById(USER_A)).thenReturn(user);

        service.updateProfile(USER_A, new ProfileUpdateReq(null, null, null));

        // null 字段不覆盖
        assertThat(user.getNickname()).isEqualTo("原昵称");
        assertThat(user.getGender()).isEqualTo(1);
        verify(userApi).updateById(any(UserDTO.class));
    }
}