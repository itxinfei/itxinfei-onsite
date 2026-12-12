/**
 * 作者：心飞为你飞
 * 主页：https://gitee.com/itxinfei
 * 仓库：https://gitee.com/itxinfei/onsite
 * 描述：技师-项目绑定领域服务（08 §3.8）。
 */
package com.itxinfei.onsite.modules.therapist.service;

import java.util.List;

import com.itxinfei.onsite.modules.therapist.dto.ServiceBindReq;
import com.itxinfei.onsite.modules.therapist.dto.TherapistServiceResp;

/**
 * 技师-项目绑定领域服务（08 §3.8）。
 *
 * <p>命名区别于实体 {@link com.itxinfei.onsite.modules.therapist.entity.TherapistService}。
 * 绑定校验项目存在且上架（30010），重复绑定幂等跳过。
 *
 * @author itxinfei-onsite
 * @since 1.0.0
 */
public interface TherapistServiceBindService {

    /**
     * 绑定服务项目（08 §3.8 POST /services/bind）。
     *
     * @param therapistId 技师 ID
     * @param req         项目 ID 列表 + 可选自定义价
     */
    void bind(Long therapistId, ServiceBindReq req);

    /**
     * 查询已绑定项目（08 §3.8 GET /services）。
     *
     * @param therapistId 技师 ID
     * @return 已绑定项目列表（含生效价）
     */
    List<TherapistServiceResp> listBound(Long therapistId);
}