package com.populaire.projetguerrefroide.dao.json;

import com.dslplatform.json.CompiledJson;
import com.dslplatform.json.JsonAttribute;

import java.util.Map;

@CompiledJson(onUnknown = CompiledJson.Behavior.IGNORE)
public record SeaZonesJson(
    @JsonAttribute(mandatory = true) Map<String, SeaZoneJson> zones,
    @JsonAttribute(mandatory = true) int[] canals) {
}
