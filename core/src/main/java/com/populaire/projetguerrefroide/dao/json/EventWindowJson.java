package com.populaire.projetguerrefroide.dao.json;

import com.dslplatform.json.CompiledJson;

@CompiledJson(onUnknown = CompiledJson.Behavior.FAIL)
public record EventWindowJson(String earliest, String latest) {
}
