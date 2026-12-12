/**
 * 作者：心飞为你飞
 * 主页：https://gitee.com/itxinfei
 * 仓库：https://gitee.com/itxinfei/onsite
 * 描述：合同 PII AES-256-GCM 加密器（07 §2B party_b_* 密文列  08 §5.30 B11）。
 */
package com.itxinfei.onsite.modules.merchant.support;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.util.Base64;

import javax.crypto.Cipher;
import javax.crypto.spec.GCMParameterSpec;
import javax.crypto.spec.SecretKeySpec;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import lombok.extern.slf4j.Slf4j;

/**
 * 合同 PII AES-256-GCM 加密器（07 §2B「party_b_id_card/party_b_phone AES-256 密文」）。
 *
 * <p>M1 口径：密钥来自环境变量 {@code ITXINFEI_ONSITE_MERCHANT_PII_AES_KEY}（Base64 编码 32 字节），
 * 未配置时使用 dev 兜底种子派生密钥（非真实凭据、仅本地开发，启动打 WARN）；
 * KMS 托管 = M2（26 §8 分级密钥体系）。密文格式：原始字节 {@code iv[12] || GCM ciphertext}
 * （tag 128bit 内嵌），直接落 VARBINARY 列。SHA-256 索引 hash 供三要素核验/登录匹配
 * （明文字段不落库，07 §3）。
 *
 * <p>范式同 itxinfei-onsite-order PrivacyNoCipher / itxinfei-onsite-user ContactMobileCipher（模块内私有 support，
 * M2 归位 itxinfei-onsite-common 加密组件）；密钥不入代码不入日志（13 安全红线）。
 *
 * @author itxinfei-onsite
 * @since 1.0.0
 */
@Slf4j
@Component
public class ContractPiiCipher {

    /** 环境变量键名（Base64 32 字节密钥；配置属部署环境，不入仓库）。 */
    private static final String KEY_ENV = "ITXINFEI_ONSITE_MERCHANT_PII_AES_KEY";

    /** dev 兜底种子（占位非密钥，仅未配置环境变量时使用，M2 接 KMS 移除）。 */
    private static final String DEV_SEED = "itxinfei-onsite-dev-only-merchant-pii-seed(M2-KMS)";

    /** GCM IV 字节数（96bit 标准推荐）。 */
    private static final int IV_LENGTH = 12;

    /** GCM tag 长度（128bit）。 */
    private static final int TAG_BITS = 128;

    private final byte[] keyBytes;
    private final SecureRandom random = new SecureRandom();

    public ContractPiiCipher(@Value("${ITXINFEI_ONSITE_MERCHANT_PII_AES_KEY:}") String envKey) {
        this.keyBytes = resolveKey(envKey);
    }

    /** 加密：乙方身份证/手机明文 → 原始字节 iv||ciphertext（落 VARBINARY 列）。 */
    public byte[] encrypt(String plaintext) {
        try {
            byte[] iv = new byte[IV_LENGTH];
            random.nextBytes(iv);
            Cipher cipher = Cipher.getInstance("AES/GCM/NoPadding");
            cipher.init(Cipher.ENCRYPT_MODE, new SecretKeySpec(keyBytes, "AES"),
                    new GCMParameterSpec(TAG_BITS, iv));
            byte[] ct = cipher.doFinal(plaintext.getBytes(StandardCharsets.UTF_8));
            byte[] out = new byte[iv.length + ct.length];
            System.arraycopy(iv, 0, out, 0, iv.length);
            System.arraycopy(ct, 0, out, iv.length, ct.length);
            return out;
        } catch (Exception e) {
            throw new IllegalStateException("合同 PII 加密失败", e);
        }
    }

    /** SHA-256 索引 hash（07 party_b_*_hash CHAR(64)，64 位小写 hex）。 */
    public String sha256Hex(String plaintext) {
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            byte[] digest = md.digest(plaintext.getBytes(StandardCharsets.UTF_8));
            StringBuilder sb = new StringBuilder(64);
            for (byte b : digest) {
                sb.append(String.format("%02x", b));
            }
            return sb.toString();
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException("SHA-256 不可用", e);
        }
    }

    private byte[] resolveKey(String envKey) {
        if (envKey != null && !envKey.isBlank()) {
            byte[] key = Base64.getDecoder().decode(envKey.trim());
            if (key.length != 32) {
                throw new IllegalStateException(KEY_ENV + " 必须为 Base64 编码的 32 字节密钥");
            }
            return key;
        }
        log.warn("[ContractPiiCipher] 未配置 {}，使用 dev 兜底密钥（仅限本地开发，M2 接 KMS）", KEY_ENV);
        try {
            return MessageDigest.getInstance("SHA-256")
                    .digest(DEV_SEED.getBytes(StandardCharsets.UTF_8));
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException("SHA-256 不可用", e);
        }
    }
}
