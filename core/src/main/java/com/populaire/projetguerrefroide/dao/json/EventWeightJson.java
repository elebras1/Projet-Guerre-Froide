package com.populaire.projetguerrefroide.dao.json;

import com.dslplatform.json.CompiledJson;
import com.dslplatform.json.JsonAttribute;

import java.util.List;

@CompiledJson(onUnknown = CompiledJson.Behavior.FAIL)
public record EventWeightJson(@JsonAttribute(mandatory = true) double factor, List<EventFactorJson> modifiers) {
}
