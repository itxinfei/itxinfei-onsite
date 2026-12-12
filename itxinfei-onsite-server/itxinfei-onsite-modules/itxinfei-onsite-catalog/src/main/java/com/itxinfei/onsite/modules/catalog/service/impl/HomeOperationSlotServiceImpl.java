package com.itxinfei.onsite.modules.catalog.service.impl;

import java.time.Clock;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.List;

import org.springframework.stereotype.Service;

import com.itxinfei.onsite.infrastructure.config.ConfigService;
import com.itxinfei.onsite.modules.catalog.dto.HomeOperationSlotsResp;
import com.itxinfei.onsite.modules.catalog.dto.KingkongSlotResp;
import com.itxinfei.onsite.modules.catalog.dto.SceneSlotResp;
import com.itxinfei.onsite.modules.catalog.service.HomeOperationSlotService;

import tools.jackson.databind.JsonNode;

@Service
public class HomeOperationSlotServiceImpl implements HomeOperationSlotService {

    private static final String KINGKONG_KEY = "homepage.kingkong_slots";
    private static final String SCENE_KEY = "homepage.scene_operation_slots";
    private static final ZoneId SHANGHAI = ZoneId.of("Asia/Shanghai");
    private static final int KINGKONG_LIMIT = 6;
    private static final int SCENE_LIMIT = 3;

    private final ConfigService configService;
    private final Clock clock;

    public HomeOperationSlotServiceImpl(ConfigService configService) {
        this(configService, Clock.systemDefaultZone());
    }

    HomeOperationSlotServiceImpl(ConfigService configService, Clock clock) {
        this.configService = configService;
        this.clock = clock;
    }

    @Override
    public HomeOperationSlotsResp getPublicSlots() {
        return new HomeOperationSlotsResp(kingkongSlots(), sceneSlots());
    }

    private List<KingkongSlotResp> kingkongSlots() {
        JsonNode array = configService.getJson(KINGKONG_KEY, JsonNode.class, null);
        if (array == null || !array.isArray()) {
            return List.of();
        }
        List<KingkongSlotResp> slots = new ArrayList<>();
        for (JsonNode item : array) {
            if (slots.size() == KINGKONG_LIMIT) {
                break;
            }
            if (!enabled(item)) {
                continue;
            }
            Integer id = integer(item, "id");
            String icon = text(item, "icon", 8);
            String title = text(item, "title", 12);
            String route = text(item, "route", 255);
            if (id == null || icon == null || title == null || route == null) {
                continue;
            }
            slots.add(new KingkongSlotResp(id, icon, text(item, "badge", 2), title,
                    text(item, "subtitle", 16), route));
        }
        return List.copyOf(slots);
    }

    private List<SceneSlotResp> sceneSlots() {
        JsonNode array = configService.getJson(SCENE_KEY, JsonNode.class, null);
        if (array == null || !array.isArray()) {
            return List.of();
        }
        LocalDate today = LocalDate.now(clock.withZone(SHANGHAI));
        List<SceneSlotResp> slots = new ArrayList<>();
        for (JsonNode item : array) {
            if (slots.size() == SCENE_LIMIT) {
                break;
            }
            if (!enabled(item)) {
                continue;
            }
            String type = text(item, "type", 16);
            if (!"solar_term".equals(type) && !"audience".equals(type)) {
                continue;
            }
            LocalDate start = date(item, "start_date");
            LocalDate end = date(item, "end_date");
            if ((start == null && hasNonNullValue(item, "start_date"))
                    || (end == null && hasNonNullValue(item, "end_date"))
                    || (start != null && end != null && start.isAfter(end))
                    || (start != null && today.isBefore(start))
                    || (end != null && today.isAfter(end))) {
                continue;
            }
            Integer id = integer(item, "id");
            String label = text(item, "label", 10);
            String title = text(item, "title", 14);
            String cta = text(item, "cta", 4);
            String route = text(item, "route", 255);
            if (id == null || label == null || title == null || cta == null || route == null) {
                continue;
            }
            slots.add(new SceneSlotResp(id, type, label, title, cta, route));
        }
        return List.copyOf(slots);
    }

    private boolean enabled(JsonNode item) {
        return item != null && item.isObject() && item.path("enabled").asBoolean(false);
    }

    private Integer integer(JsonNode item, String field) {
        JsonNode value = item.path(field);
        return value.isIntegralNumber() && value.canConvertToInt() ? value.intValue() : null;
    }

    private String text(JsonNode item, String field, int maxLength) {
        JsonNode value = item.path(field);
        if (!value.isString() || value.stringValue().isBlank() || value.stringValue().length() > maxLength) {
            return null;
        }
        return value.stringValue();
    }

    private LocalDate date(JsonNode item, String field) {
        JsonNode value = item.path(field);
        if (value.isNull() || value.isMissingNode()) {
            return null;
        }
        if (!value.isString()) {
            return null;
        }
        try {
            return LocalDate.parse(value.stringValue());
        }
        catch (Exception ex) {
            return null;
        }
    }

    private boolean hasNonNullValue(JsonNode item, String field) {
        JsonNode value = item.path(field);
        return !value.isNull() && !value.isMissingNode();
    }
}
