/**
 * 作者：心飞为你飞
 * 主页：https://gitee.com/itxinfei
 * 仓库：https://gitee.com/itxinfei/onsite
 * 描述：运营端用户管理服务单测（08 §5.3：列表脱敏/画像/冻结解冻/异常场景）。
 */
package com.itxinfei.onsite.modules.user.service.impl;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.List;

import org.apache.ibatis.builder.MapperBuilderAssistant;
import com.baomidou.mybatisplus.core.MybatisConfiguration;
import com.baomidou.mybatisplus.core.conditions.Wrapper;
import com.baomidou.mybatisplus.core.metadata.TableInfoHelper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

import com.itxinfei.onsite.common.error.ParamException;
import com.itxinfei.onsite.common.web.PageResult;
import com.itxinfei.onsite.modules.user.dto.AdminUserDetailResp;
import com.itxinfei.onsite.modules.user.dto.AdminUserListResp;
import com.itxinfei.onsite.modules.user.entity.User;
import com.itxinfei.onsite.modules.user.mapper.UserMapper;

/**
 * 运营端用户管理服务单测（08 §5.3）。
 *
 * <p>覆盖：列表 PII 脱敏 + 分页、画像实名/核身判定、冻结/解冻、用户不存在、状态非法。
 *
 * @author itxinfei-onsite
 * @since 1.0.0
 */
class AdminUserServiceImplTest {

    private UserMapper userMapper;
    private AdminUserServiceImpl service;

    @BeforeEach
    void setUp() {
        userMapper = mock(UserMapper.class);
        service = new AdminUserServiceImpl(userMapper);
    }

    /** MP Lambda 缓存初始化：LambdaQueryWrapper 取列名需实体 TableInfo。 */
    @BeforeAll
    static void initTableInfo() {
        MapperBuilderAssistant assistant = new MapperBuilderAssistant(new MybatisConfiguration(), "");
        TableInfoHelper.initTableInfo(assistant, User.class);
    }

    private User sampleUser() {
        User u = new User();
        u.setId(1001L);
        u.setMobile("13812345678");
        u.setNickname("张三");
        u.setRealName("张三");
        u.setIdCardNo("ENC");
        u.setGender(1);
        u.setFaceVerify(1);
        u.setStatus(1);
        u.setCancelStatus(0);
        u.setRegisterCityId(100);
        return u;
    }

    @Test
    void listMasksMobileAndReturnsPage() {
        Page<User> page = new Page<>(1, 20);
        page.setRecords(List.of(sampleUser()));
        page.setTotal(1);
        when(userMapper.selectPage(any(), any(Wrapper.class))).thenReturn(page);

        PageResult<AdminUserListResp> result = service.list(null, null, 1, 20);

        assertThat(result.getTotal()).isEqualTo(1);
        assertThat(result.getList()).hasSize(1);
        assertThat(result.getList().get(0).getMobile()).isEqualTo("138****5678");
        assertThat(result.getList().get(0).getId()).isEqualTo("1001");
    }

    @Test
    void detailMarksRealNameAndFaceVerify() {
        when(userMapper.selectById(1001L)).thenReturn(sampleUser());

        AdminUserDetailResp detail = service.detail(1001L);

        assertThat(detail.getRealNameVerified()).isEqualTo(1);
        assertThat(detail.getFaceVerify()).isEqualTo(1);
        assertThat(detail.getMobile()).isEqualTo("138****5678");
        assertThat(detail.getOrderCount()).isZero();
    }

    @Test
    void detailWithoutIdCardIsNotRealName() {
        User u = sampleUser();
        u.setIdCardNo(null);
        when(userMapper.selectById(1001L)).thenReturn(u);

        assertThat(service.detail(1001L).getRealNameVerified()).isZero();
    }

    @Test
    void detailThrowsWhenUserMissing() {
        when(userMapper.selectById(999L)).thenReturn(null);

        assertThatThrownBy(() -> service.detail(999L))
                .isInstanceOf(ParamException.class)
                .hasMessageContaining("用户不存在");
    }

    @Test
    void changeStatusFreezesUser() {
        when(userMapper.selectById(1001L)).thenReturn(sampleUser());

        service.changeStatus(1001L, 0);

        ArgumentCaptor<User> captor = ArgumentCaptor.forClass(User.class);
        verify(userMapper).updateById(captor.capture());
        assertThat(captor.getValue().getStatus()).isZero();
        assertThat(captor.getValue().getId()).isEqualTo(1001L);
    }

    @Test
    void changeStatusThrowsOnInvalidStatus() {
        assertThatThrownBy(() -> service.changeStatus(1001L, 9))
                .isInstanceOf(ParamException.class)
                .hasMessageContaining("状态非法");
    }

    @Test
    void changeStatusThrowsWhenUserMissing() {
        when(userMapper.selectById(999L)).thenReturn(null);

        assertThatThrownBy(() -> service.changeStatus(999L, 0))
                .isInstanceOf(ParamException.class)
                .hasMessageContaining("用户不存在");
    }
}
