/**
 * 作者：心飞为你飞
 * 主页：https://gitee.com/itxinfei
 * 仓库：https://gitee.com/itxinfei/onsite
 * 描述：技师收藏服务实现（08 §2.9 收藏 toggle/list）。
 */
package com.itxinfei.onsite.modules.user.service.impl;

import java.util.List;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.itxinfei.onsite.modules.user.dto.FavoriteToggleResp;
import com.itxinfei.onsite.modules.user.dto.UserFavoriteResp;
import com.itxinfei.onsite.modules.user.entity.UserFavorite;
import com.itxinfei.onsite.modules.user.mapper.UserFavoriteMapper;
import com.itxinfei.onsite.modules.user.service.UserFavoriteService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * 技师收藏服务实现（08 §2.9 收藏 toggle/list）。
 *
 * <p>toggle 依赖 {@code uk_user_therapist} 唯一键：已收藏则物理删除该行，未收藏则插入新行，
 * 返回切换后的收藏态；同一事务内完成，保证幂等（重复切换结果一致）。
 *
 * @author itxinfei-onsite
 * @since 1.0.0
 */
@Service
public class UserFavoriteServiceImpl implements UserFavoriteService {

    private final UserFavoriteMapper userFavoriteMapper;

    public UserFavoriteServiceImpl(UserFavoriteMapper userFavoriteMapper) {
        this.userFavoriteMapper = userFavoriteMapper;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public FavoriteToggleResp toggle(Long userId, Long therapistId) {
        UserFavorite existing = userFavoriteMapper.selectOne(new LambdaQueryWrapper<UserFavorite>()
                .eq(UserFavorite::getUserId, userId)
                .eq(UserFavorite::getTherapistId, therapistId)
                .last("LIMIT 1"));
        if (existing != null) {
            // 已收藏 → 取消收藏，物理删除（uk 保证唯一，无残留重复行）
            userFavoriteMapper.deleteById(existing.getId());
            return new FavoriteToggleResp(String.valueOf(therapistId), false);
        }
        // 未收藏 → 收藏，插入新行
        UserFavorite favorite = new UserFavorite();
        favorite.setUserId(userId);
        favorite.setTherapistId(therapistId);
        userFavoriteMapper.insert(favorite);
        return new FavoriteToggleResp(String.valueOf(therapistId), true);
    }

    @Override
    public List<UserFavoriteResp> list(Long userId) {
        List<UserFavorite> list = userFavoriteMapper.selectList(new LambdaQueryWrapper<UserFavorite>()
                .eq(UserFavorite::getUserId, userId)
                .orderByDesc(UserFavorite::getCreatedAt));
        return list.stream().map(this::toResp).toList();
    }

    private UserFavoriteResp toResp(UserFavorite f) {
        return new UserFavoriteResp(
                String.valueOf(f.getId()),
                String.valueOf(f.getTherapistId()),
                f.getCreatedAt()
        );
    }
}
