package com.populaire.projetguerrefroide.dao.json;

import com.dslplatform.json.CompiledJson;
import com.dslplatform.json.JsonAttribute;

@CompiledJson(onUnknown = CompiledJson.Behavior.FAIL)
public record EventFactorJson(@JsonAttribute(mandatory = true) double factor, @JsonAttribute(converter = JsonTreeConverter.class) Object condition) {
}
