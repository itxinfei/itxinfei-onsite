/**
 * 作者：心飞为你飞
 * 主页：https://gitee.com/itxinfei
 * 仓库：https://gitee.com/itxinfei/onsite
 * 描述：C 端类目与服务项目公开接口（08 §2.2 首页类目树 + §2.4 服务项目）。
 */
package com.itxinfei.onsite.modules.catalog.controller;

import java.util.List;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.itxinfei.onsite.common.web.R;
import com.itxinfei.onsite.modules.catalog.dto.BannerResp;
import com.itxinfei.onsite.modules.catalog.dto.CategoryNodeResp;
import com.itxinfei.onsite.modules.catalog.dto.CityResp;
import com.itxinfei.onsite.modules.catalog.dto.HomeOperationSlotsResp;
import com.itxinfei.onsite.modules.catalog.dto.UserServiceDetailResp;
import com.itxinfei.onsite.modules.catalog.dto.UserServiceItemResp;
import com.itxinfei.onsite.modules.catalog.service.CategoryService;
import com.itxinfei.onsite.modules.catalog.service.HomeContentService;
import com.itxinfei.onsite.modules.catalog.service.HomeOperationSlotService;
import com.itxinfei.onsite.modules.catalog.service.ServiceItemService;

import io.swagger.v3.oas.annotations.tags.Tag;

/**
 * C 端类目与服务项目公开接口（08 §2.2 首页类目树 + §2.4 服务项目）。
 *
 * <p>均为公开接口，无需登录态（浏览先于注册，01 §3 用户旅程）。
 *
 * @author itxinfei-onsite
 * @since 1.0.0
 */
@Tag(name = "C 端类目与服务项目")
@RestController
@RequestMapping("/api/v1/user")
public class UserCatalogController {

    private final CategoryService categoryService;
    private final ServiceItemService serviceItemService;
    private final HomeContentService homeContentService;
    private final HomeOperationSlotService homeOperationSlotService;

    public UserCatalogController(CategoryService categoryService, ServiceItemService serviceItemService,
                                 HomeContentService homeContentService,
                                 HomeOperationSlotService homeOperationSlotService) {
        this.categoryService = categoryService;
        this.serviceItemService = serviceItemService;
        this.homeContentService = homeContentService;
        this.homeOperationSlotService = homeOperationSlotService;
    }

    /** 服务类目树（08 §2.2 GET /api/v1/user/home/categories）。 */
    @GetMapping("/home/categories")
    public R<List<CategoryNodeResp>> categories() {
        return R.ok(categoryService.getCategoryTree());
    }

    /** 首页 Banner 列表（08 §2.2 GET /api/v1/user/home/banners，36 §3.1 数据源 marketing_activity）。 */
    @GetMapping("/home/banners")
    public R<List<BannerResp>> banners() {
        return R.ok(homeContentService.banners());
    }

    /** 已开通城市列表（08 §2.2 GET /api/v1/user/home/cities，数据源 city_open join region）。 */
    @GetMapping("/home/cities")
    public R<List<CityResp>> cities() {
        return R.ok(homeContentService.cities());
    }

    /** 首页服务入口与场景运营位（08 §2.2，公开配置，匿名可访问）。 */
    @GetMapping("/home/operation-slots")
    public R<HomeOperationSlotsResp> operationSlots() {
        return R.ok(homeOperationSlotService.getPublicSlots());
    }

    /** 服务项目列表（08 §2.4 GET /api/v1/user/service/list，按类目/商户/城市筛选）。 */
    @GetMapping("/service/list")
    public R<List<UserServiceItemResp>> list(
            @RequestParam(required = false) Integer categoryId,
            @RequestParam(required = false) Long merchantId,
            @RequestParam(required = false) Integer cityId) {
        return R.ok(serviceItemService.listForUser(categoryId, merchantId, cityId));
    }

    /** 项目详情（08 §2.4 GET /api/v1/user/service/{id}，含 sku_list 多时长档位）。 */
    @GetMapping("/service/{id}")
    public R<UserServiceDetailResp> detail(@PathVariable Long id) {
        return R.ok(serviceItemService.getDetailForUser(id));
    }
}