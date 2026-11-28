package com.populaire.projetguerrefroide.dao.json;

import com.dslplatform.json.CompiledJson;
import com.dslplatform.json.JsonAttribute;

@CompiledJson(onUnknown = CompiledJson.Behavior.FAIL)
public record EventOptionJson(
    @JsonAttribute(mandatory = true) String name,
    @JsonAttribute(converter = JsonTreeConverter.class) Object effects,
    @JsonAttribute(name = "ai_chance") EventWeightJson aiChance,
    boolean historical) {
}
