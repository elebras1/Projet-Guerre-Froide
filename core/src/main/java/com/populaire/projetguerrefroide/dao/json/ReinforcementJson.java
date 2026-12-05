package com.populaire.projetguerrefroide.dao.json;

import com.dslplatform.json.CompiledJson;
import com.dslplatform.json.JsonAttribute;

import java.util.List;

@CompiledJson(onUnknown = CompiledJson.Behavior.FAIL)
public record ReinforcementJson(
    List<ArmyJson> armies,
    List<NavyJson> navies,
    @JsonAttribute(name = "air_wings") List<AirWingJson> airWings) {
}
