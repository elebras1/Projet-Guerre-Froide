package com.populaire.projetguerrefroide.dao.json;

import com.dslplatform.json.CompiledJson;
import com.dslplatform.json.JsonAttribute;

import java.util.Map;

@CompiledJson(onUnknown = CompiledJson.Behavior.FAIL)
public record EventFileJson(
    @JsonAttribute(mandatory = true) Map<String, EventJson> events,
    @JsonAttribute(mandatory = true) Map<String, DecisionJson> decisions) {
}
