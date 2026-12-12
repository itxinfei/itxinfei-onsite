/**
 * 作者：心飞为你飞
 * 主页：https://gitee.com/itxinfei
 * 仓库：https://gitee.com/itxinfei/onsite
 * 描述：C 端认证服务（08 §2.1）。
 */
package com.itxinfei.onsite.modules.auth.service;

import com.itxinfei.onsite.modules.auth.dto.LoginReq;
import com.itxinfei.onsite.modules.auth.dto.LoginResp;
import com.itxinfei.onsite.modules.auth.dto.MobileLoginReq;
import com.itxinfei.onsite.modules.auth.dto.RealNameReq;
import com.itxinfei.onsite.modules.auth.dto.RealNameResp;
import com.itxinfei.onsite.modules.auth.dto.SmsSendReq;
import com.itxinfei.onsite.modules.auth.dto.WechatBindReq;

/**
 * C 端认证服务（08 §2.1）。
 *
 * @author itxinfei-onsite
 * @since 1.0.0
 */
public interface UserAuthService {

    /**
     * 小程序微信一键登录（M1 Mock：code 派生 openid，不调真实微信 API）。
     */
    LoginResp miniLogin(LoginReq req);

    /**
     * 发送短信验证码（M1 Mock：存 Redis、日志模拟，不接真实短信通道）。
     */
    void smsSend(SmsSendReq req);

    /**
     * 手机号 + 验证码登录。
     */
    LoginResp mobileLogin(MobileLoginReq req);

    /**
     * 微信授权绑定（M1 Mock：code 派生 openid 绑到当前登录用户）。
     */
    void wechatBind(WechatBindReq req);

    /**
     * 实名认证（M1 Mock 二要素：不调真实公安，M2 前接入通道，11 Week2）。
     */
    RealNameResp realName(RealNameReq req);

    /**
     * 退出登录（Sa-Token 踢下线）。
     */
    void logout();
}
