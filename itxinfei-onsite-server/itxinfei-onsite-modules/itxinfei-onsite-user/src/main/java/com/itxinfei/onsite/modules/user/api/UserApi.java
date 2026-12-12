/**
 * 作者：心飞为你飞
 * 主页：https://gitee.com/itxinfei
 * 仓库：https://gitee.com/itxinfei/onsite
 * 描述：用户域对外 API（Spring Modulith 跨模块契约，13 §16.1：api = 接口 + DTO）。
 */
package com.itxinfei.onsite.modules.user.api;

import java.util.List;

import com.itxinfei.onsite.modules.user.api.dto.NotificationDTO;
import com.itxinfei.onsite.modules.user.api.dto.UserAddressDTO;
import com.itxinfei.onsite.modules.user.api.dto.UserDTO;

/**
 * 用户域对外 API（Spring Modulith 跨模块契约，13 §16.1：api = 接口 + DTO）。
 *
 * <p>归 itxinfei-onsite-user 模块暴露；itxinfei-onsite-auth / itxinfei-onsite-order 等其他模块须经本接口操作用户，
 * 不得直接注入 {@code UserMapper}（AGENTS.md §6.1 模块所有权），
 * 亦不得依赖 {@code user.entity.*} 实体（O-77：契约仅暴露 DTO）。
 *
 * @author itxinfei-onsite
 * @since 1.0.0
 */
public interface UserApi {

    /** 按 ID 查询用户。 */
    UserDTO getById(Long id);

    /** 按微信 openid 查询用户（uk_openid 唯一）。 */
    UserDTO getByOpenid(String openid);

    /** 按手机号查询用户（uk_mobile 唯一）。 */
    UserDTO getByMobile(String mobile);

    /** 新增用户（登录注册场景，应用侧生成雪花 ID）。 */
    void insert(UserDTO user);

    /** 按 ID 更新用户（非空字段更新）。 */
    void updateById(UserDTO user);

    /**
     * 按 ID 查询用户地址（order 模块下单时取地址快照）。
     *
     * @param id 地址 ID
     * @return 地址 DTO，不存在返回 null
     */
    UserAddressDTO getAddressById(Long id);

    /**
     * 查询用户已收藏的技师 ID 集合（C 端技师列表/详情 isFavorite 标记，08 §2.3）。
     *
     * @param userId 用户 ID
     * @return 已收藏技师 ID 集合，空返回空列表
     */
    List<Long> listFavoriteTherapistIds(Long userId);

    /**
     * 查询用户站内公告通知（首页 announcements，08 §2.2）。
     *
     * <p>仅系统(2)/活动(3)类型（14 §3 notification_type 种子），
     * 按创建时间倒序取前 N 条。
     *
     * @param userId 用户 ID
     * @param limit  条数上限
     * @return 通知 DTO 列表，空返回空列表
     */
    List<NotificationDTO> listAnnouncements(Long userId, int limit);
}
