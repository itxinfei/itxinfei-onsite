/**
 * 作者：心飞为你飞
 * 主页：https://gitee.com/itxinfei
 * 仓库：https://gitee.com/itxinfei/onsite
 * 描述：数据字典服务单测（08 §5.11；应用层 upsert：新增缺省值/既有项部分更新/非法状态）。
 */
package com.itxinfei.onsite.modules.admin.service.impl;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.List;

import org.apache.ibatis.builder.MapperBuilderAssistant;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

import com.baomidou.mybatisplus.core.MybatisConfiguration;
import com.baomidou.mybatisplus.core.metadata.TableInfoHelper;
import com.itxinfei.onsite.common.error.ParamException;
import com.itxinfei.onsite.modules.admin.dto.DictBatchUpdateReq;
import com.itxinfei.onsite.modules.admin.dto.DictItemReq;
import com.itxinfei.onsite.modules.admin.dto.SysDictResp;
import com.itxinfei.onsite.modules.admin.entity.SysDict;
import com.itxinfei.onsite.modules.admin.mapper.SysDictMapper;
import com.itxinfei.onsite.modules.admin.service.AuditLogService;

/**
 * 数据字典服务单测（08 §5.11；应用层 upsert：新增缺省值/既有项部分更新/非法状态）。
 *
 * @author itxinfei-onsite
 * @since 1.0.0
 */
class SysDictServiceImplTest {

    private SysDictMapper sysDictMapper;
    private AuditLogService auditLogService;
    private SysDictServiceImpl service;

    @BeforeAll
    static void initTableInfo() {
        MapperBuilderAssistant assistant = new MapperBuilderAssistant(new MybatisConfiguration(), "");
        TableInfoHelper.initTableInfo(assistant, SysDict.class);
    }

    @BeforeEach
    void setUp() {
        sysDictMapper = mock(SysDictMapper.class);
        auditLogService = mock(AuditLogService.class);
        service = new SysDictServiceImpl(sysDictMapper, auditLogService);
    }

    private SysDict dict(long id, String code, String value, int sort, int active) {
        SysDict d = new SysDict();
        d.setId(id);
        d.setDictType("order_status");
        d.setDictCode(code);
        d.setDictValue(value);
        d.setSortOrder(sort);
        d.setIsActive(active);
        return d;
    }

    @Test
    void listByTypeMapsAllItemsIncludingInactive() {
        when(sysDictMapper.selectList(any())).thenReturn(List.of(
                dict(1L, "0", "待支付", 1, 1), dict(2L, "1", "已取消", 2, 0)));

        List<SysDictResp> list = service.listByType("order_status");

        assertThat(list).hasSize(2);
        assertThat(list.get(0).id()).isEqualTo("1");
        assertThat(list.get(0).dictValue()).isEqualTo("待支付");
        assertThat(list.get(1).isActive()).isZero();
    }

    @Test
    void batchUpdateInsertsNewItemWithDefaults() {
        when(sysDictMapper.selectOne(any())).thenReturn(null);
        DictItemReq item = new DictItemReq("0", "待支付", null, null);

        service.batchUpdate("order_status", new DictBatchUpdateReq(List.of(item)), "1.2.3.4", "UA");

        ArgumentCaptor<SysDict> captor = ArgumentCaptor.forClass(SysDict.class);
        verify(sysDictMapper).insert(captor.capture());
        SysDict saved = captor.getValue();
        assertThat(saved.getDictType()).isEqualTo("order_status");
        assertThat(saved.getDictCode()).isEqualTo("0");
        assertThat(saved.getDictValue()).isEqualTo("待支付");
        assertThat(saved.getSortOrder()).isZero();
        assertThat(saved.getIsActive()).isEqualTo(1);
        verify(auditLogService).record(eq("BATCH_UPDATE_DICT"), eq("SYS_DICT"), eq("order_status"),
                any(), eq("1.2.3.4"), eq("UA"));
    }

    @Test
    void batchUpdateExistingItemPreservesOmittedFields() {
        when(sysDictMapper.selectOne(any())).thenReturn(dict(1L, "0", "旧值", 5, 0));
        DictItemReq item = new DictItemReq("0", "新值", null, null);

        service.batchUpdate("order_status", new DictBatchUpdateReq(List.of(item)), "1.2.3.4", "UA");

        ArgumentCaptor<SysDict> captor = ArgumentCaptor.forClass(SysDict.class);
        verify(sysDictMapper).updateById(captor.capture());
        SysDict updated = captor.getValue();
        assertThat(updated.getDictValue()).isEqualTo("新值");
        assertThat(updated.getSortOrder()).isEqualTo(5);
        assertThat(updated.getIsActive()).isZero();
        verify(sysDictMapper, never()).insert(any(SysDict.class));
    }

    @Test
    void batchUpdateInvalidIsActiveThrowsParamException() {
        DictItemReq item = new DictItemReq("0", "待支付", 1, 5);
        assertThatThrownBy(() -> service.batchUpdate("order_status",
                new DictBatchUpdateReq(List.of(item)), "1.2.3.4", "UA"))
                .isInstanceOf(ParamException.class);
        verify(sysDictMapper, never()).insert(any(SysDict.class));
        verify(sysDictMapper, never()).updateById(any(SysDict.class));
    }
}