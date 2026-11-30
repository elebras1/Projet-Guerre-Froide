package com.populaire.projetguerrefroide.dao.json;

import com.dslplatform.json.CompiledJson;
import com.dslplatform.json.JsonAttribute;

@CompiledJson(onUnknown = CompiledJson.Behavior.IGNORE)
public record TerrainModifierJson(
    @JsonAttribute(mandatory = true) double attack,
    @JsonAttribute(mandatory = true) double defence,
    @JsonAttribute(mandatory = true) double movement,
    @JsonAttribute(mandatory = true) double attrition) {
}
