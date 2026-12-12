/**
 * 作者：心飞为你飞
 * 主页：https://gitee.com/itxinfei
 * 仓库：https://gitee.com/itxinfei/onsite
 * 描述：C 端技师浏览单测（08 §2.3）。
 */
package com.itxinfei.onsite.modules.therapist.service.impl;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.math.BigDecimal;
import java.util.List;

import org.apache.ibatis.builder.MapperBuilderAssistant;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import com.baomidou.mybatisplus.core.MybatisConfiguration;
import com.baomidou.mybatisplus.core.metadata.TableInfoHelper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.itxinfei.onsite.common.error.BusinessException;
import com.itxinfei.onsite.common.web.PageResult;
import com.itxinfei.onsite.modules.catalog.api.CatalogApi;
import com.itxinfei.onsite.modules.therapist.api.NearbyTherapistDTO;
import com.itxinfei.onsite.modules.therapist.api.TherapistApi;
import com.itxinfei.onsite.modules.therapist.dto.ScheduleDayResp;
import com.itxinfei.onsite.modules.therapist.dto.TherapistDetailResp;
import com.itxinfei.onsite.modules.therapist.dto.TherapistListItemResp;
import com.itxinfei.onsite.modules.therapist.dto.TherapistServiceResp;
import com.itxinfei.onsite.modules.therapist.entity.Therapist;
import com.itxinfei.onsite.modules.therapist.entity.TherapistService;
import com.itxinfei.onsite.modules.therapist.error.TherapistErrorCode;
import com.itxinfei.onsite.modules.therapist.mapper.TherapistMapper;
import com.itxinfei.onsite.modules.therapist.mapper.TherapistServiceMapper;
import com.itxinfei.onsite.modules.therapist.service.TherapistScheduleService;
import com.itxinfei.onsite.modules.therapist.service.TherapistServiceBindService;
import com.itxinfei.onsite.modules.user.api.UserApi;

/**
 * C 端技师浏览单测（08 §2.3）。
 *
 * <p>覆盖：详情（不存在/非上岗 → 30005、收藏标记）、服务项目 isVisible 过滤、
 * 排班委托、列表 DB 分页路径、列表 GEO 距离路径。
 *
 * @author itxinfei-onsite
 * @since 1.0.0
 */
class TherapistBrowseServiceImplTest {

    private static final Long THERAPIST_A = 300L;
    private static final Long USER_A = 100L;

    private TherapistMapper therapistMapper;
    private TherapistServiceMapper therapistServiceMapper;
    private TherapistApi therapistApi;
    private TherapistServiceBindService bindService;
    private TherapistScheduleService scheduleService;
    private CatalogApi catalogApi;
    private UserApi userApi;
    private TherapistBrowseServiceImpl service;

    @BeforeEach
    void setUp() {
        therapistMapper = mock(TherapistMapper.class);
        therapistServiceMapper = mock(TherapistServiceMapper.class);
        therapistApi = mock(TherapistApi.class);
        bindService = mock(TherapistServiceBindService.class);
        scheduleService = mock(TherapistScheduleService.class);
        catalogApi = mock(CatalogApi.class);
        userApi = mock(UserApi.class);
        service = new TherapistBrowseServiceImpl(therapistMapper, therapistServiceMapper,
                therapistApi, bindService, scheduleService, catalogApi, userApi);
    }

    @BeforeAll
    static void initTableInfo() {
        MapperBuilderAssistant assistant = new MapperBuilderAssistant(new MybatisConfiguration(), "");
        TableInfoHelper.initTableInfo(assistant, Therapist.class);
        TableInfoHelper.initTableInfo(assistant, TherapistService.class);
    }

    private Therapist onDutyTherapist() {
        Therapist t = new Therapist();
        t.setId(THERAPIST_A);
        t.setName("王师傅");
        t.setAvatar("https://cdn/avatar.jpg");
        t.setGender(1);
        t.setBirthYear(1990);
        t.setIntro("资深推拿师");
        t.setSkill("推拿,足疗,拔罐");
        t.setWorkYears(8);
        t.setLevel(2);
        t.setGradeScore(new BigDecimal("4.80"));
        t.setRatingCount(120);
        t.setTotalOrders(350);
        t.setMonthOrders(40);
        t.setStatus(1);
        t.setOnlineStatus(1);
        t.setAuthFace(1);
        t.setAuthHealth(1);
        t.setAuthSkill(0);
        t.setCityId(1);
        return t;
    }

    // --- detail ---

    @Test
    void detailReturnsOnDutyTherapistNotFavorite() {
        when(therapistMapper.selectById(THERAPIST_A)).thenReturn(onDutyTherapist());

        TherapistDetailResp resp = service.detail(THERAPIST_A, null);

        assertThat(resp.id()).isEqualTo("300");
        assertThat(resp.name()).isEqualTo("王师傅");
        assertThat(resp.tags()).containsExactly("推拿", "足疗", "拔罐");
        assertThat(resp.rating()).isEqualByComparingTo("4.80");
        assertThat(resp.authFace()).isTrue();
        assertThat(resp.authHealth()).isTrue();
        assertThat(resp.authSkill()).isFalse();
        assertThat(resp.isFavorite()).isFalse();
    }

