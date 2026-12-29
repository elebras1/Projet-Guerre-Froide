package com.populaire.projetguerrefroide.loader;

import com.populaire.projetguerrefroide.component.*;
import com.populaire.projetguerrefroide.dao.json.*;
import com.populaire.projetguerrefroide.simulation.EcsConstants;
import com.populaire.projetguerrefroide.system.plan.PlanPriority;
import io.github.elebras1.flecs.EntityView;
import io.github.elebras1.flecs.World;
import java.time.LocalDate;
import java.util.Arrays;
import java.util.Map;

import static com.populaire.projetguerrefroide.simulation.Constants.*;

public final class CountryLoader {
    private final WorldLoadingContext context;
    private final World ecsWorld;
    private final EcsConstants ecsConstants;

    public CountryLoader(WorldLoadingContext context) {
        this.context = context;
        this.ecsWorld = context.ecsWorld();
        this.ecsConstants = context.ecsConstants();
    }

    public void loadCountries(Map<String, CountryJson> countries) {
        try {
            for (Map.Entry<String, CountryJson> countryEntry : countries.entrySet()) {
                this.loadCountry(countryEntry.getKey(), countryEntry.getValue());
            }
        } catch (Exception exception) {
            throw new RuntimeException(exception);
        }
    }

    private void loadCountry(String countryId, CountryJson countryJson) {
        try {

            int color = this.context.parseColor(countryJson.color());
            long countryEntityId = this.ecsWorld.entity(countryId);
            EntityView countryEntity = this.ecsWorld.obtainEntityView(countryEntityId);
            countryEntity.add(this.ecsConstants.countryTag());
            countryEntity.set(new Color(color));

            if (countryJson.ministers() != null) {
                for(var ministerEntry : countryJson.ministers().entrySet()) {
                    MinisterJson minister = ministerEntry.getValue();
                    int startDate = (int) LocalDate.parse(minister.startDate(), this.context.dateFormatter()).toEpochDay();
                    int deathDate = (int) LocalDate.parse(minister.deathDate(), this.context.dateFormatter()).toEpochDay();

                    long ideologyEntityId = this.ecsWorld.entity(minister.ideology());
                    long typeEntityId = this.ecsWorld.lookup(minister.type());
                    long ministerEntityId = this.ecsWorld.entity(ministerEntry.getKey());
                    EntityView ministerEntity = this.ecsWorld.obtainEntityView(ministerEntityId);
                    ministerEntity.set(new Minister(minister.name(), minister.picture(), (float) minister.loyalty(), startDate, deathDate, countryEntityId, ideologyEntityId, typeEntityId));
                }
            }
        } catch (Exception exception) {
            throw new RuntimeException(exception);
        }
    }

    private CountryPolitics politics(CountryHistoryJson countryHistory, long governmentId) {
        float[] startPopularity = new float[IDEOLOGY_COUNT];
        float total = 0f;
        for (var popularityEntry : countryHistory.popularity().entrySet()) {
            int index = this.ecsWorld.obtainEntityView(this.ecsWorld.lookup(popularityEntry.getKey())).<IdeologyView>getView(Ideology.class).index();
            startPopularity[index] = popularityEntry.getValue().floatValue();
            total += startPopularity[index];
        }
        for (int i = 0; i < IDEOLOGY_COUNT; i++) {
            startPopularity[i] = total > 0f ? startPopularity[i] / total : 0f;
        }
        float nationalUnity = countryHistory.nationalUnity() != null ? countryHistory.nationalUnity().floatValue() : MAX_NATIONAL_UNITY;
        int nextElectionDay = 0;
        int electionTerm = 0;
        EntityView government = this.ecsWorld.obtainEntityView(governmentId);
        if (government.has(ElectoralMechanism.class)) {
            electionTerm = countryHistory.electionTerm() != null ? countryHistory.electionTerm().intValue() : government.<ElectoralMechanismView>getView(ElectoralMechanism.class).duration();
            if (countryHistory.nextElection() != null) {
                nextElectionDay = (int) LocalDate.parse(countryHistory.nextElection(), this.context.dateFormatter()).toEpochDay();
            }
        }
        return new CountryPolitics(startPopularity, startPopularity.clone(), new float[IDEOLOGY_COUNT], new float[IDEOLOGY_COUNT], nationalUnity, 0f, 0f,
            0d, 0d, 0d, 0, 0, 0, 0f, 0, false, 0, 0f, 0, nextElectionDay, electionTerm, 0);
    }

