/**
 * 作者：心飞为你飞
 * 主页：https://gitee.com/itxinfei
 * 仓库：https://gitee.com/itxinfei/onsite
 * 描述：C 端行程分享响应（08 §5.28 user/safety/share-trip）。
 */
package com.itxinfei.onsite.modules.safety.dto;

/**
 * C 端行程分享响应（08 §5.28 user/safety/share-trip）。
 *
 * @param shared     是否分享成功
 * @param message    提示文案
 * @param intervalSeconds 下次可分享间隔（safety.share_interval_seconds，35 #35）
 * @author itxinfei-onsite
 * @since 1.0.0
 */
public record ShareTripResp(
        boolean shared,
        String message,
        Integer intervalSeconds
) {
}
