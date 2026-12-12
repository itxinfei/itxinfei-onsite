/**
 * 作者：心飞为你飞
 * 主页：https://gitee.com/itxinfei
 * 仓库：https://gitee.com/itxinfei/onsite
 * 描述：技师紧急联系人服务实现（08 §5.28 技师端 5 接口 · O-115 乙案）。
 */
package com.itxinfei.onsite.modules.therapist.service.impl;

import java.time.LocalDateTime;
import java.util.List;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.itxinfei.onsite.common.error.ParamException;
import com.itxinfei.onsite.modules.therapist.dto.TherapistEmergencyContactCreateReq;
import com.itxinfei.onsite.modules.therapist.dto.TherapistEmergencyContactResp;
import com.itxinfei.onsite.modules.therapist.dto.TherapistEmergencyContactUpdateReq;
import com.itxinfei.onsite.modules.therapist.entity.TherapistEmergencyContact;
import com.itxinfei.onsite.modules.therapist.mapper.TherapistEmergencyContactMapper;
import com.itxinfei.onsite.modules.therapist.service.TherapistEmergencyContactService;
import com.itxinfei.onsite.modules.therapist.support.TherapistContactMobileCipher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * 技师紧急联系人服务实现（08 §5.28 技师端 {@code /api/v1/therapist/safety/emergency-contacts*} 5 接口）。
 *
 * <p>与 C 端 {@code EmergencyContactServiceImpl} 同构，仅归属列由 userId 换 therapistId。
 * 上限 3 条：24 暂无「联系人已达上限」注册码（C 端同口径），走 {@link ParamException}(10002)
 * + message 覆盖兜底（O-63 登记，补码后切换）；软删行清默认标记避免 uk_therapist_default 冲突。
 *
 * @author itxinfei-onsite
 * @since 1.0.0
 */
@Service
public class TherapistEmergencyContactServiceImpl implements TherapistEmergencyContactService {

    /** 每技师联系人上限（07 §2.14.4 表注释明文 3 条）。 */
    private static final int MAX_CONTACTS = 3;

    /** 软删标记：0正常/1删除。 */
    private static final int NOT_DELETED = 0;

    private final TherapistEmergencyContactMapper emergencyContactMapper;
    private final TherapistContactMobileCipher contactMobileCipher;

