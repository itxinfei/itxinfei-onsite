/**
 * 作者：心飞为你飞
 * 主页：https://gitee.com/itxinfei
 * 仓库：https://gitee.com/itxinfei/onsite
 * 描述：技师端认证服务（08 §3.1）。
 */
package com.itxinfei.onsite.modules.therapist.service;

import com.itxinfei.onsite.modules.therapist.dto.TherapistFaceVerifyReq;
import com.itxinfei.onsite.modules.therapist.dto.TherapistFaceVerifyResp;
import com.itxinfei.onsite.modules.therapist.dto.TherapistLoginReq;
import com.itxinfei.onsite.modules.therapist.dto.TherapistLoginResp;
import com.itxinfei.onsite.modules.therapist.dto.TherapistMiniLoginReq;
import com.itxinfei.onsite.modules.therapist.dto.TherapistSmsSendReq;

/**
 * 技师端认证服务（08 §3.1）。
 *
 * <p>M1 Mock 口径（05 §7 终裁、11 Week2）：短信存 Redis、人脸/实名二要素直接通过、
 * 微信登录 code 直接派生 openid，均不调真实通道；真实通道 M2 接入。
 *
 * @author itxinfei-onsite
 * @since 1.0.0
 */
public interface TherapistAuthService {

    /** 发送短信验证码（M1 Mock）。 */
    void smsSend(TherapistSmsSendReq req);

    /** 手机号 + 验证码登录（loginId = therapist.id）。 */
    TherapistLoginResp login(TherapistLoginReq req);

    /** 小程序微信一键登录（M1 Mock）。 */
    TherapistLoginResp miniLogin(TherapistMiniLoginReq req);

    /** 人脸核身（需登录态，回写 therapist.auth_face）。 */
    TherapistFaceVerifyResp faceVerify(TherapistFaceVerifyReq req);
}
