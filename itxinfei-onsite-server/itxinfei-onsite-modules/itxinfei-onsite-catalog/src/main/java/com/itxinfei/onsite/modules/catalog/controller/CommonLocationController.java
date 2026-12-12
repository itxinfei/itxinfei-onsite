/**
 * 作者：心飞为你飞
 * 主页：https://gitee.com/itxinfei
 * 仓库：https://gitee.com/itxinfei/onsite
 * 描述：公共位置接口（08 §6.4 common/location regeo/search，M1 Mock）。
 */
package com.itxinfei.onsite.modules.catalog.controller;

import java.math.BigDecimal;
import java.util.List;

import com.itxinfei.onsite.common.web.R;
import com.itxinfei.onsite.modules.catalog.dto.LocationSearchItem;
import com.itxinfei.onsite.modules.catalog.dto.RegeoResp;
import com.itxinfei.onsite.modules.catalog.service.CommonLocationService;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * 公共位置接口（08 §6.4 地图/位置）。
 *
 * <p>公开接口，无需登录态（与 {@code /api/v1/common/city}、{@code /api/v1/common/dict()}
 * 同口径，Sa-Token 未拦截 common 前缀；鉴权唯一权威见 08 §1.2）。
 *
 * <p>M1 Mock 口径（11 §10：腾讯位置服务 M2）：regeo 返回占位地址 + 坐标回显；
 * search 按 region 行政区划字典名称模糊检索、上限 20 条；M2 接真实地图后字段口径不变。
 *
 * @author itxinfei-onsite
 * @since 1.0.0
 */
@Tag(name = "公共-位置")
@RestController
@RequestMapping("/api/v1/common/location")
public class CommonLocationController {

    private final CommonLocationService commonLocationService;

    public CommonLocationController(CommonLocationService commonLocationService) {
        this.commonLocationService = commonLocationService;
    }

    /** 经纬度逆地理编码（08 §6.4；M1 占位地址 + 坐标回显）。 */
    @GetMapping("/regeo")
    public R<RegeoResp> regeo(@RequestParam("longitude") BigDecimal longitude,
                              @RequestParam("latitude") BigDecimal latitude) {
        return R.ok(commonLocationService.regeo(longitude, latitude));
    }

    /** 地址搜索（08 §6.4；M1 行政区划字典名称模糊匹配，上限 20 条）。 */
    @GetMapping("/search")
    public R<List<LocationSearchItem>> search(
            @RequestParam(value = "keyword", required = false) String keyword) {
        return R.ok(commonLocationService.search(keyword));
    }
}
