package com.populaire.projetguerrefroide.dao.json;

import com.dslplatform.json.CompiledJson;
import com.dslplatform.json.JsonAttribute;

@CompiledJson(onUnknown = CompiledJson.Behavior.IGNORE)
public record StraitJson(
    @JsonAttribute(mandatory = true) int from,
    @JsonAttribute(mandatory = true) int to,
    @JsonAttribute(mandatory = true) int through) {
}
