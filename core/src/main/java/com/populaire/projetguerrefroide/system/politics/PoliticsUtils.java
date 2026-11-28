package com.populaire.projetguerrefroide.system.politics;

import com.populaire.projetguerrefroide.component.*;
import com.populaire.projetguerrefroide.simulation.EcsConstants;
import com.populaire.projetguerrefroide.system.population.PopulationMobilityUtils;
import com.populaire.projetguerrefroide.system.state.LawEffectUtils;
import io.github.elebras1.flecs.EntityView;
import io.github.elebras1.flecs.World;

import static com.populaire.projetguerrefroide.simulation.Constants.*;

public final class PoliticsUtils {

    private PoliticsUtils() {
    }

    public static boolean isPoliticsDay(World world, EcsConstants ecsConstants) {
        return PopulationMobilityUtils.isMobilityDay(world, ecsConstants);
    }

    public static boolean isFirstPoliticsDay(World world, EcsConstants ecsConstants) {
        return world.obtainEntityView(ecsConstants.economyCalendar()).<EconomyCalendarView>getView(EconomyCalendar.class).day() == DAYS_PER_MONTH - 1;
    }

    public static int today(World world, EcsConstants ecsConstants) {
        EconomyCalendarView calendar = world.obtainEntityView(ecsConstants.economyCalendar()).getView(EconomyCalendar.class);
        return calendar.startEpochDay() + calendar.day();
    }

    public static int addMonths(int day, int months) {
        return day + (int) Math.round(months * DAYS_PER_CALENDAR_MONTH);
    }

    public static long politicalPowerLaw(World world, CountryView country) {
        for (int l = 0; l < country.activeLawIdsLength(); l++) {
            long lawId = country.activeLawIds(l);
            if (lawId != 0 && world.obtainEntityView(lawId).<LawView>getView(Law.class).politicalPower()) {
                return lawId;
            }
        }
        return 0;
    }

    public static boolean compatible(World world, long governmentId, long[] lawIds) {
        GovernmentPolicyView government = world.obtainEntityView(governmentId).getView(GovernmentPolicy.class);
        for (int k = 0; k < government.supportedLawGroupIdsLength(); k++) {
            long groupId = government.supportedLawGroupIds(k);
            if (groupId == 0) {
                continue;
            }
            long activeLawId = lawIds[world.obtainEntityView(groupId).<LawGroupView>getView(LawGroup.class).index()];
            boolean allowed = false;
            for (int j = 0; j < government.supportedLawIdsLength(); j++) {
                if (government.supportedLawGroupIds(j) == groupId && government.supportedLawIds(j) == activeLawId) {
                    allowed = true;
                    break;
                }
            }
            if (!allowed) {
                return false;
            }
        }
        return true;
    }

    public static boolean allows(GovernmentPolicyView government, long lawGroupId, long lawId) {
        boolean constrained = false;
        for (int j = 0; j < government.supportedLawGroupIdsLength(); j++) {
            if (government.supportedLawGroupIds(j) == lawGroupId) {
                if (government.supportedLawIds(j) == lawId) {
                    return true;
                }
                constrained = true;
            }
        }
        return !constrained;
    }

    public static long compatibleGovernment(World world, EcsConstants ecsConstants, long currentGovernmentId, long rulingIdeologyId, long[] lawIds) {
        if (compatible(world, currentGovernmentId, lawIds)) {
            return currentGovernmentId;
        }
        long fallback = 0;
        for (int g = 0; g < ecsConstants.governmentCount(); g++) {
            long governmentId = ecsConstants.governmentIds()[g];
            if (!compatible(world, governmentId, lawIds)) {
                continue;
            }
            GovernmentPolicyView government = world.obtainEntityView(governmentId).getView(GovernmentPolicy.class);
            for (int i = 0; i < government.associatedIdeologieIdsLength(); i++) {
                if (government.associatedIdeologieIds(i) == rulingIdeologyId) {
                    return governmentId;
                }
            }
            if (fallback == 0) {
                fallback = governmentId;
            }
        }
        return fallback;
    }

    public static boolean technologiesAcquired(EntityView country, LawView law) {
        CountryTechnologyView technology = country.getView(CountryTechnology.class);
        for (int r = 0; r < law.requiredTechnologyIndexesLength(); r++) {
            int index = law.requiredTechnologyIndexes(r);
            if (index >= 0 && !technology.acquired(index)) {
                return false;
            }
        }
        return true;
    }

    public static boolean enactable(World world, EcsConstants ecsConstants, long countryId, long lawId, long[] lawIds) {
        EntityView country = world.obtainEntityView(countryId);
        LawView law = world.obtainEntityView(lawId).getView(Law.class);
        int groupIndex = world.obtainEntityView(law.lawGroupId()).<LawGroupView>getView(LawGroup.class).index();
        CountryView countryData = country.getView(Country.class);
        if (countryData.activeLawIds(groupIndex) == lawId || !technologiesAcquired(country, law)) {
            return false;
        }
        for (int l = 0; l < LAW_GROUP_COUNT; l++) {
            lawIds[l] = countryData.activeLawIds(l);
        }
        lawIds[groupIndex] = lawId;
        return compatibleGovernment(world, ecsConstants, countryData.governmentId(), countryData.ideologyId(), lawIds) != 0;
    }

    public static void enact(World world, EcsConstants ecsConstants, long countryId, long lawId, long[] lawIds) {
        EntityView countryEntity = world.obtainEntityView(countryId);
        CountryMutView country = countryEntity.getMutView(Country.class);
        LawView law = world.obtainEntityView(lawId).getView(Law.class);
        int groupIndex = world.obtainEntityView(law.lawGroupId()).<LawGroupView>getView(LawGroup.class).index();
        for (int l = 0; l < LAW_GROUP_COUNT; l++) {
            lawIds[l] = country.activeLawIds(l);
        }
        lawIds[groupIndex] = lawId;
        long previousGovernmentId = country.governmentId();
        long governmentId = compatibleGovernment(world, ecsConstants, previousGovernmentId, country.ideologyId(), lawIds);
        country.activeLawIds(groupIndex, lawId);
        CountryPoliticsMutView politics = world.obtainEntityView(countryId).getMutView(CountryPolitics.class);
        if (law.politicalPower()) {
            politics.politicalPowerLawId(lawId);
        }
        if (governmentId != previousGovernmentId) {
            country.governmentId(governmentId);
            EntityView government = world.obtainEntityView(governmentId);
            if (!government.has(ElectoralMechanism.class)) {
                politics.nextElectionDay(0);
            } else if (politics.nextElectionDay() == 0) {
                if (politics.electionTerm() == 0) {
                    politics.electionTerm(government.<ElectoralMechanismView>getView(ElectoralMechanism.class).duration());
                }
                politics.nextElectionDay(addMonths(today(world, ecsConstants), politics.electionTerm()));
            }
        }
        LawEffectUtils.recompute(world, ecsConstants, countryId);
    }
}
