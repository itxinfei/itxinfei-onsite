/**
 * 作者：心飞为你飞
 * 主页：https://gitee.com/itxinfei
 * 仓库：https://gitee.com/itxinfei/onsite
 * 描述：用户地址簿服务实现（08 §2.9 地址簿 CRUD）。
 */
package com.itxinfei.onsite.modules.user.service.impl;

import java.util.List;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.itxinfei.onsite.common.error.BusinessException;
import com.itxinfei.onsite.infrastructure.config.ConfigService;
import com.itxinfei.onsite.modules.user.dto.UserAddressCreateReq;
import com.itxinfei.onsite.modules.user.dto.UserAddressResp;
import com.itxinfei.onsite.modules.user.dto.UserAddressUpdateReq;
import com.itxinfei.onsite.modules.user.entity.UserAddress;
import com.itxinfei.onsite.modules.user.error.UserErrorCode;
import com.itxinfei.onsite.modules.user.mapper.UserAddressMapper;
import com.itxinfei.onsite.modules.user.service.UserAddressService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * 用户地址簿服务实现（08 §2.9 地址簿 CRUD）。
 *
 * <p>地址上限经 {@link ConfigService#getInt(String, int)} 读取（35 §3.15
 * {@code user.address_max_count}），超限抛 20023；设默认走 G5 原子取消原默认 + 本条置默认。
 * 编辑用 {@link LambdaUpdateWrapper} 仅更新业务字段，不覆盖时间列（由 DB ON UPDATE 维护）。
 *
 * @author itxinfei-onsite
 * @since 1.0.0
 */
@Service
public class UserAddressServiceImpl implements UserAddressService {

    /** 地址上限参数键（35 §3.15）。 */
    private static final String ADDRESS_MAX_KEY = "user.address_max_count";

    /** 地址上限兜底默认值（07 表注明文 10 条，35 §3.15）。 */
    private static final int ADDRESS_MAX_DEFAULT = 10;

    private final UserAddressMapper userAddressMapper;
    private final ConfigService configService;

    public UserAddressServiceImpl(UserAddressMapper userAddressMapper, ConfigService configService) {
        this.userAddressMapper = userAddressMapper;
        this.configService = configService;
    }

    @Override
    public List<UserAddressResp> list(Long userId) {
        List<UserAddress> list = userAddressMapper.selectList(new LambdaQueryWrapper<UserAddress>()
                .eq(UserAddress::getUserId, userId)
                .orderByDesc(UserAddress::getIsDefault)
                .orderByDesc(UserAddress::getCreatedAt));
        return list.stream().map(this::toResp).toList();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long create(Long userId, UserAddressCreateReq req) {
        checkAddressLimit(userId);
        UserAddress addr = new UserAddress();
        addr.setUserId(userId);
        addr.setName(req.name());
        addr.setMobile(req.mobile());
        addr.setProvince(req.province());
        addr.setCity(req.city());
        addr.setDistrict(req.district());
        addr.setStreet(req.street());
        addr.setAddress(req.address());
        addr.setLongitude(req.longitude());
        addr.setLatitude(req.latitude());
        boolean isDefault = Boolean.TRUE.equals(req.isDefault());
        addr.setIsDefault(isDefault ? 1 : 0);
        // G5：新建即设默认时，先取消原默认（uk_user_default 保证唯一）
        if (isDefault) {
            clearDefault(userId);
        }
        userAddressMapper.insert(addr);
        return addr.getId();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void update(Long userId, Long id, UserAddressUpdateReq req) {
        requireOwned(userId, id);
        LambdaUpdateWrapper<UserAddress> wrapper = new LambdaUpdateWrapper<UserAddress>()
                .eq(UserAddress::getId, id)
                .eq(UserAddress::getUserId, userId);
        if (req.name() != null) {
            wrapper.set(UserAddress::getName, req.name());
        }
        if (req.mobile() != null) {
            wrapper.set(UserAddress::getMobile, req.mobile());
        }
        if (req.province() != null) {
            wrapper.set(UserAddress::getProvince, req.province());
        }
        if (req.city() != null) {
            wrapper.set(UserAddress::getCity, req.city());
        }
        if (req.district() != null) {
            wrapper.set(UserAddress::getDistrict, req.district());
        }
        if (req.street() != null) {
            wrapper.set(UserAddress::getStreet, req.street());
        }
        if (req.address() != null) {
            wrapper.set(UserAddress::getAddress, req.address());
        }
        if (req.longitude() != null) {
            wrapper.set(UserAddress::getLongitude, req.longitude());
        }
        if (req.latitude() != null) {
            wrapper.set(UserAddress::getLatitude, req.latitude());
        }
        if (Boolean.TRUE.equals(req.isDefault())) {
            clearDefault(userId);
            wrapper.set(UserAddress::getIsDefault, 1);
        }
        userAddressMapper.update(null, wrapper);
    }

    @Override
    public void delete(Long userId, Long id) {
        UserAddress addr = requireOwned(userId, id);
        // user_address 无 deleted 列，物理删除
        userAddressMapper.deleteById(addr.getId());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void setDefault(Long userId, Long id) {
        UserAddress addr = requireOwned(userId, id);
        // G5：原子取消原默认 + 本条置默认（uk_user_default 兜底保证唯一）
        clearDefault(userId);
        UserAddress update = new UserAddress();
        update.setId(addr.getId());
        update.setIsDefault(1);
        userAddressMapper.updateById(update);
    }

    // ===== 内部方法 =====

    /** 校验地址上限：超限抛 20023（上限经 ConfigService 读取，35 §3.15）。 */
    private void checkAddressLimit(Long userId) {
        int max = configService.getInt(ADDRESS_MAX_KEY, ADDRESS_MAX_DEFAULT);
        Long count = userAddressMapper.selectCount(new LambdaQueryWrapper<UserAddress>()
                .eq(UserAddress::getUserId, userId));
        if (count != null && count >= max) {
            throw new BusinessException(UserErrorCode.ADDRESS_LIMIT_EXCEEDED,
                    UserErrorCode.ADDRESS_LIMIT_EXCEEDED.getMessage().replace("{max}", String.valueOf(max)));
        }
    }

    /** 查地址并校验归属（不存在或不属于该用户抛 20033 兜底）。 */
    private UserAddress requireOwned(Long userId, Long id) {
        UserAddress addr = userAddressMapper.selectOne(new LambdaQueryWrapper<UserAddress>()
                .eq(UserAddress::getId, id)
                .eq(UserAddress::getUserId, userId));
        if (addr == null) {
            throw new BusinessException(UserErrorCode.ADDRESS_NOT_FOUND);
        }
        return addr;
    }

    /** 取消该用户原默认地址（uk_user_default 保证唯一）。 */
    private void clearDefault(Long userId) {
        userAddressMapper.update(null, new LambdaUpdateWrapper<UserAddress>()
                .eq(UserAddress::getUserId, userId)
                .eq(UserAddress::getIsDefault, 1)
                .set(UserAddress::getIsDefault, 0));
    }

    private UserAddressResp toResp(UserAddress a) {
        return new UserAddressResp(
                String.valueOf(a.getId()),
                a.getName(),
                a.getMobile(),
                a.getProvince(),
                a.getCity(),
                a.getDistrict(),
                a.getStreet(),
                a.getAddress(),
                a.getLongitude(),
                a.getLatitude(),
                a.getIsDefault()
        );
    }
}
