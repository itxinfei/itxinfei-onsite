/**
 * 作者：心飞为你飞
 * 主页：https://gitee.com/itxinfei
 * 仓库：https://gitee.com/itxinfei/onsite
 * 描述：紧急联系人服务单测（08 §5.28 上限 3 条/默认唯一/越权防护/尾号脱敏）。
 */
package com.itxinfei.onsite.modules.user.service.impl;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.List;
import java.util.Optional;

import com.baomidou.mybatisplus.core.MybatisConfiguration;
import com.baomidou.mybatisplus.core.conditions.Wrapper;
import com.baomidou.mybatisplus.core.metadata.TableInfoHelper;
import com.itxinfei.onsite.common.error.ParamException;
import com.itxinfei.onsite.modules.user.dto.EmergencyContactCreateReq;
import com.itxinfei.onsite.modules.user.dto.EmergencyContactResp;
import com.itxinfei.onsite.modules.user.entity.EmergencyContact;
import com.itxinfei.onsite.modules.user.mapper.EmergencyContactMapper;
import com.itxinfei.onsite.modules.user.support.ContactMobileCipher;
import org.apache.ibatis.builder.MapperBuilderAssistant;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

/**
 * 紧急联系人服务单测（08 §5.28 上限 3 条/默认唯一/越权防护/尾号脱敏）。
 *
 * @author itxinfei-onsite
 * @since 1.0.0
 */
class EmergencyContactServiceImplTest {

    private EmergencyContactMapper mapper;
    private ContactMobileCipher cipher;
    private EmergencyContactServiceImpl service;

    @BeforeEach
    void setUp() {
        mapper = mock(EmergencyContactMapper.class);
        cipher = mock(ContactMobileCipher.class);
        service = new EmergencyContactServiceImpl(mapper, cipher);
    }

    /**
     * MP Lambda 缓存初始化：纯单测不启动 Spring/MP 环境，LambdaQueryWrapper 取列名需实体 TableInfo。
     */
    @BeforeAll
    static void initTableInfo() {
        MapperBuilderAssistant assistant = new MapperBuilderAssistant(new MybatisConfiguration(), "");
        TableInfoHelper.initTableInfo(assistant, EmergencyContact.class);
    }

    private EmergencyContactCreateReq createReq() {
        return new EmergencyContactCreateReq("张三", 1, "13812345678");
    }

    @Test
    void createEncryptsMobileAndStoresNotDefault() {
        when(mapper.selectCount(any())).thenReturn(0L);
        when(cipher.encrypt("13812345678")).thenReturn("ENC");
        when(mapper.insert(any(EmergencyContact.class))).thenAnswer(inv -> {
            inv.getArgument(0, EmergencyContact.class).setId(100L);
            return 1;
        });
        when(mapper.selectOne(any())).thenAnswer(inv -> {
            EmergencyContact c = new EmergencyContact();
            c.setId(100L);
            c.setUserId(1L);
            c.setDeleted(0);
            return c;
        });

        Long id = service.create(1L, createReq());

        assertThat(id).isEqualTo(100L);
        ArgumentCaptor<EmergencyContact> captor = ArgumentCaptor.forClass(EmergencyContact.class);
        verify(mapper).insert(captor.capture());
        assertThat(captor.getValue().getContactMobileEnc()).isEqualTo("ENC");
        assertThat(captor.getValue().getIsDefault()).isEqualTo(0);
        assertThat(captor.getValue().getDeleted()).isEqualTo(0);
        // 首条自动设默认
        verify(mapper).update(any(), any());
    }

    @Test
    void createRejectsWhenLimitReached() {
        when(mapper.selectCount(any())).thenReturn(3L);
        assertThatThrownBy(() -> service.create(1L, createReq()))
                .isInstanceOf(ParamException.class)
                .hasMessageContaining("已达上限");
        verify(mapper, never()).insert(any(EmergencyContact.class));
    }

    @Test
    void listMasksMobileTail() {
        EmergencyContact c = new EmergencyContact();
        c.setId(1L);
        c.setUserId(1L);
        c.setContactName("张三");
        c.setRelationship(2);
        c.setContactMobileEnc("ENC");
        c.setIsDefault(1);
        c.setDeleted(0);
        when(mapper.selectList(any())).thenReturn(List.of(c));
        when(cipher.decrypt("ENC")).thenReturn("13812345678");

        List<EmergencyContactResp> list = service.list(1L);

        assertThat(list).hasSize(1);
        assertThat(list.get(0).mobileMasked()).isEqualTo("138****5678");
        assertThat(list.get(0).id()).isEqualTo("1");
        assertThat(list.get(0).isDefault()).isEqualTo(1);
    }

    @Test
    void updateRejectsForeignContact() {
        when(mapper.selectOne(any())).thenReturn(null);
        assertThatThrownBy(() -> service.update(1L, 9L,
                new com.itxinfei.onsite.modules.user.dto.EmergencyContactUpdateReq("李四", null, null)))
                .isInstanceOf(ParamException.class)
                .hasMessageContaining("不存在");
    }

    @Test
    void setDefaultClearsOldDefaultFirst() {
        when(mapper.selectOne(any())).thenAnswer(inv -> {
            EmergencyContact c = new EmergencyContact();
            c.setId(2L);
            c.setUserId(1L);
            c.setDeleted(0);
            return c;
        });

        service.setDefault(1L, 2L);

        // 先批量清原默认，再置新默认
        verify(mapper).update(org.mockito.ArgumentMatchers.isNull(), any());
        ArgumentCaptor<EmergencyContact> captor = ArgumentCaptor.forClass(EmergencyContact.class);
        verify(mapper).updateById(captor.capture());
        assertThat(captor.getValue().getId()).isEqualTo(2L);
        assertThat(captor.getValue().getIsDefault()).isEqualTo(1);
    }
}
