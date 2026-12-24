package com.populaire.projetguerrefroide.dao.json;

import com.dslplatform.json.CompiledJson;
import com.dslplatform.json.JsonAttribute;

import java.util.List;
import java.util.Map;

@CompiledJson(onUnknown = CompiledJson.Behavior.IGNORE)
public record CountryHistoryJson(
    @JsonAttribute(mandatory = true) long capital,
    @JsonAttribute(mandatory = true) String government,
    @JsonAttribute(mandatory = true) String ideology,
    @JsonAttribute(name = "national_identity", mandatory = true) String nationalIdentity,
    @JsonAttribute(name = "national_attitude", mandatory = true) String nationalAttitude,
    @JsonAttribute(name = "head_of_state") String headOfState,
    @JsonAttribute(name = "head_of_government") String headOfGovernment,
    @JsonAttribute(mandatory = true) Map<String, String> laws,
    @JsonAttribute(name = "workforce_share") Double workforceShare,
    @JsonAttribute(name = "industrial_productivity") Double industrialProductivity,
    List<ArmyJson> armies,
    List<NavyJson> navies,
    @JsonAttribute(name = "air_wings") List<AirWingJson> airWings,
    Double literacy,
    List<String> technologies,
    @JsonAttribute(name = "rgo_modes") List<String> rgoModes,
    Map<String, Double> popularity,
    @JsonAttribute(name = "national_unity") Double nationalUnity,
    @JsonAttribute(name = "war_exhaustion") Double warExhaustion,
    @JsonAttribute(name = "next_election") String nextElection,
    @JsonAttribute(name = "election_term") Long electionTerm,
    @JsonAttribute(mandatory = true) double neutrality,
    @JsonAttribute(name = "set_country_flag", converter = JsonTreeConverter.class) Object countryFlags,
    @JsonAttribute(name = "add_country_modifier", converter = JsonTreeConverter.class) Object countryModifiers) {
}
