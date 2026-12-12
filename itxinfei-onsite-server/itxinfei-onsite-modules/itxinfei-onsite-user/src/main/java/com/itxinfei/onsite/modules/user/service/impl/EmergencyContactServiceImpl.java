/**
 * 作者：心飞为你飞
 * 主页：https://gitee.com/itxinfei
 * 仓库：https://gitee.com/itxinfei/onsite
 * 描述：紧急联系人服务实现（08 §5.28 C 端 user/safety/emergency-contacts 5 接口）。
 */
package com.itxinfei.onsite.modules.user.service.impl;

import java.time.LocalDateTime;
import java.util.List;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.itxinfei.onsite.common.error.ParamException;
import com.itxinfei.onsite.modules.user.dto.EmergencyContactCreateReq;
import com.itxinfei.onsite.modules.user.dto.EmergencyContactResp;
import com.itxinfei.onsite.modules.user.dto.EmergencyContactUpdateReq;
import com.itxinfei.onsite.modules.user.entity.EmergencyContact;
import com.itxinfei.onsite.modules.user.mapper.EmergencyContactMapper;
import com.itxinfei.onsite.modules.user.service.EmergencyContactService;
import com.itxinfei.onsite.modules.user.support.ContactMobileCipher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * 紧急联系人服务实现（08 §5.28 C 端 user/safety/emergency-contacts 5 接口）。
 *
 * <p>上限 3 条：24 暂无「联系人已达上限」注册码（20023 地址/20024 收藏均不对应），
 * 按 O-60/ticket 先例走 {@link ParamException}(10002) + message 覆盖兜底（45 §8 O-63 登记，补码后切换）。
 * 软删行清默认标记，避免 uk_user_default（user_id,is_default,deleted）多删默认行时唯一键冲突。
 *
 * @author itxinfei-onsite
 * @since 1.0.0
 */
@Service
public class EmergencyContactServiceImpl implements EmergencyContactService {

    /** 每用户联系人上限（07 §2.14.4 表注释明文 3 条）。 */
    private static final int MAX_CONTACTS = 3;

    /** 软删标记：0正常/1删除。 */
    private static final int NOT_DELETED = 0;

    private final EmergencyContactMapper emergencyContactMapper;
    private final ContactMobileCipher contactMobileCipher;

    public EmergencyContactServiceImpl(EmergencyContactMapper emergencyContactMapper,
                                       ContactMobileCipher contactMobileCipher) {
        this.emergencyContactMapper = emergencyContactMapper;
        this.contactMobileCipher = contactMobileCipher;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long create(Long userId, EmergencyContactCreateReq req) {
        Long count = countActive(userId);
        if (count >= MAX_CONTACTS) {
            throw new ParamException("紧急联系人已达上限（" + MAX_CONTACTS + " 条）");
        }
        EmergencyContact contact = new EmergencyContact();
        contact.setUserId(userId);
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
            setDefault(userId, contact.getId());
        }
        return contact.getId();
    }

    @Override
    public List<EmergencyContactResp> list(Long userId) {
        List<EmergencyContact> list = emergencyContactMapper.selectList(new LambdaQueryWrapper<EmergencyContact>()
                .eq(EmergencyContact::getUserId, userId)
                .eq(EmergencyContact::getDeleted, NOT_DELETED)
                .orderByDesc(EmergencyContact::getIsDefault)
                .orderByDesc(EmergencyContact::getCreatedAt));
        return list.stream().map(this::toResp).toList();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void update(Long userId, Long id, EmergencyContactUpdateReq req) {
        EmergencyContact contact = requireOwned(userId, id);
        EmergencyContact update = new EmergencyContact();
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
    public void delete(Long userId, Long id) {
        EmergencyContact contact = requireOwned(userId, id);
        EmergencyContact update = new EmergencyContact();
        update.setId(contact.getId());
        update.setDeleted(1);
        update.setIsDefault(0);
        update.setUpdatedAt(LocalDateTime.now());
        emergencyContactMapper.updateById(update);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void setDefault(Long userId, Long id) {
        requireOwned(userId, id);
        // 先清原默认再置新默认（uk_user_default 唯一键，保证每用户最多 1 条默认）
        emergencyContactMapper.update(null, new LambdaUpdateWrapper<EmergencyContact>()
                .eq(EmergencyContact::getUserId, userId)
                .eq(EmergencyContact::getDeleted, NOT_DELETED)
                .eq(EmergencyContact::getIsDefault, 1)
                .set(EmergencyContact::getIsDefault, 0)
                .set(EmergencyContact::getUpdatedAt, LocalDateTime.now()));
        EmergencyContact update = new EmergencyContact();
        update.setId(id);
        update.setIsDefault(1);
        update.setUpdatedAt(LocalDateTime.now());
        emergencyContactMapper.updateById(update);
    }

    private Long countActive(Long userId) {
        return emergencyContactMapper.selectCount(new LambdaQueryWrapper<EmergencyContact>()
                .eq(EmergencyContact::getUserId, userId)
                .eq(EmergencyContact::getDeleted, NOT_DELETED));
    }

    /** 取本人有效联系人，不存在或不属于本人即 10002 兜底（同上限口径，O-63 范式）。 */
    private EmergencyContact requireOwned(Long userId, Long id) {
        EmergencyContact contact = emergencyContactMapper.selectOne(new LambdaQueryWrapper<EmergencyContact>()
                .eq(EmergencyContact::getId, id)
                .eq(EmergencyContact::getUserId, userId)
                .eq(EmergencyContact::getDeleted, NOT_DELETED)
                .last("LIMIT 1"));
        if (contact == null) {
            throw new ParamException("联系人不存在");
        }
        return contact;
    }

    /** 出参脱敏：仅姓名+关系+尾号（解密取尾号，明文永不出参）。 */
    private EmergencyContactResp toResp(EmergencyContact contact) {
        String plain = contactMobileCipher.decrypt(contact.getContactMobileEnc());
        String masked = plain.substring(0, Math.min(3, plain.length())) + "****"
                + plain.substring(Math.max(0, plain.length() - 4));
        return new EmergencyContactResp(
                String.valueOf(contact.getId()),
                contact.getContactName(),
                contact.getRelationship(),
                masked,
                contact.getIsDefault(),
                contact.getCreatedAt()
        );
    }
}
