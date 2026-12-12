/**
 * 作者：心飞为你飞
 * 主页：https://gitee.com/itxinfei
 * 仓库：https://gitee.com/itxinfei/onsite
 * 描述：商户认证服务（08 §4.1 register / login）。
 */
package com.itxinfei.onsite.modules.merchant.service;

import com.itxinfei.onsite.modules.merchant.dto.MerchantLoginReq;
import com.itxinfei.onsite.modules.merchant.dto.MerchantLoginResp;
import com.itxinfei.onsite.modules.merchant.dto.MerchantRegisterReq;
import com.itxinfei.onsite.modules.merchant.dto.MerchantRegisterResp;

/**
 * 商户认证服务（08 §4.1 register / login）。
 *
 * @author itxinfei-onsite
 * @since 1.0.0
 */
public interface MerchantAuthService {

    /**
     * 商户入驻申请：写 merchant(status=0) + 自动创建店长子账号 + 营业执照落 qualification。
     *
     * <p>M1 Mock：注册即创建店长账号（初始密码 admin123，BCrypt 落库），商户可立即登录；
     * M2 改为运营审核通过后短信下发初始密码。
     */
    MerchantRegisterResp register(MerchantRegisterReq req);

    /**
     * 商户子账号登录：mobile+password → Sa-Token(type=merchant) 会话。
     *
     * <p>O-113：password 使用 BCrypt.checkpw 校验（强度 10），历史明文行登录成功时透明升级。
     */
    MerchantLoginResp login(MerchantLoginReq req);
}