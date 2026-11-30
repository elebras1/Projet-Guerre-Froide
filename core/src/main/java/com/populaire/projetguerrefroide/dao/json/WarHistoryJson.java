package com.populaire.projetguerrefroide.dao.json;

import com.dslplatform.json.CompiledJson;
import com.dslplatform.json.JsonAttribute;

import java.util.List;

@CompiledJson(onUnknown = CompiledJson.Behavior.IGNORE)
public record WarHistoryJson(
    @JsonAttribute(mandatory = true) String id,
    @JsonAttribute(name = "start_date", mandatory = true) String startDate,
    @JsonAttribute(mandatory = true) List<String> attackers,
    @JsonAttribute(mandatory = true) List<String> defenders) {
}
