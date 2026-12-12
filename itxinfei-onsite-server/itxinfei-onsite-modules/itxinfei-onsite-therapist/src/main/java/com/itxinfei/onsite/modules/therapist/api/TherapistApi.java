/**
 * 作者：心飞为你飞
 * 主页：https://gitee.com/itxinfei
 * 仓库：https://gitee.com/itxinfei/onsite
 * 描述：技师域对外 API（Spring Modulith 跨模块契约，13 §16.1）。
 */
package com.itxinfei.onsite.modules.therapist.api;

import java.math.BigDecimal;
import java.util.List;

import com.itxinfei.onsite.modules.therapist.api.dto.LocationPointDTO;
import com.itxinfei.onsite.modules.therapist.api.dto.TherapistDTO;

/**
 * 技师域对外 API（Spring Modulith 跨模块契约，13 §16.1）。
 *
 * <p>归 itxinfei-onsite-therapist 模块暴露；itxinfei-onsite-ticket / itxinfei-onsite-order 等其他模块须经本接口操作技师，
 * 不得直接注入 {@code TherapistMapper}（AGENTS.md §6.1 模块所有权）。
 *
 * @author itxinfei-onsite
 * @since 1.0.0
 */
public interface TherapistApi {

    /**
     * 按 ID 查询技师（派单前校验：状态/在线态/归属商户/服务半径）。
     *
     * @param id 技师 ID
     * @return 契约 DTO，不存在返回 null
     */
    TherapistDTO getById(Long id);

    /**
     * 统计当前在线技师数（online_status IN 1/2/3，即非离线）。
     *
     * <p>预警中心规则 1：技师在线=0 持续 3 分钟 → P0 告警（11 Week4 任务 5）。
     *
     * @return 在线技师数
     */
    long countOnline();

    /**
     * Redis GEO 召回附近技师（11 Week5 任务 3，GEOSEARCH）。
     *
     * <p>坐标来源：技师位置上报时 GEOADD 写入（M1 由 LocationReport 触发，Week5 GPS 后置时补）；
     * M1 简化：坐标池可为空，返回空列表。
     *
     * @param longitude 中心点经度
     * @param latitude  中心点纬度
     * @param radiusKm  搜索半径（km）
     * @return 按距离升序的附近技师列表
     */
    List<NearbyTherapistDTO> searchNearby(BigDecimal longitude, BigDecimal latitude, double radiusKm);

    /**
     * 评价提交后增量更新技师综合评分（08 §2.8 / 25 §2.1 行 127）。
     *
     * <p>增量平均：grade_score = (grade_score × rating_count + overallRating) / (rating_count + 1)；
     * rating_count += 1。原子更新由 SQL 承载（避免并发读改写丢失）。
     *
     * @param therapistId   技师 ID
     * @param overallRating 本次总体评分 1-5
     */
    void updateRating(Long therapistId, int overallRating);

    /**
     * 按城市查询在岗技师 ID 列表（08 §2.2 review-feed 城市过滤用）。
     *
     * <p>review 表无 city_id，首页评价瀑布流按城市过滤须经技师域承载
     * （therapist.city_id + status=1 上岗，07 §2.4）。
     *
     * @param cityId 城市 ID
     * @return 在岗技师 ID 列表，空返回空列表
     */
    List<Long> listIdsByCity(Integer cityId);

    /**
     * 按城市查询高评分在岗技师（首页 recommend 推荐位，08 §2.2）。
     *
     * <p>M1 简化：按 grade_score 降序取前 N（推荐算法 M2 补，
     * 36 §3.1 套餐卡/场景运营位 M2 扩展）——注释留痕。
     *
     * @param cityId 城市 ID（null=不限城市）
     * @param limit  条数上限
     * @return 技师 DTO 列表，空返回空列表
     */
    List<TherapistDTO> listTopRatedByCity(Integer cityId, int limit);

    /**
     * 技师 GPS 位置上报——GEOADD 写入实时坐标池（08 §7.1 / §3.5，45 矩阵 T7）。
     *
     * <p>M1 Mock 范围：仅写 Redis GEO（{@code itxinfei-onsite:therapist:geo}），
     * 供 {@link #searchNearby} 召回 + C 端技师列表 sort=distance；
     * MySQL 历史轨迹双写 + 独立限流为 M2（11 行130 范围裁剪，08 行1257）。
     *
     * @param therapistId 技师 ID（GEO member）
     * @param longitude   经度
     * @param latitude    纬度
     */
    void reportLocation(Long therapistId, BigDecimal longitude, BigDecimal latitude);

    /**
     * 更新技师在线状态（08 §3.3 上线/下线）。
     *
     * <p>上线：online_status 0→1（在线空闲）；下线：1/2/3→0（离线）。
     * 仅允许上岗状态（status=1）的技师操作，其余状态抛业务异常。
     *
     * @param therapistId   技师 ID
     * @param onlineStatus  目标在线态：0 离线 / 1 在线空闲
     */
    void updateOnlineStatus(Long therapistId, Integer onlineStatus);

    /**
     * 技师最新坐标（G21 偏离巡检用，08 §5.29；数据源 Redis GEO）。
     *
     * @param therapistId 技师 ID
     * @return 最新坐标；从未上报返回 null
     */
    LocationPointDTO getLatestLocation(Long therapistId);
}