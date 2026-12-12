/**
 * 作者：心飞为你飞
 * 主页：https://gitee.com/itxinfei
 * 仓库：https://gitee.com/itxinfei/onsite
 * 描述：技师 GPS 位置上报接口（08 §3.5 / §7.1，45 矩阵 T7）。
 */
package com.itxinfei.onsite.modules.therapist.controller;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.itxinfei.onsite.modules.therapist.api.TherapistApi;
import com.itxinfei.onsite.modules.therapist.dto.LocationReportReq;
import com.itxinfei.onsite.starter.satoken.TherapistContext;

import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

/**
 * 技师 GPS 位置上报接口（08 §3.5 / §7.1，45 矩阵 T7）。
 *
 * <p>M1 Mock 范围：仅 GEOADD 写入 Redis GEO 坐标池
 * （{@code itxinfei-onsite:therapist:geo}），供 C 端 sort=distance / searchNearby 召回；
 * MySQL 历史轨迹双写 + 独立限流为 M2（11 行130 范围裁剪，08 行1255-1258）。
 *
 * <p>鉴权：全局拦截器对 {@code /api/v1/therapist/**} 做双主体登录态兜底（08 §3），
 * 身份经 {@link TherapistContext} 从会话取（不再信任请求头裸值，O-78）。
 *
 * <p>契约：Response 204 No Content（08 行536）。
 *
 * @author itxinfei-onsite
 * @since 1.0.0
 */
@Tag(name = "技师端-GPS位置上报")
@RestController
@RequestMapping("/api/v1/therapist/location")
@RequiredArgsConstructor
public class TherapistLocationController {

    private final TherapistApi therapistApi;
    private final TherapistContext therapistContext;

    /**
     * GPS 位置上报（后台定时，每 30s）。
     *
     * <p>幂等：GEOADD 同 member 覆盖写，重复上报无副作用。
     * 坐标池无 TTL（技师在线态持续刷新；离线坐标陈旧由 M2 独立 TTL/清理任务处理——注释留痕）。
     */
    @PostMapping("/report")
    public ResponseEntity<Void> report(@Valid @RequestBody LocationReportReq req) {
        therapistApi.reportLocation(
                therapistContext.requireTherapistId(),
                req.longitude(),
                req.latitude());
        return ResponseEntity.status(HttpStatus.NO_CONTENT).build();
    }
}