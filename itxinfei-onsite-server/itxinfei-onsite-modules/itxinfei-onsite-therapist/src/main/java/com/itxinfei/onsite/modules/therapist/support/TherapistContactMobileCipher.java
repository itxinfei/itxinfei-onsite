/**
 * 作者：心飞为你飞
 * 主页：https://gitee.com/itxinfei
 * 仓库：https://gitee.com/itxinfei/onsite
 * 描述：技师紧急联系人手机号 AES-256-GCM 加密器（08 §5.28「手机号 AES-256+KMS 加密存储」）。
 */
package com.itxinfei.onsite.modules.therapist.support;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.util.Base64;

import javax.crypto.Cipher;
import javax.crypto.spec.GCMParameterSpec;
import javax.crypto.spec.SecretKeySpec;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import lombok.extern.slf4j.Slf4j;

/**
 * 技师紧急联系人手机号 AES-256-GCM 加密器（08 §5.28，与 itxinfei-onsite-user 的 {@code ContactMobileCipher} 同口径）。
 *
 * <p>M1 口径：密钥来自环境变量 {@code ITXINFEI_ONSITE_CONTACT_MOBILE_AES_KEY}（Base64 编码 32 字节），
 * 未配置时使用 dev 兜底种子派生密钥（非真实凭据、仅本地开发，启动打 WARN）；
 * KMS 托管 = M2（26 §8 分级密钥体系）。密文格式：{@code Base64(iv[12] || GCM ciphertext)}（tag 128bit 内嵌）。
 *
 * <p>O-115 乙案落位 itxinfei-onsite-therapist（与 user 侧各自私有，M2 归位 itxinfei-onsite-common 加密组件）；
 * 两端共用同一环境变量密钥，历史数据可互解；密钥不入代码不入日志（13 安全红线）。
 *
 * @author itxinfei-onsite
 * @since 1.0.0
 */
@Slf4j
@Component
public class TherapistContactMobileCipher {

    /** 环境变量键名（Base64 32 字节密钥；配置属部署环境，不入仓库）。 */
    private static final String KEY_ENV = "ITXINFEI_ONSITE_CONTACT_MOBILE_AES_KEY";

    /** dev 兜底种子（占位非密钥，仅未配置环境变量时使用，M2 接 KMS 移除）。 */
    private static final String DEV_SEED = "itxinfei-onsite-dev-only-contact-mobile-seed(M2-KMS)";

    /** GCM IV 字节数（96bit 标准推荐）。 */
    private static final int IV_LENGTH = 12;

    /** GCM tag 长度（128bit）。 */
    private static final int TAG_BITS = 128;

    private final byte[] keyBytes;
    private final SecureRandom random = new SecureRandom();

    public TherapistContactMobileCipher(@Value("${ITXINFEI_ONSITE_CONTACT_MOBILE_AES_KEY:}") String envKey) {
        this.keyBytes = resolveKey(envKey);
    }

    /** 加密：明文手机号 → Base64(iv||ciphertext)。 */
    public String encrypt(String plaintext) {
        try {
            byte[] iv = new byte[IV_LENGTH];
            random.nextBytes(iv);
            Cipher cipher = Cipher.getInstance("AES/GCM/NoPadding");
            cipher.init(Cipher.ENCRYPT_MODE, new SecretKeySpec(keyBytes, "AES"), new GCMParameterSpec(TAG_BITS, iv));
            byte[] ct = cipher.doFinal(plaintext.getBytes(StandardCharsets.UTF_8));
            byte[] out = new byte[iv.length + ct.length];
            System.arraycopy(iv, 0, out, 0, iv.length);
            System.arraycopy(ct, 0, out, iv.length, ct.length);
            return Base64.getEncoder().encodeToString(out);
        } catch (Exception e) {
            throw new IllegalStateException("技师联系人手机号加密失败", e);
        }
    }

    /** 解密：Base64(iv||ciphertext) → 明文手机号（仅服务端尾号脱敏等受控用途）。 */
    public String decrypt(String encoded) {
        try {
            byte[] all = Base64.getDecoder().decode(encoded);
            Cipher cipher = Cipher.getInstance("AES/GCM/NoPadding");
            cipher.init(Cipher.DECRYPT_MODE, new SecretKeySpec(keyBytes, "AES"),
                    new GCMParameterSpec(TAG_BITS, all, 0, IV_LENGTH));
            byte[] pt = cipher.doFinal(all, IV_LENGTH, all.length - IV_LENGTH);
            return new String(pt, StandardCharsets.UTF_8);
        } catch (Exception e) {
            throw new IllegalStateException("技师联系人手机号解密失败", e);
        }
    }

    private static byte[] resolveKey(String envKey) {
        if (envKey != null && !envKey.isBlank()) {
            byte[] key = Base64.getDecoder().decode(envKey);
            if (key.length != 32) {
                throw new IllegalStateException(KEY_ENV + " 须为 Base64 编码的 32 字节（256bit）密钥");
            }
            return key;
        }
        // dev 兜底：种子 SHA-256 派生 256bit（非真实凭据，M2 接 KMS 移除）
        log.warn("[TherapistContactMobileCipher] 环境变量 {} 未配置，使用 dev 兜底种子派生密钥（仅本地开发，M2 接 KMS 移除）", KEY_ENV);
        try {
            return MessageDigest.getInstance("SHA-256").digest(DEV_SEED.getBytes(StandardCharsets.UTF_8));
        } catch (Exception e) {
            throw new IllegalStateException("dev 兜底密钥派生失败", e);
        }
    }
}
