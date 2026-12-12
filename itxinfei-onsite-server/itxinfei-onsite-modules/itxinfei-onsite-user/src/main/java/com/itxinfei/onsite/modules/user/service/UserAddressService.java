/**
 * 作者：心飞为你飞
 * 主页：https://gitee.com/itxinfei
 * 仓库：https://gitee.com/itxinfei/onsite
 * 描述：用户地址簿服务（08 §2.9 地址簿 CRUD）。
 */
package com.itxinfei.onsite.modules.user.service;

import java.util.List;

import com.itxinfei.onsite.modules.user.dto.UserAddressCreateReq;
import com.itxinfei.onsite.modules.user.dto.UserAddressResp;
import com.itxinfei.onsite.modules.user.dto.UserAddressUpdateReq;

/**
 * 用户地址簿服务（08 §2.9 地址簿 CRUD）。
 *
 * <p>地址上限经 {@code ConfigService.getInt("user.address_max_count", 10)} 读取（35 §3.15），
 * 超限抛 20023；设默认走 G5 原子取消原默认 + 本条置默认。
 *
 * @author itxinfei-onsite
 * @since 1.0.0
 */
public interface UserAddressService {

    /** 地址簿列表（默认地址在前）。 */
    List<UserAddressResp> list(Long userId);

    /** 新建地址，返回地址 ID（超限抛 20023）。 */
    Long create(Long userId, UserAddressCreateReq req);

    /** 编辑地址（部分更新；isDefault=true 触发 G5 原子切换）。 */
    void update(Long userId, Long id, UserAddressUpdateReq req);

    /** 删除地址（物理删除；无 deleted 列）。 */
    void delete(Long userId, Long id);

    /** 设为默认地址（G5：取消原默认 + 本条置默认，原子操作）。 */
    void setDefault(Long userId, Long id);
}
