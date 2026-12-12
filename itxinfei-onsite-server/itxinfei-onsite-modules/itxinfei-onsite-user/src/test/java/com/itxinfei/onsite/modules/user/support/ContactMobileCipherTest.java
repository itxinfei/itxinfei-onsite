/**
 * 作者：心飞为你飞
 * 主页：https://gitee.com/itxinfei
 * 仓库：https://gitee.com/itxinfei/onsite
 * 描述：联系人手机号加密器单测（08 §5.28 AES-256-GCM 加密存储口径）。
 */
package com.itxinfei.onsite.modules.user.support;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.util.Base64;

import org.junit.jupiter.api.Test;

/**
 * 联系人手机号加密器单测（08 §5.28 AES-256-GCM 加密存储口径）。
 *
 * @author itxinfei-onsite
 * @since 1.0.0
 */
class ContactMobileCipherTest {

    /** Base64 编码的 32 字节测试密钥（仅测试域，非真实凭据）。 */
    private static final String TEST_KEY = Base64.getEncoder().encodeToString(new byte[32]);

    @Test
    void encryptDecryptRoundtrip() {
        ContactMobileCipher cipher = new ContactMobileCipher(TEST_KEY);
        String plain = "13812345678";
        String enc = cipher.encrypt(plain);
        assertThat(enc).isNotEqualTo(plain);
        assertThat(cipher.decrypt(enc)).isEqualTo(plain);
    }

    @Test
    void encryptSamePlaintextYieldsDifferentCiphertext() {
        ContactMobileCipher cipher = new ContactMobileCipher(TEST_KEY);
        // GCM 随机 IV：同明文两次加密密文必不同
        assertThat(cipher.encrypt("13812345678")).isNotEqualTo(cipher.encrypt("13812345678"));
    }

    @Test
    void devFallbackKeyWorksWhenEnvBlank() {
        ContactMobileCipher cipher = new ContactMobileCipher("");
        String enc = cipher.encrypt("13998887777");
        assertThat(cipher.decrypt(enc)).isEqualTo("13998887777");
    }

    @Test
    void rejectsNon256BitKey() {
        String badKey = Base64.getEncoder().encodeToString(new byte[16]);
        assertThatThrownBy(() -> new ContactMobileCipher(badKey))
                .isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("32 字节");
    }
}