    @Test
    void detailMarksFavoriteForLoggedInUser() {
        when(therapistMapper.selectById(THERAPIST_A)).thenReturn(onDutyTherapist());
        when(userApi.listFavoriteTherapistIds(USER_A)).thenReturn(List.of(THERAPIST_A));

        TherapistDetailResp resp = service.detail(THERAPIST_A, USER_A);

        assertThat(resp.isFavorite()).isTrue();
    }

    @Test
    void detailRejectsMissingTherapist() {
        when(therapistMapper.selectById(THERAPIST_A)).thenReturn(null);

        assertThatThrownBy(() -> service.detail(THERAPIST_A, null))
                .isInstanceOf(BusinessException.class)
                .satisfies(ex -> assertThat(((BusinessException) ex).getErrorCode())
                        .isEqualTo(TherapistErrorCode.NOT_FOUND));
    }

    @Test
    void detailRejectsOfflineTherapist() {
        Therapist t = onDutyTherapist();
        t.setStatus(3);
        when(therapistMapper.selectById(THERAPIST_A)).thenReturn(t);

        assertThatThrownBy(() -> service.detail(THERAPIST_A, null))
                .isInstanceOf(BusinessException.class)
                .satisfies(ex -> assertThat(((BusinessException) ex).getErrorCode())
                        .isEqualTo(TherapistErrorCode.NOT_FOUND));
    }

    // --- listServices ---

    @Test
    void listServicesFiltersInvisibleBindings() {
        when(bindService.listBound(THERAPIST_A)).thenReturn(List.of(
                new TherapistServiceResp(1001L, "推拿", "19900", null, "19900", 60, 1),
                new TherapistServiceResp(1002L, "足疗", "15900", null, "15900", 45, 0)));

        List<TherapistServiceResp> resp = service.listServices(THERAPIST_A);

        assertThat(resp).hasSize(1);
        assertThat(resp.get(0).serviceId()).isEqualTo(1001L);
    }

    // --- listSchedule ---

    @Test
    void listScheduleDelegatesToScheduleService() {
        ScheduleDayResp expected = new ScheduleDayResp("2099-12-31", List.of());
        when(scheduleService.getSchedules(THERAPIST_A, "2099-12-31")).thenReturn(expected);

        ScheduleDayResp resp = service.listSchedule(THERAPIST_A, "2099-12-31");

        assertThat(resp).isEqualTo(expected);
        verify(scheduleService).getSchedules(THERAPIST_A, "2099-12-31");
    }

    // --- list（DB 分页路径）---

    @Test
    void listReturnsPageViaDbPath() {
        Page<Therapist> page = new Page<>(1, 10);
        page.setRecords(List.of(onDutyTherapist()));
        page.setTotal(1);
        when(therapistMapper.selectPage(any(Page.class), any())).thenReturn(page);
        when(therapistServiceMapper.selectList(any())).thenReturn(List.of());
        when(userApi.listFavoriteTherapistIds(USER_A)).thenReturn(List.of());

        PageResult<TherapistListItemResp> result = service.list(
                1, null, null, null, null, "rating", 1, 10, USER_A);

        assertThat(result.getTotal()).isEqualTo(1);
        assertThat(result.getList()).hasSize(1);
        TherapistListItemResp card = result.getList().get(0);
        assertThat(card.id()).isEqualTo("300");
        assertThat(card.name()).isEqualTo("王师傅");
        assertThat(card.distance()).isNull();
        assertThat(card.isFavorite()).isFalse();
    }

    // --- list（GEO 距离路径）---

    @Test
    void listByGeoReturnsDistanceSortedPage() {
        BigDecimal lng = new BigDecimal("116.40");
        BigDecimal lat = new BigDecimal("39.90");
        when(therapistApi.searchNearby(lng, lat, 50.0)).thenReturn(List.of(
                new NearbyTherapistDTO(THERAPIST_A, "王师傅",
                        new BigDecimal("2.50"), 1, 2)));
        when(therapistMapper.selectBatchIds(anyList()))
                .thenReturn(List.of(onDutyTherapist()));
        when(therapistServiceMapper.selectList(any())).thenReturn(List.of());
        when(userApi.listFavoriteTherapistIds(USER_A)).thenReturn(List.of());

        PageResult<TherapistListItemResp> result = service.list(
                null, lat, lng, null, null, "distance", 1, 10, USER_A);

        assertThat(result.getTotal()).isEqualTo(1);
        TherapistListItemResp card = result.getList().get(0);
        assertThat(card.distance()).isEqualByComparingTo("2.50");
    }

    @Test
    void listByGeoFiltersOfflineTherapist() {
        BigDecimal lng = new BigDecimal("116.40");
        BigDecimal lat = new BigDecimal("39.90");
        Therapist offline = onDutyTherapist();
        offline.setStatus(3);
        when(therapistApi.searchNearby(lng, lat, 50.0)).thenReturn(List.of(
                new NearbyTherapistDTO(THERAPIST_A, "王师傅",
                        new BigDecimal("2.50"), 1, 2)));
        when(therapistMapper.selectBatchIds(anyList()))
                .thenReturn(List.of(offline));

        PageResult<TherapistListItemResp> result = service.list(
                null, lat, lng, null, null, "distance", 1, 10, null);

        assertThat(result.getTotal()).isEqualTo(0);
        assertThat(result.getList()).isEmpty();
    }
}