    public TherapistEmergencyContactServiceImpl(TherapistEmergencyContactMapper emergencyContactMapper,
                                                TherapistContactMobileCipher contactMobileCipher) {
        this.emergencyContactMapper = emergencyContactMapper;
        this.contactMobileCipher = contactMobileCipher;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long create(Long therapistId, TherapistEmergencyContactCreateReq req) {
        Long count = countActive(therapistId);
        if (count >= MAX_CONTACTS) {
            throw new ParamException("紧急联系人已达上限（" + MAX_CONTACTS + " 条）");
        }
        TherapistEmergencyContact contact = new TherapistEmergencyContact();
        contact.setTherapistId(therapistId);
        contact.setContactName(req.contactName());
        contact.setRelationship(req.relationship() == null ? 0 : req.relationship());
        contact.setContactMobileEnc(contactMobileCipher.encrypt(req.contactMobile()));
        contact.setIsDefault(0);
        contact.setDeleted(NOT_DELETED);
        contact.setCreatedAt(LocalDateTime.now());
        contact.setUpdatedAt(LocalDateTime.now());
        emergencyContactMapper.insert(contact);
        // 首条联系人自动设为默认（报警/行程分享取默认联系人，无默认不可用）
        if (count == 0) {
            setDefault(therapistId, contact.getId());
        }
        return contact.getId();
    }

    @Override
    public List<TherapistEmergencyContactResp> list(Long therapistId) {
        List<TherapistEmergencyContact> list = emergencyContactMapper.selectList(
                new LambdaQueryWrapper<TherapistEmergencyContact>()
                        .eq(TherapistEmergencyContact::getTherapistId, therapistId)
                        .eq(TherapistEmergencyContact::getDeleted, NOT_DELETED)
                        .orderByDesc(TherapistEmergencyContact::getIsDefault)
                        .orderByDesc(TherapistEmergencyContact::getCreatedAt));
        return list.stream().map(this::toResp).toList();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void update(Long therapistId, Long id, TherapistEmergencyContactUpdateReq req) {
        TherapistEmergencyContact contact = requireOwned(therapistId, id);
        TherapistEmergencyContact update = new TherapistEmergencyContact();
        update.setId(contact.getId());
        update.setUpdatedAt(LocalDateTime.now());
        if (req.contactName() != null) {
            update.setContactName(req.contactName());
        }
        if (req.relationship() != null) {
            update.setRelationship(req.relationship());
        }
        if (req.contactMobile() != null) {
            update.setContactMobileEnc(contactMobileCipher.encrypt(req.contactMobile()));
        }
        emergencyContactMapper.updateById(update);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void delete(Long therapistId, Long id) {
        TherapistEmergencyContact contact = requireOwned(therapistId, id);
        TherapistEmergencyContact update = new TherapistEmergencyContact();
        update.setId(contact.getId());
        update.setDeleted(1);
        update.setIsDefault(0);
        update.setUpdatedAt(LocalDateTime.now());
        emergencyContactMapper.updateById(update);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void setDefault(Long therapistId, Long id) {
        requireOwned(therapistId, id);
        // 先清原默认再置新默认（uk_therapist_default 唯一键，保证每技师最多 1 条默认）
        emergencyContactMapper.update(null, new LambdaUpdateWrapper<TherapistEmergencyContact>()
                .eq(TherapistEmergencyContact::getTherapistId, therapistId)
                .eq(TherapistEmergencyContact::getDeleted, NOT_DELETED)
                .eq(TherapistEmergencyContact::getIsDefault, 1)
                .set(TherapistEmergencyContact::getIsDefault, 0)
                .set(TherapistEmergencyContact::getUpdatedAt, LocalDateTime.now()));
        TherapistEmergencyContact update = new TherapistEmergencyContact();
        update.setId(id);
        update.setIsDefault(1);
        update.setUpdatedAt(LocalDateTime.now());
        emergencyContactMapper.updateById(update);
    }

    private Long countActive(Long therapistId) {
        return emergencyContactMapper.selectCount(new LambdaQueryWrapper<TherapistEmergencyContact>()
                .eq(TherapistEmergencyContact::getTherapistId, therapistId)
                .eq(TherapistEmergencyContact::getDeleted, NOT_DELETED));
    }

    /** 取本人有效联系人，不存在或不属于本人即 10002 兜底（同上限口径，O-63 范式）。 */
    private TherapistEmergencyContact requireOwned(Long therapistId, Long id) {
        TherapistEmergencyContact contact = emergencyContactMapper.selectOne(
                new LambdaQueryWrapper<TherapistEmergencyContact>()
                        .eq(TherapistEmergencyContact::getId, id)
                        .eq(TherapistEmergencyContact::getTherapistId, therapistId)
                        .eq(TherapistEmergencyContact::getDeleted, NOT_DELETED)
                        .last("LIMIT 1"));
        if (contact == null) {
            throw new ParamException("联系人不存在");
        }
        return contact;
    }

    /** 出参脱敏：仅姓名+关系+尾号（解密取尾号，明文永不出参）。 */
    private TherapistEmergencyContactResp toResp(TherapistEmergencyContact contact) {
        String plain = contactMobileCipher.decrypt(contact.getContactMobileEnc());
        String masked = plain.substring(0, Math.min(3, plain.length())) + "****"
                + plain.substring(Math.max(0, plain.length() - 4));
        return new TherapistEmergencyContactResp(
                String.valueOf(contact.getId()),
                contact.getContactName(),
                contact.getRelationship(),
                masked,
                contact.getIsDefault(),
                contact.getCreatedAt()
        );
    }
}
