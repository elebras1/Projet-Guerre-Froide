package com.populaire.projetguerrefroide.dao.json;

import com.dslplatform.json.CompiledJson;
import com.dslplatform.json.JsonAttribute;

@CompiledJson(onUnknown = CompiledJson.Behavior.IGNORE)
public record SeaZoneJson(
    @JsonAttribute(mandatory = true) double area,
    @JsonAttribute(mandatory = true) int[] provinces) {
}
