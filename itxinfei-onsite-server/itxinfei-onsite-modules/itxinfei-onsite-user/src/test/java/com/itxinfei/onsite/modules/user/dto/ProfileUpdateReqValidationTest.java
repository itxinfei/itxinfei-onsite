/**
 * 作者：心飞为你飞
 * 主页：https://gitee.com/itxinfei
 * 仓库：https://gitee.com/itxinfei/onsite
 * 描述：修改个人资料入参校验边界单测（08 §2.9 PUT /api/v1/user/profile）。
 */
package com.itxinfei.onsite.modules.user.dto;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.Set;

import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validation;
import jakarta.validation.Validator;
import jakarta.validation.ValidatorFactory;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

/**
 * 修改个人资料入参校验边界单测（08 §2.9）。
 *
 * <p>昵称口径 2–20 字符（第 221 批裁决，与原型 c-profile.html 一致）；头像 512、性别 0-2。
 *
 * @author itxinfei-onsite
 * @since 1.0.0
 */
class ProfileUpdateReqValidationTest {

    private static ValidatorFactory factory;
    private static Validator validator;

    @BeforeAll
    static void initValidator() {
        factory = Validation.buildDefaultValidatorFactory();
        validator = factory.getValidator();
    }

    @AfterAll
    static void closeValidator() {
        if (factory != null) {
            factory.close();
        }
    }

    private Set<ConstraintViolation<ProfileUpdateReq>> violations(String nickname, String avatar, Integer gender) {
        return validator.validate(new ProfileUpdateReq(nickname, avatar, gender));
    }

    @Test
    void nicknameAtLowerBoundaryPasses() {
        assertThat(violations("ab", null, 1)).isEmpty();
    }

    @Test
    void nicknameAtUpperBoundaryPasses() {
        assertThat(violations("a".repeat(20), null, 1)).isEmpty();
    }

    @Test
    void nicknameTooShortRejected() {
        assertThat(violations("a", null, 1))
                .singleElement()
                .satisfies(v -> assertThat(v.getMessage()).isEqualTo("昵称长度需 2–20 个字符"));
    }

    @Test
    void nicknameTooLongRejected() {
        assertThat(violations("a".repeat(21), null, 1))
                .singleElement()
                .satisfies(v -> assertThat(v.getMessage()).isEqualTo("昵称长度需 2–20 个字符"));
    }

    @Test
    void nicknameNullSkippedBecausePartialUpdateAllowed() {
        // 资料更新为部分更新语义：null 表示不改该字段（08 §2.9）
        assertThat(violations(null, null, null)).isEmpty();
    }

    @Test
    void genderOutOfRangeRejected() {
        assertThat(violations("ab", null, 3))
                .anySatisfy(v -> assertThat(v.getMessage()).isEqualTo("性别取值非法"));
    }

    @Test
    void avatarTooLongRejected() {
        assertThat(violations("ab", "h".repeat(513), 1))
                .anySatisfy(v -> assertThat(v.getMessage()).isEqualTo("头像 URL 长度不能超过 512"));
    }
}
