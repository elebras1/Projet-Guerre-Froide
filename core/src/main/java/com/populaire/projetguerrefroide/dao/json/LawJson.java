package com.populaire.projetguerrefroide.dao.json;

import com.dslplatform.json.CompiledJson;
import com.dslplatform.json.JsonAttribute;

import java.util.List;
import java.util.Map;

@CompiledJson(onUnknown = CompiledJson.Behavior.IGNORE)
public record LawJson(
    List<String> requirements,
    @JsonAttribute(name = "political_weight") Map<String, Double> politicalWeight,
    @JsonAttribute(name = "party_members") Boolean partyMembers,
    @JsonAttribute(mandatory = true) Map<String, Double> modifiers,
    Map<String, Double> overrides,
    @JsonAttribute(name = "interest_ideologies", mandatory = true) Map<String, Long> interestIdeologies) {
}
