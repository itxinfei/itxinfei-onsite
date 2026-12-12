/**
 * 作者：心飞为你飞
 * 主页：https://gitee.com/itxinfei
 * 仓库：https://gitee.com/itxinfei/onsite
 * 描述：类目树单测（08 §2.2 两级树构建）。
 */
package com.itxinfei.onsite.modules.catalog.service.impl;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import java.util.List;

import org.apache.ibatis.builder.MapperBuilderAssistant;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import com.baomidou.mybatisplus.core.MybatisConfiguration;
import com.baomidou.mybatisplus.core.metadata.TableInfoHelper;
import com.itxinfei.onsite.modules.catalog.dto.CategoryNodeResp;
import com.itxinfei.onsite.modules.catalog.entity.Category;
import com.itxinfei.onsite.modules.catalog.mapper.CategoryMapper;

/**
 * 类目树单测（08 §2.2 两级树构建）。
 *
 * @author itxinfei-onsite
 * @since 1.0.0
 */
class CategoryServiceImplTest {

    private CategoryMapper categoryMapper;
    private CategoryServiceImpl service;

    @BeforeEach
    void setUp() {
        categoryMapper = mock(CategoryMapper.class);
        service = new CategoryServiceImpl(categoryMapper);
    }

    @BeforeAll
    static void initTableInfo() {
        MapperBuilderAssistant assistant = new MapperBuilderAssistant(new MybatisConfiguration(), "");
        TableInfoHelper.initTableInfo(assistant, Category.class);
    }

    private Category cat(long id, long parentId, String name, int sort) {
        Category c = new Category();
        c.setId(id);
        c.setParentId(parentId);
        c.setName(name);
        c.setSortOrder(sort);
        c.setIsActive(1);
        return c;
    }

    @Test
    void buildsTwoLevelTree() {
        when(categoryMapper.selectList(any())).thenReturn(List.of(
                cat(1, 0, "推拿", 1),
                cat(2, 0, "足疗", 2),
                cat(11, 1, "全身推拿", 1),
                cat(12, 1, "肩颈推拿", 2)));

        List<CategoryNodeResp> tree = service.getCategoryTree();

        assertThat(tree).hasSize(2);
        assertThat(tree.get(0).name()).isEqualTo("推拿");
        assertThat(tree.get(0).children()).hasSize(2);
        assertThat(tree.get(0).children().get(0).name()).isEqualTo("全身推拿");
        assertThat(tree.get(0).children().get(0).children()).isEmpty(); // 二级无子节点
    }

    @Test
    void returnsEmptyWhenNoActiveCategories() {
        when(categoryMapper.selectList(any())).thenReturn(List.of());
        List<CategoryNodeResp> tree = service.getCategoryTree();
        assertThat(tree).isEmpty();
    }
}