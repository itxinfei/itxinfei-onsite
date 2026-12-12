/**
 * 作者：心飞为你飞
 * 主页：https://gitee.com/itxinfei
 * 仓库：https://gitee.com/itxinfei/onsite
 * 描述：技师端安全中心服务实现（08 §5.28 sos-alert 族 3 接口 · O-115）。
 */
package com.itxinfei.onsite.modules.safety.service.impl;

import java.math.BigDecimal;
import java.time.Duration;
import java.time.LocalDateTime;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import com.itxinfei.onsite.common.error.ParamException;
import com.itxinfei.onsite.infrastructure.config.ConfigService;
import com.itxinfei.onsite.modules.order.api.OrderApi;
import com.itxinfei.onsite.modules.order.api.dto.ActiveOrderDTO;
import com.itxinfei.onsite.modules.order.api.dto.TrackPointDTO;
import com.itxinfei.onsite.modules.safety.dto.CurrentTripResp;
import com.itxinfei.onsite.modules.safety.dto.ShareTripReq;
import com.itxinfei.onsite.modules.safety.dto.ShareTripResp;
import com.itxinfei.onsite.modules.safety.dto.SosAlertReq;
import com.itxinfei.onsite.modules.safety.dto.SosAlertResp;
import com.itxinfei.onsite.modules.safety.entity.SafetyEvent;
import com.itxinfei.onsite.modules.safety.mapper.SafetyEventMapper;
import com.itxinfei.onsite.modules.safety.service.TherapistSafetyService;
import com.itxinfei.onsite.modules.therapist.api.TherapistEmergencyContactApi;
import com.itxinfei.onsite.modules.therapist.api.dto.TherapistEmergencyContactDTO;
import com.itxinfei.onsite.modules.ticket.api.TicketApi;
import lombok.extern.slf4j.Slf4j;
import org.redisson.api.RBucket;
import org.redisson.api.RedissonClient;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tools.jackson.databind.ObjectMapper;

/**
 * 技师端安全中心服务实现（08 §5.28 sos-alert 族 3 接口，O-115 第 210 批关闭）。
 *
 * <p>sos-alert 流程（08 §5.28 ①-⑤ + 44 §8.3 SOP）：
 * <ol>
 *   <li>校验报警状态域 status∈[2,5]（05 ⑰ 唯一口径）</li>
 *   <li>写 {@code order_track} eventType=9 报警态（OrderApi）</li>
 *   <li>自动建 P0 紧急工单，SLA 5min（TicketApi）</li>
 *   <li>短信通知<b>默认联系人</b>（M1 logs 模拟；C 端为所有联系人，两端用途差异非冲突）</li>
 *   <li>安全事件落库 {@code safety_event}（报警子态 9d 持久化载体，07 表注）</li>
 * </ol>
 *
 * <p><b>承载口径（O-115 第 210 批裁决，05/45 登记）</b>：{@code safety_event.user_id} 存
 * <b>订单用户 id</b>（order.userId()），{@code therapist_id} 存触发技师 id——与同表偏离巡检
 * （OffRouteAlertServiceImpl，系统触发）及 C 端报警（订单归属用户）保持同一语义，
 * 触发技师身份由 therapist_id 列承载；P0 工单 owner 同为订单用户 id（createEmergencyTicket）。
 *
 * <p>冷却/间隔参数走 ConfigService（35 #33 sos_cooldown_seconds=120 / #35 share_interval_seconds=300，
 * 业务参数零硬编码，AGENTS §3.5）；Redis key 统一 {@code itxinfei-onsite:} 前缀（AGENTS §3.9）。
 * M1 无 cs_call_event 表（07 无该表）与 IM 真通道，流程⑤大屏推送 M2 随呼叫中心网络补（41）。
 *
 * @author itxinfei-onsite
 * @since 1.0.0
 */
@Slf4j
@Service
public class TherapistSafetyServiceImpl implements TherapistSafetyService {

    /** 报警冷却锁 key（35 #33；按技师维度隔离，与 C 端 user 维度互不干扰）。 */
    private static final String SOS_COOLDOWN_KEY = "itxinfei-onsite:safety:sos:t:";

    /** 行程分享间隔锁 key（35 #35；按技师维度隔离）。 */
    private static final String SHARE_INTERVAL_KEY = "itxinfei-onsite:safety:share:t:";

    /** 安全事件类型：0=SOS 一键报警（07 safety_event.event_type）。 */
    private static final int EVENT_TYPE_SOS = 0;

    /** 优先级：0=P0（07 safety_event.priority）。 */
    private static final int PRIORITY_P0 = 0;

    /** 轨迹快照时间窗口（44 §8.3：最近 5min 轨迹）。 */
    private static final int TRACK_WINDOW_MINUTES = 5;

