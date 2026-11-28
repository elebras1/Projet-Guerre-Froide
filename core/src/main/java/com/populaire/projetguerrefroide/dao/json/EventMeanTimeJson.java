package com.populaire.projetguerrefroide.dao.json;

import com.dslplatform.json.CompiledJson;

import java.util.List;

@CompiledJson(onUnknown = CompiledJson.Behavior.FAIL)
public record EventMeanTimeJson(Integer days, Integer months, List<EventFactorJson> modifiers) {
}
