/**
 * 作者：心飞为你飞
 * 主页：https://gitee.com/itxinfei
 * 仓库：https://gitee.com/itxinfei/onsite
 * 描述：C 端技师浏览接口（08 §2.3 找技师，45 矩阵 C4）。
 */
package com.itxinfei.onsite.modules.therapist.controller;

import java.math.BigDecimal;
import java.util.List;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.itxinfei.onsite.common.web.PageResult;
import com.itxinfei.onsite.common.web.R;
import com.itxinfei.onsite.modules.therapist.dto.ScheduleDayResp;
import com.itxinfei.onsite.modules.therapist.dto.TherapistDetailResp;
import com.itxinfei.onsite.modules.therapist.dto.TherapistListItemResp;
import com.itxinfei.onsite.modules.therapist.dto.TherapistServiceResp;
import com.itxinfei.onsite.modules.therapist.service.TherapistBrowseService;

import cn.dev33.satoken.stp.StpUtil;
import io.swagger.v3.oas.annotations.tags.Tag;

/**
 * C 端技师浏览接口（08 §2.3 找技师，45 矩阵 C4）。
 *
 * <p>公开接口，无需登录态（浏览先于注册，01 §3 用户旅程；同 UserHomeController 惯例）。
 * 已登录用户自动回填 isFavorite（StpUtil.isLogin() 软判断，不拦截未登录）。
 *
 * @author itxinfei-onsite
 * @since 1.0.0
 */
@Tag(name = "C 端-找技师")
@RestController
@RequestMapping("/api/v1/user/therapist")
public class UserTherapistController {

    private final TherapistBrowseService browseService;

    public UserTherapistController(TherapistBrowseService browseService) {
        this.browseService = browseService;
    }

    /**
     * LBS 技师列表（08 §2.3）。
     *
     * <p>sort=distance 需 lat+lng（Redis GEO 召回）；其余排序走 DB 分页。
     */
    @GetMapping("/list")
    public R<PageResult<TherapistListItemResp>> list(
            @RequestParam(required = false) Integer cityId,
            @RequestParam(required = false) BigDecimal lat,
            @RequestParam(required = false) BigDecimal lng,
            @RequestParam(required = false) Integer level,
            @RequestParam(required = false) Integer gender,
            @RequestParam(defaultValue = "rating") String sort,
            @RequestParam(defaultValue = "1") int pageNum,
            @RequestParam(defaultValue = "20") int pageSize) {
        Long userId = StpUtil.isLogin() ? StpUtil.getLoginIdAsLong() : null;
        return R.ok(browseService.list(cityId, lat, lng, level, gender, sort, pageNum, pageSize, userId));
    }

    /** 技师详情（08 §2.3；G11 扩展 M2 范围，M1 仅基础字段+认证徽章）。 */
    @GetMapping("/{id}")
    public R<TherapistDetailResp> detail(@PathVariable Long id) {
        Long userId = StpUtil.isLogin() ? StpUtil.getLoginIdAsLong() : null;
        return R.ok(browseService.detail(id, userId));
    }

    /** 技师服务项目（08 §2.3；仅 isVisible=1）。 */
    @GetMapping("/{id}/services")
    public R<List<TherapistServiceResp>> services(@PathVariable Long id) {
        return R.ok(browseService.listServices(id));
    }

    /** 技师排班可约时间（08 §2.3；复用技师端排班查询）。 */
    @GetMapping("/{id}/schedule")
    public R<ScheduleDayResp> schedule(
            @PathVariable Long id,
            @RequestParam String date) {
        return R.ok(browseService.listSchedule(id, date));
    }

    /**
     * 技师搜索（08 §2.3；36 §3.2 全文 LIKE + 非 LBS）。
     *
     * <p>关键字匹配姓名/专长标签，按评分降序。
     */
    @GetMapping("/search")
    public R<PageResult<TherapistListItemResp>> search(
            @RequestParam String keyword,
            @RequestParam(required = false) Integer cityId,
            @RequestParam(defaultValue = "1") int pageNum,
            @RequestParam(defaultValue = "20") int pageSize) {
        Long userId = StpUtil.isLogin() ? StpUtil.getLoginIdAsLong() : null;
        return R.ok(browseService.search(keyword, cityId, pageNum, pageSize, userId));
    }
}