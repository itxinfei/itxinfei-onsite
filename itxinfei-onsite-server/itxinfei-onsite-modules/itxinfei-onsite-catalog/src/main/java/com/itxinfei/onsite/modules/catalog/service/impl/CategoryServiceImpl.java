/**
 * 作者：心飞为你飞
 * 主页：https://gitee.com/itxinfei
 * 仓库：https://gitee.com/itxinfei/onsite
 * 描述：CategoryService 实现：查启用类目构建两级树。
 */
package com.itxinfei.onsite.modules.catalog.service.impl;

import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.itxinfei.onsite.modules.catalog.dto.CategoryNodeResp;
import com.itxinfei.onsite.modules.catalog.entity.Category;
import com.itxinfei.onsite.modules.catalog.mapper.CategoryMapper;
import com.itxinfei.onsite.modules.catalog.service.CategoryService;

/**
 * {@link CategoryService} 实现：查启用类目构建两级树。
 *
 * @author itxinfei-onsite
 * @since 1.0.0
 */
@Service
public class CategoryServiceImpl implements CategoryService {

    private final CategoryMapper categoryMapper;

    public CategoryServiceImpl(CategoryMapper categoryMapper) {
        this.categoryMapper = categoryMapper;
    }

    @Override
    public List<CategoryNodeResp> getCategoryTree() {
        List<Category> all = categoryMapper.selectList(
                new LambdaQueryWrapper<Category>()
                        .eq(Category::getIsActive, 1)
                        .orderByAsc(Category::getSortOrder));

        // 按 parentId 分组：0 为一级，其余为二级
        Map<Long, List<Category>> byParent = all.stream()
                .collect(Collectors.groupingBy(Category::getParentId));

        return byParent.getOrDefault(0L, List.of()).stream()
                .map(parent -> toNode(parent, byParent.getOrDefault(parent.getId(), List.of())))
                .collect(Collectors.toList());
    }

    private CategoryNodeResp toNode(Category parent, List<Category> children) {
        return new CategoryNodeResp(
                String.valueOf(parent.getId()),
                parent.getName(),
                parent.getIcon(),
                parent.getSortOrder(),
                children.stream()
                        .sorted(Comparator.comparing(Category::getSortOrder))
                        .map(c -> toNode(c, List.of()))
                        .collect(Collectors.toList()));
    }
}