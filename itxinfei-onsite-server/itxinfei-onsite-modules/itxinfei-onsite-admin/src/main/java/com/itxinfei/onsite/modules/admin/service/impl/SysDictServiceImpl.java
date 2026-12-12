/**
 * 作者：心飞为你飞
 * 主页：https://gitee.com/itxinfei
 * 仓库：https://gitee.com/itxinfei/onsite
 * 描述：数据字典服务实现（08 §5.11 /sys/dict/{type}、/sys/dict/{type}/batch）。
 */
package com.itxinfei.onsite.modules.admin.service.impl;

import java.util.List;
import java.util.Map;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.itxinfei.onsite.common.error.ParamException;
import com.itxinfei.onsite.modules.admin.dto.DictBatchUpdateReq;
import com.itxinfei.onsite.modules.admin.dto.DictItemReq;
import com.itxinfei.onsite.modules.admin.dto.SysDictResp;
import com.itxinfei.onsite.modules.admin.entity.SysDict;
import com.itxinfei.onsite.modules.admin.mapper.SysDictMapper;
import com.itxinfei.onsite.modules.admin.service.AuditLogService;
import com.itxinfei.onsite.modules.admin.service.SysDictService;

import lombok.RequiredArgsConstructor;

/**
 * 数据字典服务实现（08 §5.11 /sys/dict/{type}、/sys/dict/{type}/batch）。
 *
 * <p>sys_dict 无唯一键（DDL 仅 idx_type），按 (dict_type, dict_code) 应用层 upsert：
 * 新增项缺省 sortOrder=0/isActive=1；既有项仅改传入字段（缺省字段保持原值），不物理删除。
 *
 * @author itxinfei-onsite
 * @since 1.0.0
 */
@Service
@RequiredArgsConstructor
public class SysDictServiceImpl implements SysDictService {

    private final SysDictMapper sysDictMapper;
    private final AuditLogService auditLogService;

    @Override
    public List<SysDictResp> listByType(String dictType) {
        return sysDictMapper.selectList(new LambdaQueryWrapper<SysDict>()
                        .eq(SysDict::getDictType, dictType)
                        .orderByAsc(SysDict::getSortOrder))
                .stream()
                .map(d -> new SysDictResp(
                        String.valueOf(d.getId()),
                        d.getDictCode(),
                        d.getDictValue(),
                        d.getSortOrder(),
                        d.getIsActive()))
                .toList();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void batchUpdate(String dictType, DictBatchUpdateReq req, String ip, String userAgent) {
        for (DictItemReq item : req.items()) {
            if (item.isActive() != null && item.isActive() != 0 && item.isActive() != 1) {
                throw new ParamException("字典启用状态非法（仅 0 否 / 1 是）");
            }
            SysDict existing = sysDictMapper.selectOne(new LambdaQueryWrapper<SysDict>()
                    .eq(SysDict::getDictType, dictType)
                    .eq(SysDict::getDictCode, item.dictCode())
                    .last("LIMIT 1"));
            if (existing == null) {
                SysDict dict = new SysDict();
                dict.setDictType(dictType);
                dict.setDictCode(item.dictCode());
                dict.setDictValue(item.dictValue());
                dict.setSortOrder(item.sortOrder() == null ? 0 : item.sortOrder());
                dict.setIsActive(item.isActive() == null ? 1 : item.isActive());
                sysDictMapper.insert(dict);
            } else {
                existing.setDictValue(item.dictValue());
                if (item.sortOrder() != null) {
                    existing.setSortOrder(item.sortOrder());
                }
                if (item.isActive() != null) {
                    existing.setIsActive(item.isActive());
                }
                sysDictMapper.updateById(existing);
            }
        }
        auditLogService.record("BATCH_UPDATE_DICT", "SYS_DICT", dictType,
                Map.of("dictType", dictType, "items", req.items()), ip, userAgent);
    }
}