/**
 * 作者：心飞为你飞
 * 主页：https://gitee.com/itxinfei
 * 仓库：https://gitee.com/itxinfei/onsite
 * 描述：公共字典接口（08 §6.3 common/dict/{type}）。
 */
package com.itxinfei.onsite.modules.admin.controller;

import java.util.List;

import com.itxinfei.onsite.common.web.R;
import com.itxinfei.onsite.modules.admin.dto.SysDictResp;
import com.itxinfei.onsite.modules.admin.service.SysDictService;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 公共字典接口（08 §6.3：公开字典，城市/类目/等级枚举）。
 *
 * <p>公开接口，无需登录态；仅出启用项（isActive=1），停用项仅运营端 CRUD 可见。
 * 数据源 sys_dict（A10 字典管理，admin 模块所有）。
 *
 * @author itxinfei-onsite
 * @since 1.0.0
 */
@Tag(name = "公共-字典")
@RestController
@RequestMapping("/api/v1/common/dict")
public class CommonDictController {

    private final SysDictService sysDictService;

    public CommonDictController(SysDictService sysDictService) {
        this.sysDictService = sysDictService;
    }

    /** 公开字典（08 §6.3：按类型取枚举项，sortOrder 升序）。 */
    @GetMapping("/{type}")
    public R<List<SysDictResp>> dict(@PathVariable String type) {
        List<SysDictResp> all = sysDictService.listByType(type);
        return R.ok(all.stream().filter(d -> d.isActive() != null && d.isActive() == 1).toList());
    }
}
