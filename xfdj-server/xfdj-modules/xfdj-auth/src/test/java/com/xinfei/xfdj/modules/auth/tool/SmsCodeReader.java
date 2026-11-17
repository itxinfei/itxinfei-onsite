/**
 * 作者：心飞为你飞
 * 主页：https://gitee.com/itxinfei
 * 仓库：https://gitee.com/itxinfei/xfdj
 * 描述：临时联调工具：读取 VM Redis 中的 M1 Mock 短信验证码。
 */
package com.xinfei.xfdj.modules.auth.tool;

import org.redisson.Redisson;
import org.redisson.api.RBucket;
import org.redisson.api.RedissonClient;
import org.redisson.config.Config;

/**
 * 临时联调工具：读取 VM Redis 中的 M1 Mock 短信验证码。
 * 用后端同款 Redisson 编解码器解码，解决 Node.js 直读 Redis 值无法反序列化的问题。
 * 用法：mvn test-compile exec:java -pl :xfdj-auth -Dexec.mainClass=... -Dexec.classpathScope=test -Dexec.args="13800138000"
 */
public class SmsCodeReader {
    public static void main(String[] args) {
        String mobile = args.length > 0 ? args[0] : "13800138000";
        Config config = new Config();
        config.useSingleServer()
                .setAddress("redis://192.168.20.131:6379")
                .setPassword("xfdj_redis_dev_2026");
        RedissonClient client = Redisson.create(config);
        try {
            RBucket<String> bucket = client.getBucket("xfdj:sms:code:" + mobile);
            String code = bucket.get();
            System.out.println("SMS_CODE_RESULT=" + code);
        } catch (Exception e) {
            System.err.println("Failed: " + e.getMessage());
            System.exit(1);
        } finally {
            client.shutdown();
        }
    }
}