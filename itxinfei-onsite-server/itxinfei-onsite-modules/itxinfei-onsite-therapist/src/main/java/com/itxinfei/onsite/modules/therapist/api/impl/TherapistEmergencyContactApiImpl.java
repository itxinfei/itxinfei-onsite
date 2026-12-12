/**
 * 作者：心飞为你飞
 * 主页：https://gitee.com/itxinfei
 * 仓库：https://gitee.com/itxinfei/onsite
 * 描述：技师紧急联系人域对外 API 实现（O-115：safety 模块取技师联系人契约）。
 */
package com.itxinfei.onsite.modules.therapist.api.impl;

import java.util.List;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.itxinfei.onsite.modules.therapist.api.TherapistEmergencyContactApi;
import com.itxinfei.onsite.modules.therapist.api.dto.TherapistEmergencyContactDTO;
import com.itxinfei.onsite.modules.therapist.entity.TherapistEmergencyContact;
import com.itxinfei.onsite.modules.therapist.mapper.TherapistEmergencyContactMapper;
import com.itxinfei.onsite.modules.therapist.support.TherapistContactMobileCipher;
import org.springframework.stereotype.Service;

/**
 * 技师紧急联系人域对外 API 实现（O-115：safety 模块取技师联系人契约）。
 *
 * <p>归 itxinfei-onsite-therapist 模块所有，直接注入本域 Mapper（AGENTS §6.1）；
 * 手机号解密经 {@link TherapistContactMobileCipher}（AES-256-GCM，明文仅供服务端短信链路）。
 *
 * @author itxinfei-onsite
 * @since 1.0.0
 */
@Service
public class TherapistEmergencyContactApiImpl implements TherapistEmergencyContactApi {

    /** 软删标记：0正常/1删除。 */
    private static final int NOT_DELETED = 0;

    private final TherapistEmergencyContactMapper emergencyContactMapper;
    private final TherapistContactMobileCipher contactMobileCipher;

    public TherapistEmergencyContactApiImpl(TherapistEmergencyContactMapper emergencyContactMapper,
                                            TherapistContactMobileCipher contactMobileCipher) {
        this.emergencyContactMapper = emergencyContactMapper;
        this.contactMobileCipher = contactMobileCipher;
    }

    @Override
    public List<TherapistEmergencyContactDTO> listContacts(Long therapistId) {
        List<TherapistEmergencyContact> list = emergencyContactMapper.selectList(
                new LambdaQueryWrapper<TherapistEmergencyContact>()
                        .eq(TherapistEmergencyContact::getTherapistId, therapistId)
                        .eq(TherapistEmergencyContact::getDeleted, NOT_DELETED)
                        .orderByDesc(TherapistEmergencyContact::getIsDefault)
                        .orderByDesc(TherapistEmergencyContact::getCreatedAt));
        return list.stream().map(this::toDto).toList();
    }

    @Override
    public TherapistEmergencyContactDTO getDefaultContact(Long therapistId) {
        TherapistEmergencyContact contact = emergencyContactMapper.selectOne(
                new LambdaQueryWrapper<TherapistEmergencyContact>()
                        .eq(TherapistEmergencyContact::getTherapistId, therapistId)
                        .eq(TherapistEmergencyContact::getIsDefault, 1)
                        .eq(TherapistEmergencyContact::getDeleted, NOT_DELETED)
                        .last("LIMIT 1"));
        return contact == null ? null : toDto(contact);
    }

    private TherapistEmergencyContactDTO toDto(TherapistEmergencyContact contact) {
        return new TherapistEmergencyContactDTO(
                contact.getId(),
                contact.getContactName(),
                contact.getRelationship(),
                contactMobileCipher.decrypt(contact.getContactMobileEnc()),
                contact.getIsDefault());
    }
}
