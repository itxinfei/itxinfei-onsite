/**
 * 作者：心飞为你飞
 * 主页：https://gitee.com/itxinfei
 * 仓库：https://gitee.com/itxinfei/onsite
 * 描述：临时联调工具：读取 VM Redis 中的 M1 Mock 短信验证码。
 */
package com.itxinfei.onsite.modules.auth.tool;

import org.redisson.Redisson;
import org.redisson.api.RBucket;
import org.redisson.api.RedissonClient;
import org.redisson.config.Config;

/**
 * 临时联调工具：读取 VM Redis 中的 M1 Mock 短信验证码。
 * 用后端同款 Redisson 编解码器解码，解决 Node.js 直读 Redis 值无法反序列化的问题。
 * 用法：mvn test-compile exec:java -pl :itxinfei-onsite-auth -Dexec.mainClass=... -Dexec.classpathScope=test -Dexec.args="13800138000"
 */
public class SmsCodeReader {
private static final org.slf4j.Logger log = org.slf4j.LoggerFactory.getLogger(SmsCodeReader.class);
    public static void main(String[] args) {
        String mobile = args.length > 0 ? args[0] : "13800138000";
        // VM Redis 开了 requirepass，默认口令与 deploy/.env.example 一致（dev 弱口令，可入库，见 AGENTS §8.1「明确不管」）
        // 换机器时用 REDIS_HOST / REDIS_PASS（或 REDIS_PASSWORD）覆盖，不用改代码
        String redisHost = System.getenv().getOrDefault("REDIS_HOST", "192.168.20.88");
        String redisPass = System.getenv().getOrDefault("REDIS_PASS",
                System.getenv().getOrDefault("REDIS_PASSWORD", "123456"));
        Config config = new Config();
        config.useSingleServer().setAddress("redis://" + redisHost + ":6379");
        if (!redisPass.isBlank()) {
            config.useSingleServer().setPassword(redisPass);
        }
        RedissonClient client = Redisson.create(config);
        try {
            RBucket<String> bucket = client.getBucket("itxinfei-onsite:sms:code:" + mobile);
            log.info("SMS_CODE_RESULT={}", code);
            log.info("SMS_CODE_RESULT={}", code);
            log.info("Failed: {}", e.getMessage());
            log.info("Failed: {}", e.getMessage());
            System.exit(1);
        } finally {
            client.shutdown();
        }
    }
}