    public void loadRelations(RelationsJson relations) {
        try {
            for(RelationJson relation : relations.relation()) {
                EntityView country1 = this.ecsWorld.obtainEntityView(this.ecsWorld.lookup(relation.country1()));
                EntityView country2 = this.ecsWorld.obtainEntityView(this.ecsWorld.lookup(relation.country2()));
                int value = (int) relation.value();
                country1.set(new DiplomaticRelation(value), country2.id());
                country2.set(new DiplomaticRelation(value), country1.id());
            }
        } catch (Exception exception) {
            throw new RuntimeException(exception);
        }
    }

    public void loadAlliances(AlliancesJson alliances) {
        try {
            for(AllianceJson alliance : alliances.alliances()) {
                EntityView country1 = this.ecsWorld.obtainEntityView(this.ecsWorld.entity(alliance.country1()));
                EntityView country2 = this.ecsWorld.obtainEntityView(this.ecsWorld.entity(alliance.country2()));
                country1.add(this.ecsConstants.getAllianceRelation(alliance.type(), true), country2.id());
                country2.add(this.ecsConstants.getAllianceRelation(alliance.type(), false), country1.id());
            }
        } catch (Exception exception) {
            throw new RuntimeException(exception);
        }
    }

    public void loadNonRecognitions(NonRecognitionsJson nonRecognitions) {
        try {
            for (NonRecognitionJson nonRecognition : nonRecognitions.nonRecognition()) {
                long otherId = this.ecsWorld.entity(nonRecognition.country2());
                this.ecsWorld.obtainEntity(this.ecsWorld.entity(nonRecognition.country1())).add(this.ecsConstants.doesNotRecognise(), otherId);
            }
        } catch (Exception exception) {
            throw new RuntimeException(exception);
        }
    }

    public void loadCountriesHistory(Map<String, CountryHistoryJson> countriesHistory) {
        try {
            for (Map.Entry<String, CountryHistoryJson> countryHistory : countriesHistory.entrySet()) {
                this.loadCountryHistory(countryHistory.getKey(), countryHistory.getValue());
            }
        } catch (Exception exception) {
            throw new RuntimeException(exception);
        }
    }

