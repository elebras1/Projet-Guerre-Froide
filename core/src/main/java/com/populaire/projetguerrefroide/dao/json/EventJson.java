package com.populaire.projetguerrefroide.dao.json;

import com.dslplatform.json.CompiledJson;
import com.dslplatform.json.JsonAttribute;

import java.util.List;

@CompiledJson(onUnknown = CompiledJson.Behavior.FAIL)
public record EventJson(
    @JsonAttribute(mandatory = true) String title,
    @JsonAttribute(mandatory = true) String desc,
    @JsonAttribute(mandatory = true) String picture,
    @JsonAttribute(converter = JsonTreeConverter.class) Object trigger,
    @JsonAttribute(name = "mean_time_to_happen") EventMeanTimeJson meanTimeToHappen,
    EventWindowJson window,
    @JsonAttribute(name = "is_triggered_only") boolean triggeredOnly,
    boolean major,
    @JsonAttribute(name = "fire_only_once") boolean fireOnlyOnce,
    @JsonAttribute(converter = JsonTreeConverter.class) Object immediate,
    @JsonAttribute(mandatory = true) List<EventOptionJson> options) {
}