    /** 报警结果文案（44 §8.3 步骤 4「已报警」页口径）。 */
    private static final String SOS_RESULT_MESSAGE = "平台已收到您的报警，5分钟内将有专人联系您。紧急联系人已通知。";

    private final SafetyEventMapper safetyEventMapper;
    private final OrderApi orderApi;
    private final TicketApi ticketApi;
    private final TherapistEmergencyContactApi therapistEmergencyContactApi;
    private final ConfigService configService;
    private final RedissonClient redissonClient;
    private final ObjectMapper objectMapper;

    public TherapistSafetyServiceImpl(SafetyEventMapper safetyEventMapper, OrderApi orderApi,
                                      TicketApi ticketApi,
                                      TherapistEmergencyContactApi therapistEmergencyContactApi,
                                      ConfigService configService, RedissonClient redissonClient,
                                      ObjectMapper objectMapper) {
        this.safetyEventMapper = safetyEventMapper;
        this.orderApi = orderApi;
        this.ticketApi = ticketApi;
        this.therapistEmergencyContactApi = therapistEmergencyContactApi;
        this.configService = configService;
        this.redissonClient = redissonClient;
        this.objectMapper = objectMapper;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public SosAlertResp sosAlert(Long therapistId, SosAlertReq req) {
        // 冷却校验（35 #33，防连击；M1 长按 3s 前端承载，后端仅冷却锁）
        int cooldownSeconds = configService.getInt("safety.sos_cooldown_seconds", 120);
        RBucket<String> cooldown = redissonClient.getBucket(SOS_COOLDOWN_KEY + therapistId);
        if (!cooldown.setIfAbsent("1", Duration.ofSeconds(cooldownSeconds))) {
            throw new ParamException("报警冷却中，请 " + cooldownSeconds + " 秒后重试");
        }

        // ① 校验报警状态域 status∈[2,5]（05 ⑰；无进行中订单 = 不在状态域内，不调本族）
        ActiveOrderDTO order = orderApi.getActiveOrderByTherapist(therapistId);
        if (order == null) {
            throw new ParamException("当前无进行中的订单，无法触发一键报警");
        }

        // 证据包采集（44 §8.3：当前 GPS + 最近 5min 轨迹；M1 无 IM/图片通道，evidence_im/images 置空）
        BigDecimal longitude = req != null ? req.longitude() : null;
        BigDecimal latitude = req != null ? req.latitude() : null;
        if (longitude == null || latitude == null) {
            List<TrackPointDTO> fallback = orderApi.listRecentTracks(order.orderId(), TRACK_WINDOW_MINUTES);
            if (!fallback.isEmpty()) {
                TrackPointDTO last = fallback.get(fallback.size() - 1);
                longitude = last.longitude();
                latitude = last.latitude();
            }
        }
        List<TrackPointDTO> tracks = orderApi.listRecentTracks(order.orderId(), TRACK_WINDOW_MINUTES);

        // ⑤ 安全事件落库（报警子态 9d 持久化载体，07 序号 63）
        // user_id = 订单用户（承载口径见类注释，O-115 第 210 批）；therapist_id = 触发技师
        SafetyEvent event = new SafetyEvent();
        event.setOrderId(order.orderId());
        event.setUserId(order.userId());
        event.setTherapistId(therapistId);
        event.setEventType(EVENT_TYPE_SOS);
        event.setPriority(PRIORITY_P0);
        event.setGpsSnapshot(writeJson(gpsSnapshot(longitude, latitude)));
        event.setTrackSnapshot(writeJson(tracks));
        event.setStatus(0);
        event.setDeleted(0);
        safetyEventMapper.insert(event);

        // ② 写 order_track eventType=9 报警态
        orderApi.writeAlertTrack(order.orderId(), longitude, latitude);

        // ③ 自动建 P0 紧急工单（SLA 5min 由工单域承载；owner = 订单用户，与 C 端一致）
        String ticketNo = ticketApi.createEmergencyTicket(order.userId(), order.orderNo(),
                "技师一键报警（订单 " + order.orderNo() + "）",
                "技师端 SOS 一键报警：技师 " + order.therapistName() + "(" + therapistId + ")，订单 "
                        + order.orderNo() + "（状态 " + order.status() + "），地址 " + order.addressSnapshot()
                        + (longitude != null ? "，GPS " + longitude + "," + latitude : ""));

        // ④ 短信通知默认联系人（08 §5.28：技师端 = 默认联系人；M1 logs 模拟，PII 脱敏仅记尾号 4 位）
        TherapistEmergencyContactDTO defaultContact =
                therapistEmergencyContactApi.getDefaultContact(therapistId);
        if (defaultContact == null) {
            log.warn("[SafetySmsMock][sos-alert] 技师 {} 未设置默认紧急联系人，短信未触达（P0 工单 {} 已建）",
                    therapistId, ticketNo);
        } else {
            log.info("[SafetySmsMock][sos-alert] 报警短信→{}(尾号****{}): 您关注的技师 {} 已触发一键报警，"
                            + "订单 {} 实时位置 https://itxinfei-onsite.example.com/s/{} （M1 logs 模拟，M2 接短信通道）",
                    defaultContact.contactName(), last4(defaultContact.contactMobile()),
                    order.therapistName(), order.orderNo(), event.getId());
        }

        log.info("[sos-alert] 技师 {} 订单 {} 一键报警完成：事件 {} 工单 {}",
                therapistId, order.orderNo(), event.getId(), ticketNo);
        return new SosAlertResp(String.valueOf(event.getId()), ticketNo, SOS_RESULT_MESSAGE);
    }

    @Override
    public ShareTripResp shareTrip(Long therapistId, ShareTripReq req) {
        // 分享间隔校验（35 #35）
        int intervalSeconds = configService.getInt("safety.share_interval_seconds", 300);
        RBucket<String> interval = redissonClient.getBucket(SHARE_INTERVAL_KEY + therapistId);
        if (!interval.setIfAbsent("1", Duration.ofSeconds(intervalSeconds))) {
            throw new ParamException("行程分享间隔未到，请 " + intervalSeconds + " 秒后重试");
        }

        // 当前进行中订单（无行程不可分享）
        ActiveOrderDTO order = orderApi.getActiveOrderByTherapist(therapistId);
        if (order == null) {
            throw new ParamException("当前无进行中的订单，无可分享的行程");
        }

        // 默认联系人（08 §5.28：报警/行程分享取默认联系人，无默认不可用）
        TherapistEmergencyContactDTO defaultContact =
                therapistEmergencyContactApi.getDefaultContact(therapistId);
        if (defaultContact == null) {
            throw new ParamException("请先设置默认紧急联系人");
        }

        BigDecimal longitude = req != null ? req.longitude() : null;
        BigDecimal latitude = req != null ? req.latitude() : null;
        if (longitude == null || latitude == null) {
            List<TrackPointDTO> tracks = orderApi.listRecentTracks(order.orderId(), TRACK_WINDOW_MINUTES);
            if (!tracks.isEmpty()) {
                TrackPointDTO last = tracks.get(tracks.size() - 1);
                longitude = last.longitude();
                latitude = last.latitude();
            }
        }

        // 短信推送默认联系人（技师姓名+ETA+实时位置；M1 logs 模拟，PII 脱敏）
        log.info("[SafetySmsMock][share-trip] 行程分享短信→{}(尾号****{}): 技师 {} 正在提供服务（订单 {}），"
                        + "项目 {}，预计服务时间 {}，实时位置 {} （M1 logs 模拟，M2 接短信通道）",
                defaultContact.contactName(), last4(defaultContact.contactMobile()),
                order.therapistName(), order.orderNo(), order.serviceName(), order.appointTime(),
                longitude != null ? longitude + "," + latitude : "未知");

        log.info("[share-trip] 技师 {} 订单 {} 行程分享完成（默认联系人 {}）",
                therapistId, order.orderNo(), defaultContact.contactName());
        return new ShareTripResp(true, "行程已分享，默认联系人已收到短信", intervalSeconds);
    }

    @Override
    public CurrentTripResp currentTrip(Long therapistId) {
        ActiveOrderDTO order = orderApi.getActiveOrderByTherapist(therapistId);
        if (order == null) {
            return null;
        }
        return new CurrentTripResp(order.orderNo(), order.status(), statusLabel(order.status()),
                order.appointTime(), order.serviceName(), order.therapistName(), order.addressSnapshot());
    }

    /** 报警状态域中文（2 已派单/3 技师出发/4 已到达/5 服务中，25 §1.1）。 */
    private String statusLabel(int status) {
        return switch (status) {
            case 2 -> "已派单";
            case 3 -> "技师出发";
            case 4 -> "已到达";
            case 5 -> "服务中";
            default -> "未知";
        };
    }

    /** GPS 快照 {longitude, latitude, accuracy, speed, timestamp}（07 safety_event.gps_snapshot 口径）。 */
    private Map<String, Object> gpsSnapshot(BigDecimal longitude, BigDecimal latitude) {
        Map<String, Object> snapshot = new LinkedHashMap<>();
        snapshot.put("longitude", longitude);
        snapshot.put("latitude", latitude);
        snapshot.put("accuracy", null);
        snapshot.put("speed", null);
        snapshot.put("timestamp", LocalDateTime.now());
        return snapshot;
    }

    /** 手机号尾号 4 位（日志脱敏，13 安全负面清单）。 */
    private String last4(String mobile) {
        return mobile == null || mobile.length() < 4 ? "****" : mobile.substring(mobile.length() - 4);
    }

    private String writeJson(Object value) {
        try {
            return objectMapper.writeValueAsString(value);
        } catch (Exception e) {
            throw new IllegalStateException("安全事件 JSON 序列化失败", e);
        }
    }
}
