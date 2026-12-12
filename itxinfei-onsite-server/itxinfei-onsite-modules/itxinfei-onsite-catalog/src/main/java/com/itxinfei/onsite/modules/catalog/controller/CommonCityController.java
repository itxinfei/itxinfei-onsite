/**
 * 作者：心飞为你飞
 * 主页：https://gitee.com/itxinfei
 * 仓库：https://gitee.com/itxinfei/onsite
 * 描述：公共城市接口（08 §6.3 common/city/open-list）。
 */
package com.itxinfei.onsite.modules.catalog.controller;

import java.util.List;

import com.itxinfei.onsite.common.web.R;
import com.itxinfei.onsite.modules.catalog.dto.CityResp;
import com.itxinfei.onsite.modules.catalog.service.HomeContentService;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 公共城市接口（08 §6.3：已开通城市列表）。
 *
 * <p>公开接口，无需登录态；数据源 city_open join region，
 * 与 C 端首页 cities（08 §2.2）同一口径（HomeContentService）。
 *
 * @author itxinfei-onsite
 * @since 1.0.0
 */
@Tag(name = "公共-城市")
@RestController
@RequestMapping("/api/v1/common/city")
public class CommonCityController {

    private final HomeContentService homeContentService;

    public CommonCityController(HomeContentService homeContentService) {
        this.homeContentService = homeContentService;
    }

    /** 已开通城市列表（08 §6.3）。 */
    @GetMapping("/open-list")
    public R<List<CityResp>> openList() {
        return R.ok(homeContentService.cities());
    }
}
