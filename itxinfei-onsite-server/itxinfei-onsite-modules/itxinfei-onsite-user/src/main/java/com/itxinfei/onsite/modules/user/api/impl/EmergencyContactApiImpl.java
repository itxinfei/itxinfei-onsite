/**
 * 作者：心飞为你飞
 * 主页：https://gitee.com/itxinfei
 * 仓库：https://gitee.com/itxinfei/onsite
 * 描述：紧急联系人域对外 API 实现（O-64：safety 模块取联系人契约）。
 */
package com.itxinfei.onsite.modules.user.api.impl;

import java.util.List;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.itxinfei.onsite.modules.user.api.EmergencyContactApi;
import com.itxinfei.onsite.modules.user.api.dto.EmergencyContactDTO;
import com.itxinfei.onsite.modules.user.entity.EmergencyContact;
import com.itxinfei.onsite.modules.user.mapper.EmergencyContactMapper;
import com.itxinfei.onsite.modules.user.support.ContactMobileCipher;
import org.springframework.stereotype.Service;

/**
 * 紧急联系人域对外 API 实现（O-64：safety 模块取联系人契约）。
 *
 * <p>归 itxinfei-onsite-user 模块所有，直接注入本域 Mapper（AGENTS §6.1）；
 * 手机号解密经 {@link ContactMobileCipher}（AES-256-GCM，明文仅供服务端短信链路）。
 *
 * @author itxinfei-onsite
 * @since 1.0.0
 */
@Service
public class EmergencyContactApiImpl implements EmergencyContactApi {

    /** 软删标记：0正常/1删除。 */
    private static final int NOT_DELETED = 0;

    private final EmergencyContactMapper emergencyContactMapper;
    private final ContactMobileCipher contactMobileCipher;

    public EmergencyContactApiImpl(EmergencyContactMapper emergencyContactMapper,
                                   ContactMobileCipher contactMobileCipher) {
        this.emergencyContactMapper = emergencyContactMapper;
        this.contactMobileCipher = contactMobileCipher;
    }

    @Override
    public List<EmergencyContactDTO> listContacts(Long userId) {
        List<EmergencyContact> list = emergencyContactMapper.selectList(
                new LambdaQueryWrapper<EmergencyContact>()
                        .eq(EmergencyContact::getUserId, userId)
                        .eq(EmergencyContact::getDeleted, NOT_DELETED)
                        .orderByDesc(EmergencyContact::getIsDefault)
                        .orderByDesc(EmergencyContact::getCreatedAt));
        return list.stream().map(this::toDto).toList();
    }

    @Override
    public EmergencyContactDTO getDefaultContact(Long userId) {
        EmergencyContact contact = emergencyContactMapper.selectOne(
                new LambdaQueryWrapper<EmergencyContact>()
                        .eq(EmergencyContact::getUserId, userId)
                        .eq(EmergencyContact::getIsDefault, 1)
                        .eq(EmergencyContact::getDeleted, NOT_DELETED)
                        .last("LIMIT 1"));
        return contact == null ? null : toDto(contact);
    }

    private EmergencyContactDTO toDto(EmergencyContact contact) {
        return new EmergencyContactDTO(
                contact.getId(),
                contact.getContactName(),
                contact.getRelationship(),
                contactMobileCipher.decrypt(contact.getContactMobileEnc()),
                contact.getIsDefault());
    }
}
