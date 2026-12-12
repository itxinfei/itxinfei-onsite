/**
 * 作者：心飞为你飞
 * 主页：https://gitee.com/itxinfei
 * 仓库：https://gitee.com/itxinfei/onsite
 * 描述：C 端技师浏览领域服务（08 §2.3 找技师，45 矩阵 C4）。
 */
package com.itxinfei.onsite.modules.therapist.service;

import java.math.BigDecimal;
import java.util.List;

import com.itxinfei.onsite.common.web.PageResult;
import com.itxinfei.onsite.modules.therapist.dto.ScheduleDayResp;
import com.itxinfei.onsite.modules.therapist.dto.TherapistDetailResp;
import com.itxinfei.onsite.modules.therapist.dto.TherapistListItemResp;
import com.itxinfei.onsite.modules.therapist.dto.TherapistServiceResp;

/**
 * C 端技师浏览领域服务（08 §2.3 找技师，45 矩阵 C4）。
 *
 * <p>仅消费在岗技师（status=1，07 §2.4）；PIPL 露出最小化——
 * mobile/idCardNo 不出参。isFavorite 需登录态，未登录恒 false。
 *
 * @author itxinfei-onsite
 * @since 1.0.0
 */
public interface TherapistBrowseService {

    /**
     * LBS 技师列表（08 §2.3 GET /api/v1/user/therapist/list）。
     *
     * <p>sort=distance 且有坐标：Redis GEO 召回 → 内存过滤 → 距离升序手动分页；
     * 其余（无坐标或 sort=rating/orders）：DB 分页查询，distance=null。
     * C 端仅露出 status=1 在岗技师。
     *
     * @param cityId   城市 ID（必填）
     * @param lat      纬度（可选，sort=distance 时必填）
     * @param lng      经度（可选）
     * @param level    等级筛选（可选）
     * @param gender   性别筛选（可选）
     * @param sort     排序：distance/rating/orders（可选，默认 rating）
     * @param pageNum  页码
     * @param pageSize 每页条数
     * @param userId   当前用户 ID（可空，isFavorite 判定）
     * @return 技师卡片分页
     */
    PageResult<TherapistListItemResp> list(Integer cityId, BigDecimal lat, BigDecimal lng,
                                           Integer level, Integer gender, String sort,
                                           int pageNum, int pageSize, Long userId);

    /**
     * 技师详情（08 §2.3 GET /api/v1/user/therapist/{id}）。
     *
     * @param id     技师 ID
     * @param userId 当前用户 ID（可空，isFavorite 判定）
     * @return 详情；非在岗或不存在抛 30005
     */
    TherapistDetailResp detail(Long id, Long userId);

    /**
     * 技师服务项目（08 §2.3 GET /api/v1/user/therapist/{id}/services）。
     *
     * <p>仅返回 isVisible=1 的绑定项目（C 端可见性过滤）。
     *
     * @param id 技师 ID
     * @return 服务项目列表
     */
    List<TherapistServiceResp> listServices(Long id);

    /**
     * 技师排班可约时间（08 §2.3 GET /api/v1/user/therapist/{id}/schedule）。
     *
     * @param id   技师 ID
     * @param date 日期 yyyy-MM-dd
     * @return 当日时段列表
     */
    ScheduleDayResp listSchedule(Long id, String date);

    /**
     * 技师搜索（08 §2.3 GET /api/v1/user/therapist/search）。
     *
     * <p>36 §3.2：关键字全文 LIKE + 非 LBS；匹配姓名/专长标签。
     *
     * @param keyword  关键字
     * @param cityId   城市 ID（可选）
     * @param pageNum  页码
     * @param pageSize 每页条数
     * @param userId   当前用户 ID（可空，isFavorite 判定）
     * @return 技师卡片分页
     */
    PageResult<TherapistListItemResp> search(String keyword, Integer cityId,
                                             int pageNum, int pageSize, Long userId);
}