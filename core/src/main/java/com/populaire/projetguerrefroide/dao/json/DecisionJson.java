package com.populaire.projetguerrefroide.dao.json;

import com.dslplatform.json.CompiledJson;
import com.dslplatform.json.JsonAttribute;

@CompiledJson(onUnknown = CompiledJson.Behavior.FAIL)
public record DecisionJson(
    @JsonAttribute(mandatory = true) String category,
    @JsonAttribute(mandatory = true) String picture,
    @JsonAttribute(converter = JsonTreeConverter.class) Object potential,
    @JsonAttribute(converter = JsonTreeConverter.class) Object allow,
    @JsonAttribute(mandatory = true, converter = JsonTreeConverter.class) Object effect,
    @JsonAttribute(name = "ai_will_do", mandatory = true) EventWeightJson aiWillDo,
    EventWindowJson window) {
}
