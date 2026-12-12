/**
 * 作者：心飞为你飞
 * 主页：https://gitee.com/itxinfei
 * 仓库：https://gitee.com/itxinfei/onsite
 * 描述：站内通知服务单测（08 §2.9 G14 五类口径：未读分组计数/全部已读）。
 */
package com.itxinfei.onsite.modules.user.service.impl;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.List;

import com.baomidou.mybatisplus.core.MybatisConfiguration;
import com.baomidou.mybatisplus.core.conditions.Wrapper;
import com.baomidou.mybatisplus.core.metadata.TableInfoHelper;
import com.itxinfei.onsite.modules.user.dto.NotificationUnreadCountResp;
import com.itxinfei.onsite.modules.user.entity.Notification;
import com.itxinfei.onsite.modules.user.mapper.NotificationMapper;
import org.apache.ibatis.builder.MapperBuilderAssistant;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

/**
 * 站内通知服务单测（08 §2.9 G14 五类口径：未读分组计数/全部已读）。
 *
 * @author itxinfei-onsite
 * @since 1.0.0
 */
class NotificationServiceImplTest {

    private NotificationMapper mapper;
    private NotificationServiceImpl service;

    /**
     * MP Lambda 缓存初始化：纯单测不启动 Spring/MP 环境，LambdaQueryWrapper 取列名需实体 TableInfo。
     */
    @BeforeAll
    static void initTableInfo() {
        MapperBuilderAssistant assistant = new MapperBuilderAssistant(new MybatisConfiguration(), "");
        TableInfoHelper.initTableInfo(assistant, Notification.class);
    }

    @BeforeEach
    void setUp() {
        mapper = mock(NotificationMapper.class);
        service = new NotificationServiceImpl(mapper);
    }

    private Notification unread(int type) {
        Notification n = new Notification();
        n.setType(type);
        n.setIsRead(0);
        return n;
    }

    @Test
    void unreadCountGroupsByTypeAndFillsMissingTypes() {
        // 五类中仅 1(售后)×2、4(工单)×1 有未读；2/3/5 补 0
        when(mapper.selectList(any())).thenReturn(List.of(unread(1), unread(1), unread(4)));

        NotificationUnreadCountResp resp = service.unreadCount(1L);

        assertThat(resp.total()).isEqualTo(3);
        assertThat(resp.unreadByType()).containsEntry("1", 2L).containsEntry("2", 0L)
                .containsEntry("3", 0L).containsEntry("4", 1L).containsEntry("5", 0L);
        assertThat(resp.unreadByType()).hasSize(5);
    }

    @Test
    void unreadCountEmptyReturnsAllZero() {
        when(mapper.selectList(any())).thenReturn(List.of());
        NotificationUnreadCountResp resp = service.unreadCount(1L);
        assertThat(resp.total()).isEqualTo(0);
        assertThat(resp.unreadByType()).hasSize(5).allSatisfy((k, v) -> assertThat(v).isEqualTo(0));
    }

    @Test
    @SuppressWarnings("unchecked")
    void readAllUpdatesOnlyUnreadOfCurrentUser() {
        when(mapper.update(any(), any(Wrapper.class))).thenReturn(2);

        service.readAll(1L);

        ArgumentCaptor<Wrapper<Notification>> captor = ArgumentCaptor.forClass(Wrapper.class);
        verify(mapper).update(org.mockito.ArgumentMatchers.isNull(), captor.capture());
        // 范围条件以 SQL 片段呈现：recipient_type/recipient_id/is_read 三条件必须齐备
        String sql = captor.getValue().getSqlSegment();
        assertThat(sql).contains("recipient_type").contains("recipient_id").contains("is_read");
    }
}