    private void loadCountryHistory(String countryNameId, CountryHistoryJson countryHistory) {
        try {
            EntityView country = this.ecsWorld.obtainEntityView(this.ecsWorld.lookup(countryNameId));

            long capitalId = this.ecsWorld.lookup(String.valueOf(countryHistory.capital()));
            long governmentId = this.ecsWorld.lookup(countryHistory.government());
            long ideologyId = this.ecsWorld.lookup(countryHistory.ideology());
            long identityId = this.ecsWorld.lookup(countryHistory.nationalIdentity());
            long attitudeId = this.ecsWorld.lookup(countryHistory.nationalAttitude());
            long ministerHeadOfStateEntityId = 0;
            long ministerHeadOfGovernmentEntityId = 0;
            if(countryHistory.headOfState() != null && countryHistory.headOfGovernment() != null) {
                ministerHeadOfStateEntityId = this.ecsWorld.lookup(countryHistory.headOfState());
                ministerHeadOfGovernmentEntityId = this.ecsWorld.lookup(countryHistory.headOfGovernment());
                ideologyId = this.ecsWorld.obtainEntityView(ministerHeadOfGovernmentEntityId).<MinisterView>getView(Minister.class).ideologyId();
            }

            long[] lawIds = new long[LAW_GROUP_COUNT];
            for(var lawEntry : countryHistory.laws().entrySet()) {
                long lawGroupId = this.ecsWorld.lookup(lawEntry.getKey());
                int lawGroupIndex = this.context.getLawGroupIndex(lawGroupId);
                lawIds[lawGroupIndex] = this.ecsWorld.lookup(lawEntry.getValue());
            }
            country.set(new Country(capitalId, governmentId, ideologyId, identityId, attitudeId, ministerHeadOfStateEntityId, ministerHeadOfGovernmentEntityId, lawIds));
            boolean[] acquiredTechnologies = new boolean[MAX_TECHNOLOGIES];
            if (countryHistory.technologies() != null) {
                for (String technologyId : countryHistory.technologies()) {
                    long technologyEntityId = this.ecsWorld.lookup(technologyId);
                    TechnologyView technology = this.ecsWorld.obtainEntityView(technologyEntityId).getView(Technology.class);
                    acquiredTechnologies[technology.index()] = true;
                }
            }
            int[] currentTechnologyIndexes = new int[TECHNOLOGY_TREE_COUNT];
            Arrays.fill(currentTechnologyIndexes, -1);
            country.set(new CountryTechnology(acquiredTechnologies, currentTechnologyIndexes, new float[MAX_TECHNOLOGIES]));
            float literacy = countryHistory.literacy() != null ? countryHistory.literacy().floatValue() : 0f;
            country.set(new CountryDevelopment(literacy, 0f, 0f, 0f, 0f, 1f));
            boolean[] rgoModes = new boolean[MAX_RGO_MODES];
            if (countryHistory.rgoModes() != null) {
                for (String modeName : countryHistory.rgoModes()) {
                    long modeId = this.ecsWorld.lookup("rgo_mode_" + modeName);
                    if (modeId != 0) {
                        rgoModes[this.ecsWorld.obtainEntityView(modeId).<RgoModeView>getView(RgoMode.class).index()] = true;
                    }
                }
            }
            country.set(new CountryProductionTechnology(new float[GOOD_COUNT], new float[MAX_ECONOMY_BUILDING_TYPES], new boolean[MAX_ECONOMY_BUILDING_TYPES], new boolean[MAX_ECONOMY_BUILDING_TYPES], new int[GOOD_COUNT], rgoModes));
            float industrialProductivity = countryHistory.industrialProductivity() != null ? countryHistory.industrialProductivity().floatValue() : 1f;
            country.set(new CountryPlan(PlanPriority.BALANCED.ordinal(), 0, 0, 0d, 0d, 1f, 1f, 0f));
            country.set(new CountryOwnership(0L));
            country.set(new CountryModernization(industrialProductivity, 0f, 0f, 1f, 0d, 0d, 0d, 0d));
            country.set(new CountryMarket(new float[GOOD_COUNT], new float[GOOD_COUNT], new float[GOOD_COUNT], new float[GOOD_COUNT], new double[GOOD_COUNT], new float[GOOD_COUNT], new float[GOOD_COUNT], new float[POP_TYPE_COUNT], new float[POP_TYPE_COUNT], new float[POP_TYPE_COUNT], new float[POP_TYPE_COUNT], new float[POP_TYPE_COUNT], new float[POP_TYPE_COUNT], new float[POP_TYPE_COUNT], new float[POP_TYPE_COUNT], new float[POP_TYPE_COUNT], new float[POP_TYPE_COUNT], new float[POP_TYPE_COUNT], new float[POP_TYPE_COUNT], new float[POP_TYPE_COUNT], new double[POP_TYPE_COUNT], new double[POP_TYPE_COUNT], new double[POP_TYPE_COUNT], new float[GOOD_COUNT], new float[GOOD_COUNT], new float[GOOD_COUNT], new float[GOOD_COUNT], new float[GOOD_COUNT], new float[GOOD_COUNT], 0d, 0f, new double[GOOD_COUNT], 0f, 0f, 0d, 0d, 0d, new float[GOOD_COUNT], new float[GOOD_COUNT], new float[GOOD_COUNT], new float[GOOD_COUNT], new float[GOOD_COUNT], new double[GOOD_COUNT],
                new double[GOOD_COUNT], new double[GOOD_COUNT], new double[GOOD_COUNT], new double[GOOD_COUNT], new float[GOOD_COUNT], 0f, industrialProductivity, industrialProductivity, industrialProductivity, industrialProductivity));
            country.set(new CountryDemographics(0, 0, 0f, 0f, 0f, 0f, 0f, 0f, 0f, new long[POP_TYPE_COUNT], new long[POP_TYPE_COUNT], new float[POP_TYPE_COUNT], new float[POP_TYPE_COUNT], new float[POP_TYPE_COUNT], new float[POP_TYPE_COUNT], new float[POP_TYPE_COUNT], new float[POP_TYPE_COUNT], new float[POP_TYPE_COUNT], 0, 0, 0, new float[POP_TYPE_COUNT]));
            country.set(new CountryTaxPolicy(0f, 0f, 0f, 0f, 0f, 0f, 0f, 0f));
            country.set(new CountryBudgetPolicy(0f, 0f, 0f, 0f, 0f, 0f, 0f, 0f, 0f, 0f));
            country.set(new CountryInvestment(new double[OWNER_COUNT], new double[OWNER_COUNT], new double[OWNER_COUNT], new double[OWNER_COUNT], 0, 0, 0, 0f));
            country.set(new CountryBank(0d, 0d, new double[OWNER_COUNT], new double[OWNER_COUNT], new double[OWNER_COUNT], new double[OWNER_COUNT], new double[OWNER_COUNT], new double[OWNER_COUNT], 0d, 0d, 0d, 0f, 0f, 0f, 0, 0d, 0d,
                new double[OWNER_COUNT], new double[OWNER_COUNT], new double[OWNER_COUNT]));
            country.set(new CountryBudget(new float[POP_TYPE_COUNT], new float[POP_TYPE_COUNT], new float[POP_TYPE_COUNT], 0d, 0d, 0d, 0d, 0f, 0f, 0f, 0f, 0f, 0f, 0f, 0f, -1f, 0f));
            country.set(new CountryEducationPolicy(0f, 0f, 0f, 0f, 0f));
            country.set(new CountryStateConsumption(new float[GOOD_COUNT], 0d));
            country.set(new CountryMaintenance(new float[GOOD_COUNT], new float[GOOD_COUNT], 0d, 1f));
            country.set(new CountryStrategicStock(new float[GOOD_COUNT], new float[GOOD_COUNT], new float[GOOD_COUNT], new float[GOOD_COUNT],
                new float[GOOD_COUNT], new float[GOOD_COUNT], 0d, 0d, 0d, 0f));
            country.set(new CountryCentralBank(new float[GOOD_COUNT], new float[GOOD_COUNT], 0f, 0f, 0f, 0d));
            country.set(new CountryPublicWorks(0f, 0, 0d));
            country.set(new CountryMilitary(new float[GOOD_COUNT], new float[GOOD_COUNT], 0d, 0f, new float[POP_TYPE_COUNT], new float[POP_TYPE_COUNT], 0, 0f, 0f, 0f, 0f, 0f, 0f, 0f));
            country.set(new CountryTradePolicy(0f, 0f, new float[TARIFF_CATEGORY_COUNT], new float[TARIFF_CATEGORY_COUNT], 1f, 0d));
            country.set(new CountryProfitDistributionPolicy(BASE_CAPITALIST_PROFIT_SHARE, BASE_WORKER_PROFIT_SHARE, BASE_ARISTOCRAT_PROFIT_SHARE, BASE_STATE_PROFIT_SHARE));
            country.set(new CountryLaborPolicy(0f, false, 0f, 1f));
            country.set(new CountryProductionPolicy(0f, 0f, 0f, 0f, 0.2f, 0f, 0f, 0f, 1f, 0f));
            float workforceShare = countryHistory.workforceShare() != null ? countryHistory.workforceShare().floatValue() : 0f;
            country.set(new CountryPopulationPolicy(0f, 0f, 0f, workforceShare, workforceShare));
            country.set(new CountryPoliticalPolicy(0f, 0f, 0f, 0f, 0f, 0f));
            country.set(new CountryCulturePolicy(0f, 0f, 0f, 0f));
            country.set(this.politics(countryHistory, governmentId));
            country.set(new CountryDiplomacy((float) countryHistory.neutrality(), 0f));
            country.set(new CountryCasualties(new float[POP_TYPE_COUNT]));
            country.set(new CountryRebellion(0, 0L));
            country.set(new CountryModifierEffects(0f, 0f));
            country.set(new CountryExhaustion(countryHistory.warExhaustion() != null ? countryHistory.warExhaustion().floatValue() : 0f, 0f, 0f));
            country.set(new CountryWarSupport(MAX_WAR_SUPPORT, 0f, 0L, 0L, false, 0f, 0f));
        } catch (Exception exception) {
            throw new RuntimeException(exception);
        }
    }
}
