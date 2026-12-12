package com.itxinfei.onsite.modules.catalog.service.impl;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.ArgumentMatchers.isNull;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import com.itxinfei.onsite.infrastructure.config.ConfigService;
import com.itxinfei.onsite.modules.catalog.dto.HomeOperationSlotsResp;

import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;

class HomeOperationSlotServiceImplTest {

    private static final String KINGKONG_KEY = "homepage.kingkong_slots";
    private static final String SCENE_KEY = "homepage.scene_operation_slots";

    private final ObjectMapper objectMapper = new ObjectMapper();
    private ConfigService configService;
    private HomeOperationSlotServiceImpl service;

    @BeforeEach
    void setUp() {
        configService = mock(ConfigService.class);
        service = new HomeOperationSlotServiceImpl(configService,
                Clock.fixed(Instant.parse("2026-11-29T02:00:00Z"), ZoneOffset.UTC));
    }

    @Test
    void returnsEnabledKingkongSlotsAndSkipsInvalidItems() throws Exception {
        JsonNode config = objectMapper.readTree("""
                [
                  {"id":1,"icon":"肩颈","badge":"热","title":"肩颈推拿","subtitle":"30分钟解乏","route":"/pages/therapist/list?tag=shoulder","enabled":true},
                  {"id":6,"icon":"卡券","title":"我的卡券","route":"/pages/coupon/list","enabled":false},
                  {"id":7,"title":"缺少图标","route":"/pages/therapist/list","enabled":true}
                ]
                """);
        when(configService.getJson(eq(KINGKONG_KEY), eq(JsonNode.class), isNull())).thenReturn(config);

        HomeOperationSlotsResp result = service.getPublicSlots();

        assertThat(result.kingkongSlots()).hasSize(1);
        assertThat(result.kingkongSlots().getFirst().id()).isEqualTo(1);
        assertThat(result.kingkongSlots().getFirst().route()).endsWith("tag=shoulder");
        assertThat(result.sceneSlots()).isEmpty();
    }

    @Test
    void filtersSceneTypesAndDatesInclusively() throws Exception {
        JsonNode config = objectMapper.readTree("""
                [
                  {"id":1,"type":"solar_term","label":"节气","title":"已过期","cta":"预约","route":"/a","start_date":"2026-11-01","end_date":"2026-11-28","enabled":true},
                  {"id":2,"type":"audience","label":"常驻","title":"长期有效","cta":"预约","route":"/b","start_date":null,"end_date":null,"enabled":true},
                  {"id":3,"type":"solar_term","label":"当天","title":"起止同日","cta":"预约","route":"/c","start_date":"2026-11-29","end_date":"2026-11-29","enabled":true},
                  {"id":4,"type":"hot_event","label":"活动","title":"M2","cta":"预约","route":"/d","enabled":true},
                  {"id":5,"type":"audience","label":"未来","title":"未开始","cta":"预约","route":"/e","start_date":"2026-11-30","enabled":true},
                  {"id":6,"type":"audience","label":"反向","title":"日期反向","cta":"预约","route":"/f","start_date":"2026-12-01","end_date":"2026-11-01","enabled":true},
                  {"id":7,"type":"audience","label":"非法","title":"日期非法","cta":"预约","route":"/g","start_date":"not-a-date","enabled":true}
                ]
                """);
        when(configService.getJson(eq(SCENE_KEY), eq(JsonNode.class), isNull())).thenReturn(config);

        assertThat(service.getPublicSlots().sceneSlots())
                .extracting(item -> item.id())
                .containsExactly(2, 3);
    }

    @Test
    void capsEachGroupIndependently() throws Exception {
        JsonNode kingkong = objectMapper.readTree("""
                [
                  {"id":1,"icon":"肩颈","title":"入口1","route":"/a","enabled":true},
                  {"id":2,"icon":"全身","title":"入口2","route":"/b","enabled":true},
                  {"id":3,"icon":"足疗","title":"入口3","route":"/c","enabled":true},
                  {"id":4,"icon":"腰部","title":"入口4","route":"/d","enabled":true},
                  {"id":5,"icon":"特色","title":"入口5","route":"/e","enabled":true},
                  {"id":6,"icon":"其他","title":"入口6","route":"/f","enabled":true},
                  {"id":7,"icon":"其他","title":"入口7","route":"/g","enabled":true}
                ]
                """);
        JsonNode scenes = objectMapper.readTree("""
                [
                  {"id":1,"type":"audience","label":"人群1","title":"场景1","cta":"预约","route":"/a","enabled":true},
                  {"id":2,"type":"audience","label":"人群2","title":"场景2","cta":"预约","route":"/b","enabled":true},
                  {"id":3,"type":"audience","label":"人群3","title":"场景3","cta":"预约","route":"/c","enabled":true},
                  {"id":4,"type":"audience","label":"人群4","title":"场景4","cta":"预约","route":"/d","enabled":true}
                ]
                """);
        when(configService.getJson(eq(KINGKONG_KEY), eq(JsonNode.class), isNull())).thenReturn(kingkong);
        when(configService.getJson(eq(SCENE_KEY), eq(JsonNode.class), isNull())).thenReturn(scenes);

        HomeOperationSlotsResp result = service.getPublicSlots();

        assertThat(result.kingkongSlots()).hasSize(6).extracting(item -> item.id()).endsWith(6);
        assertThat(result.sceneSlots()).hasSize(3).extracting(item -> item.id()).endsWith(3);
    }

    @Test
    void missingOrNonArrayConfigReturnsEmptyGroups() throws Exception {
        when(configService.getJson(eq(KINGKONG_KEY), eq(JsonNode.class), isNull())).thenReturn(null);
        when(configService.getJson(eq(SCENE_KEY), eq(JsonNode.class), isNull()))
                .thenReturn(objectMapper.readTree("{}"));

        HomeOperationSlotsResp result = service.getPublicSlots();

        assertThat(result.kingkongSlots()).isEmpty();
        assertThat(result.sceneSlots()).isEmpty();
    }

    @Test
    void invalidGroupDoesNotDiscardOtherGroup() throws Exception {
        when(configService.getJson(eq(KINGKONG_KEY), eq(JsonNode.class), isNull()))
                .thenReturn(objectMapper.readTree("[1,null,{\"enabled\":\"yes\"}]"));
        when(configService.getJson(eq(SCENE_KEY), eq(JsonNode.class), isNull()))
                .thenReturn(objectMapper.readTree("""
                        [{"id":2,"type":"audience","label":"常驻","title":"场景有效","cta":"预约","route":"/b","enabled":true}]
                        """));

        assertThat(service.getPublicSlots().kingkongSlots()).isEmpty();
        assertThat(service.getPublicSlots().sceneSlots()).hasSize(1);
    }
}
