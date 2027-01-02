package com.populaire.projetguerrefroide.system.military;

import io.github.elebras1.flecs.World;
import com.populaire.projetguerrefroide.component.*;
import com.populaire.projetguerrefroide.simulation.EcsConstants;

import static com.populaire.projetguerrefroide.simulation.Constants.DISUNITY_ORGANISATION_LOSS;
import static com.populaire.projetguerrefroide.simulation.Constants.EXHAUSTION_ORGANISATION_LOSS;
import static com.populaire.projetguerrefroide.simulation.Constants.EXPERIENCE_COMBAT_BONUS;
import static com.populaire.projetguerrefroide.simulation.Constants.INSTRUCTORS_PER_OFFICER;
import static com.populaire.projetguerrefroide.simulation.Constants.MAX_NATIONAL_UNITY;
import static com.populaire.projetguerrefroide.simulation.Constants.MAX_WAR_EXHAUSTION;
import static com.populaire.projetguerrefroide.simulation.Constants.MAX_TERRAINS;
import static com.populaire.projetguerrefroide.simulation.Constants.UNTRAINED_ORGANISATION_SHARE;

public class MilitaryUtils {

    public static long createFormation(World world, long countryId, long forceTypeTagId, long provinceId, long baseId, String nameId) {
        long formationId = world.entity();
        world.obtainEntityView(formationId).set(new Formation(countryId, forceTypeTagId, provinceId, baseId, nameId));
        world.obtainEntityView(formationId).set(new FormationStrength(0, 0f, 0f, 0f, 0f, 0f, 0, 0f, 0f, new float[MAX_TERRAINS]));
        return formationId;
    }

    public static long createUnit(World world, long formationId, long typeId, float strength, float organisation, float experience, String nameId) {
        long unitId = world.entity();
        world.obtainEntityView(unitId).set(new UnitInstance(formationId, typeId, strength, organisation, experience, nameId));
        return unitId;
    }

    public static long countryId(World world, UnitInstanceView unitInstance, AirWingView airWing) {
        if (airWing != null) {
            return airWing.countryId();
        }
        FormationView formation = world.obtainEntityView(unitInstance.formationId()).getView(Formation.class);
        return formation.countryId();
    }

    public static float baseCoverage(CountryMilitaryView countryMilitary, long forceTypeTagId, EcsConstants ecsConstants) {
        if (forceTypeTagId == ecsConstants.seaForceTag()) {
            return coverage(countryMilitary.navalCapacity(), countryMilitary.navalLoad());
        }
        if (forceTypeTagId == ecsConstants.airForceTag()) {
            return coverage(countryMilitary.airCapacity(), countryMilitary.airLoad());
        }
        return 1f;
    }

    public static float coverage(float capacity, float load) {
        return load > 0f ? Math.min(1f, capacity / load) : 1f;
    }

    public static float fillRatio(CountryMilitaryView countryMilitary) {
        float posts = -countryMilitary.academyPosts();
        float filled = -countryMilitary.academyFilled();
        for (int p = 0; p < countryMilitary.postsLength(); p++) {
            posts += countryMilitary.posts(p);
            filled += countryMilitary.filledPosts(p);
        }
        return posts > 0f ? Math.clamp(filled / posts, 0f, 1f) : 1f;
    }

    public static float trainingCoverage(CountryMilitaryView countryMilitary, int staffPopTypeIndex) {
        if (staffPopTypeIndex < 0) {
            return 1f;
        }
        float unitPosts = countryMilitary.posts(staffPopTypeIndex) - countryMilitary.academyPosts();
        if (unitPosts <= 0f) {
            return 1f;
        }
        return Math.min(1f, countryMilitary.instructors() / (unitPosts * INSTRUCTORS_PER_OFFICER));
    }

    public static float experienceFactor(float experience) {
        return 1f + EXPERIENCE_COMBAT_BONUS * experience;
    }

    public static float morale(float exhaustion, float nationalUnity) {
        return (1f - EXHAUSTION_ORGANISATION_LOSS * exhaustion / MAX_WAR_EXHAUSTION) * (1f - DISUNITY_ORGANISATION_LOSS * (1f - nationalUnity / MAX_NATIONAL_UNITY));
    }

    public static float trainedOrganisationShare(float trainingCoverage) {
        return UNTRAINED_ORGANISATION_SHARE + (1f - UNTRAINED_ORGANISATION_SHARE) * trainingCoverage;
    }
}
