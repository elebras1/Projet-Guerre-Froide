package com.populaire.projetguerrefroide.simulation;

import com.populaire.projetguerrefroide.component.Color;
import com.populaire.projetguerrefroide.component.DevelopmentBuildingType;
import com.populaire.projetguerrefroide.component.EconomyBuildingType;
import com.populaire.projetguerrefroide.component.GlobalGood;
import com.populaire.projetguerrefroide.component.GlobalGoodView;
import com.populaire.projetguerrefroide.component.GlobalPopulationType;
import com.populaire.projetguerrefroide.component.Good;
import com.populaire.projetguerrefroide.component.GovernmentPolicy;
import com.populaire.projetguerrefroide.component.GovernmentPolicyView;
import com.populaire.projetguerrefroide.component.Ideology;
import com.populaire.projetguerrefroide.component.IdeologyView;
import com.populaire.projetguerrefroide.component.GoodView;
import com.populaire.projetguerrefroide.component.GlobalPopulationTypeView;
import com.populaire.projetguerrefroide.component.Modifiers;
import com.populaire.projetguerrefroide.component.ModifiersView;
import com.populaire.projetguerrefroide.component.PopulationType;
import com.populaire.projetguerrefroide.component.RgoModeView;
import com.populaire.projetguerrefroide.component.RgoMode;
import com.populaire.projetguerrefroide.component.PopulationTypeView;
import com.populaire.projetguerrefroide.component.SpecialBuildingType;
import com.populaire.projetguerrefroide.component.Technology;
import com.populaire.projetguerrefroide.component.TechnologyProduction;
import com.populaire.projetguerrefroide.component.TechnologyProductionView;
import com.populaire.projetguerrefroide.component.TechnologyView;
import com.populaire.projetguerrefroide.system.plan.PlanUtils;
import com.populaire.projetguerrefroide.system.state.StateBudgetUtils;
import com.populaire.projetguerrefroide.system.technology.PolicyModifier;
import com.github.tommyettinger.ds.LongList;
import io.github.elebras1.flecs.EntityView;
import io.github.elebras1.flecs.Flecs;
import io.github.elebras1.flecs.Query;
import io.github.elebras1.flecs.World;

import java.util.Arrays;

import static com.populaire.projetguerrefroide.simulation.Constants.VOLUNTEER_UNIT_TYPE;
import static com.populaire.projetguerrefroide.simulation.Constants.AMMUNITION_GOOD;
import static com.populaire.projetguerrefroide.simulation.Constants.FUEL_GOOD;
import static com.populaire.projetguerrefroide.simulation.Constants.GOOD_COUNT;
import static com.populaire.projetguerrefroide.simulation.Constants.GOVERNMENT_COUNT;
import static com.populaire.projetguerrefroide.simulation.Constants.IDEOLOGY_COUNT;
import static com.populaire.projetguerrefroide.simulation.Constants.MAX_MODIFIERS;
import static com.populaire.projetguerrefroide.simulation.Constants.MAX_RGO_MODES;
import static com.populaire.projetguerrefroide.simulation.Constants.MAX_RGO_MODE_INPUTS;
import static com.populaire.projetguerrefroide.simulation.Constants.MAX_ECONOMY_BUILDING_TYPES;
import static com.populaire.projetguerrefroide.simulation.Constants.MAX_EVERYDAY_NEEDS_GOODS;
import static com.populaire.projetguerrefroide.simulation.Constants.MAX_LUXURY_DEMAND_GOODS;
import static com.populaire.projetguerrefroide.simulation.Constants.MAX_TECHNOLOGIES;
import static com.populaire.projetguerrefroide.simulation.Constants.MAX_TECHNOLOGY_EFFECTS;
import static com.populaire.projetguerrefroide.simulation.Constants.POP_TYPE_COUNT;
import static com.populaire.projetguerrefroide.simulation.Constants.RGO_MECHANIZATION_COST_GOODS;
import static com.populaire.projetguerrefroide.simulation.Constants.RGO_MECHANIZATION_UPKEEP_GOODS;
import static com.populaire.projetguerrefroide.simulation.Constants.UNIT_TYPE_ASSAULT;
import static com.populaire.projetguerrefroide.simulation.Constants.UNIT_TYPE_INFANTRY;
import static com.populaire.projetguerrefroide.simulation.Constants.UNIT_TYPE_SPECIAL;
import static com.populaire.projetguerrefroide.simulation.Constants.UNIT_TYPE_SUPPORT;
import static com.populaire.projetguerrefroide.simulation.Constants.UNIT_TYPE_LIGHT_SHIP;
import static com.populaire.projetguerrefroide.simulation.Constants.UNIT_TYPE_SUBMARINE_SHIP;
import static com.populaire.projetguerrefroide.simulation.Constants.UNIT_TYPE_CARRIER_SHIP;

import static com.populaire.projetguerrefroide.simulation.Constants.TARIFF_FOOD;
import static com.populaire.projetguerrefroide.simulation.Constants.TARIFF_RAW;
public class EcsConstants {
    private static final String SEA_PROVINCE_TAG = "SeaProvinceTag";
    private static final String REGION_TAG = "RegionTag";
    private static final String SEA_ZONE_TAG = "SeaZoneTag";
    private static final String SEA_CANAL_TAG = "SeaCanalTag";
    private static final String CONTINENT_TAG = "ContinentTag";
    public static final String COUNTRY_TAG = "CountryTag";
    private static final String CULTURE_TAG = "CultureTag";
    private static final String RELIGION_TAG = "ReligionTag";
    private static final String IDENTITY_TAG = "IdentityTag";
    private static final String ATTITUDE_TAG = "AttitudeTag";
    private static final String ALLIED_WITH = "AlliedWith";
    private static final String GUARANTEES = "Guarantees";
    private static final String IS_GUARANTEED_BY = "IsGuaranteedBy";
    private static final String IS_PUPPET_MASTER_OF = "IsPuppetMasterOf";
    private static final String IS_PUPPET_OF = "IsPuppetOf";
    private static final String COLONIZES = "Colonizes";
    private static final String IS_COLONY_OF = "IsColonyOf";
    private static final String MANDATES = "Mandates";
    private static final String IS_MANDATE_OF = "IsMandateOf";
    private static final String HAS_MILITARY_ACCESS_IN = "HasMilitaryAccessIn";
    private static final String GRANTS_MILITARY_ACCESS_TO = "GrantsMilitaryAccessTo";
    private static final String DOES_NOT_RECOGNISE = "DoesNotRecognise";
    private static final String WAR_ATTACKER = "WarAttacker";
    private static final String WAR_DEFENDER = "WarDefender";
    private static final String OCCUPIED_BY_WAR = "OccupiedByWar";
    private static final String WAR_LEDGER = "WarLedger";
    private static final String REBELS = "REB";
    private static final String WAR_WITHDRAWAL = "WarWithdrawal";
    private static final String FORMATION_ROUTED = "FormationRouted";
    private static final String FORMATION_DISBAND_ORDER = "FormationDisbandOrder";
    private static final String ON_FRONT = "OnFront";
    private static final String WAR_FRONT = "WarFront";
    private static final String WAR_THEATRE = "WarTheatre";
    private static final String COUNTRY_FLAG = "CountryFlag";
    private static final String GLOBAL_FLAG_SET = "GlobalFlagSet";
    private static final String EVENT_FIRED = "EventFired";
    private static final String PLAYER = "Player";
    public static final String RESSOURCE_GOOD_TAG = "RessourceGoodTag";
    public static final String ADVANCED_GOOD_TAG = "AdvancedGoodTag";
    public static final String MILITARY_GOOD_TAG = "MilitaryGoodTag";
    public static final String SERVICE_GOOD_TAG = "ServiceGoodTag";
    public static final String LOCAL_GOOD_TAG = "LocalGoodTag";
    public static final String NETWORK_GOOD_TAG = "NetworkGoodTag";
    public static final String ON_MAP = "OnMap";
    public static final String SUSPENDED = "Suspended";
    public static final String LEVELED_UP = "LeveledUp";
    public static final String UNIT_DELIVERED = "UnitDelivered";
    public static final String RGO_TYPE = "RgoType";
    public static final String CAPITALIST_TAG = "CapitalistTag";
    public static final String WORKERS_TAG = "WorkersTag";
    public static final String ARISTOCRAT_TAG = "AristocratTag";
    public static final String RURAL_TAG = "RuralTag";
    public static final String EMPLOYEE_TAG = "EmployeeTag";
    public static final String WAGE_EARNER_TAG = "WageEarnerTag";
    public static final String INCOME_TAX_EXEMPT_TAG = "IncomeTaxExemptTag";
    public static final String CONSCRIPT_TAG = "ConscriptTag";
    public static final String RELIGIOUS_TAG = "ReligiousTag";
    public static final String SEA_FORCE_TAG = "SeaForceTypeTag";
    public static final String LAND_FORCE_TAG = "LandForceTypeTag";
    public static final String AIR_FORCE_TAG = "AirForceTypeTag";
    private static final String GLOBAL_MARKET = "global_market";
    private static final String GLOBAL_POPULATION_TYPE = "global_population_type";
    private static final String GLOBAL_GOOD = "global_good";
    private static final String GLOBAL_STRATEGIC_STORAGE = "global_strategic_storage";
    private static final String GLOBAL_MILITARY_FACILITIES = "global_military_facilities";
    private static final String GLOBAL_STATE_CONSUMPTION = "global_state_consumption";
    private static final String GLOBAL_ARTISAN_CRAFTS = "global_artisan_crafts";
    private static final String ECONOMY_CALENDAR = "economy_calendar";
    public static final String EVENT_SETTINGS = "event_settings";

    private final long seaProvinceTag;
    private final long regionTag;
    private final long seaZoneTag;
    private final long seaCanalTag;
    private final long continentTag;
    private final long countryTag;
    private final long cultureTag;
    private final long religionTag;
    private final long identityTag;
    private final long attitudeTag;
    private final long alliedWith;
    private final long guarantees;
    private final long isGuaranteedBy;
    private final long isPuppetMasterOf;
    private final long isPuppetOf;
    private final long warAttacker;
    private final long warDefender;
    private final long occupiedByWar;
    private final long warLedger;
    private final long rebels;
    private final long warWithdrawal;
    private final long formationRouted;
    private final long formationDisbandOrder;
    private final long onFront;
    private final long warFront;
    private final long warTheatre;
    private long infantryTag;
    private long volunteerUnitType;
    private long assaultTag;
    private long specialTag;
    private long supportTag;
    private long lightShipTag;
    private long submarineShipTag;
    private long carrierShipTag;
    private final long colonizes;
    private final long isColonyOf;
    private final long mandates;
    private final long isMandateOf;
    private final long hasMilitaryAccessIn;
    private final long grantsMilitaryAccessTo;
    private final long doesNotRecognise;
    private final long countryFlag;
    private final long globalFlagSet;
    private final long eventFired;
    private final long player;
    private final long ressourceGoodTag;
    private final long advancedGoodTag;
    private final long militaryGoodTag;
    private final long serviceGoodTag;
    private final long localGoodTag;
    private final long networkGoodTag;
    private final long onMap;
    private final long suspended;
    private final long leveledUp;
    private final long unitDelivered;
    private final long rgoType;
    private final long capitalistTag;
    private final long workersTag;
    private final long aristocratTag;
    private final long ruralTag;
    private final long employeeTag;
    private final long wageEarnerTag;
    private final long incomeTaxExemptTag;
    private final long conscriptTag;
    private final long religiousTag;
    private final long seaForceTag;
    private final long landForceTag;
    private final long airForceTag;
    private final float[] baseWorkforceShares;
    private final int[] incomeTypes;
    private final boolean[] assistedTypes;
    private final boolean[] ruralPopTypes;
    private final boolean[] employeePopTypes;
    private final boolean[] wageEarnerPopTypes;
    private final boolean[] incomeTaxExemptPopTypes;
    private final boolean[] conscriptPopTypes;
    private final LongList regionIds = new LongList();
    private final float[] goodCosts;
    private final float[] civilianGoodCosts;
    private final long[] technologyIds;
    private final int[] technologyYears;
    private final int[] technologyTimes;
    private final int[] technologyTrees;
    private final int[][] technologyPrerequisites;
    private final int[][] technologyModifiers;
    private final float[][] technologyModifierValues;
    private final int[][] technologyRgoGoods;
    private final float[][] technologyRgoProductivities;
    private final int[][] technologyFactoryTypes;
    private final float[][] technologyFactoryProductivities;
    private final int[][] technologyRecipeTypes;
    private final int[][] technologyUnlockTypes;
    private final boolean[] lockedBuildingTypes;
    private final int[][] technologyMechanizationGoods;
    private final int[][] technologyMechanizationCaps;
    private final int[][] technologyRgoModes;
    private int rgoModeCount = 1;
    private final boolean[][] rgoModeGoods = new boolean[MAX_RGO_MODES][GOOD_COUNT];
    private final int[][] rgoModeInputGoods = new int[MAX_RGO_MODES][0];
    private final float[][] rgoModeInputAmounts = new float[MAX_RGO_MODES][0];
    private final float[] rgoModeOutputs = new float[MAX_RGO_MODES];
    private final long rgoMechanization;
    private final int[] mechanizationCostGoods = new int[RGO_MECHANIZATION_COST_GOODS.length];
    private final int[] mechanizationUpkeepGoods = new int[RGO_MECHANIZATION_UPKEEP_GOODS.length];
    private int ammunitionGood;
    private int fuelGood;
    private int technologyCount;
    private final long[] ideologyIds = new long[IDEOLOGY_COUNT];
    private final boolean[] radicalIdeologies = new boolean[IDEOLOGY_COUNT];
    private final boolean[][] naturalIdeologies = new boolean[POP_TYPE_COUNT][IDEOLOGY_COUNT];
    private final int[] naturalIdeologyCounts = new int[POP_TYPE_COUNT];
    private final int[] popTypeStrata = new int[POP_TYPE_COUNT];
    private final boolean[] religiousPopTypes = new boolean[POP_TYPE_COUNT];
    private final long[] governmentIds = new long[GOVERNMENT_COUNT];
    private int governmentCount;
    private final float[] goodStockDecays;
    private final float[] goodStockDays;
    private final boolean[] localGoods;
    private final boolean[] networkGoods;
    private final float[] householdBasketShares;
    private final boolean[] householdFoods;
    private final int[] planSectors;
    private final int[] goodTariffCategories;
    private long globalMarket;
    private long globalPopulationType;
    private long globalGood;
    private long globalStrategicStorage;
    private long globalMilitaryFacilities;
    private long globalStateConsumption;
    private long globalArtisanCrafts;
    private long economyCalendar;
    private long eventSettings;
    private int statePostIndex;
    private boolean globalsResolved;

    public EcsConstants(World ecsWorld) {
        this.seaProvinceTag = ecsWorld.entity(SEA_PROVINCE_TAG);
        this.regionTag = ecsWorld.entity(REGION_TAG);
        this.seaZoneTag = ecsWorld.entity(SEA_ZONE_TAG);
        this.seaCanalTag = ecsWorld.entity(SEA_CANAL_TAG);
        this.continentTag = ecsWorld.entity(CONTINENT_TAG);
        this.countryTag = ecsWorld.entity(COUNTRY_TAG);
        this.cultureTag = ecsWorld.entity(CULTURE_TAG);
        this.religionTag = ecsWorld.entity(RELIGION_TAG);
        this.identityTag = ecsWorld.entity(IDENTITY_TAG);
        this.attitudeTag = ecsWorld.entity(ATTITUDE_TAG);
        this.alliedWith = ecsWorld.entity(ALLIED_WITH);
        this.guarantees = ecsWorld.entity(GUARANTEES);
        this.isGuaranteedBy = ecsWorld.entity(IS_GUARANTEED_BY);
        this.isPuppetMasterOf = ecsWorld.entity(IS_PUPPET_MASTER_OF);
        this.isPuppetOf = ecsWorld.entity(IS_PUPPET_OF);
        this.colonizes = ecsWorld.entity(COLONIZES);
        this.isColonyOf = ecsWorld.entity(IS_COLONY_OF);
        this.mandates = ecsWorld.entity(MANDATES);
        this.isMandateOf = ecsWorld.entity(IS_MANDATE_OF);
        this.hasMilitaryAccessIn = ecsWorld.entity(HAS_MILITARY_ACCESS_IN);
        this.grantsMilitaryAccessTo = ecsWorld.entity(GRANTS_MILITARY_ACCESS_TO);
        this.doesNotRecognise = ecsWorld.entity(DOES_NOT_RECOGNISE);
        this.warAttacker = ecsWorld.entity(WAR_ATTACKER);
        this.warDefender = ecsWorld.entity(WAR_DEFENDER);
        this.occupiedByWar = ecsWorld.entity(OCCUPIED_BY_WAR);
        this.warLedger = ecsWorld.entity(WAR_LEDGER);
        this.rebels = ecsWorld.entity(REBELS);
        this.warWithdrawal = ecsWorld.entity(WAR_WITHDRAWAL);
        this.formationRouted = ecsWorld.entity(FORMATION_ROUTED);
        this.formationDisbandOrder = ecsWorld.entity(FORMATION_DISBAND_ORDER);
        this.onFront = ecsWorld.entity(ON_FRONT);
        this.warFront = ecsWorld.entity(WAR_FRONT);
        this.warTheatre = ecsWorld.entity(WAR_THEATRE);
        this.countryFlag = ecsWorld.entity(COUNTRY_FLAG);
        this.globalFlagSet = ecsWorld.entity(GLOBAL_FLAG_SET);
        this.eventFired = ecsWorld.entity(EVENT_FIRED);
        this.player = ecsWorld.entity(PLAYER);
        this.ressourceGoodTag = ecsWorld.entity(RESSOURCE_GOOD_TAG);
        this.advancedGoodTag = ecsWorld.entity(ADVANCED_GOOD_TAG);
        this.militaryGoodTag = ecsWorld.entity(MILITARY_GOOD_TAG);
        this.serviceGoodTag = ecsWorld.entity(SERVICE_GOOD_TAG);
        this.localGoodTag = ecsWorld.entity(LOCAL_GOOD_TAG);
        this.networkGoodTag = ecsWorld.entity(NETWORK_GOOD_TAG);
        this.onMap = ecsWorld.entity(ON_MAP);
        this.suspended = ecsWorld.entity(SUSPENDED);
        this.leveledUp = ecsWorld.entity(LEVELED_UP);
        this.unitDelivered = ecsWorld.entity(UNIT_DELIVERED);
        this.rgoType = ecsWorld.entity(RGO_TYPE);
        ecsWorld.obtainEntity(this.rgoType).add(Flecs.Traversable);
        this.capitalistTag = ecsWorld.entity(CAPITALIST_TAG);
        this.workersTag = ecsWorld.entity(WORKERS_TAG);
        this.aristocratTag = ecsWorld.entity(ARISTOCRAT_TAG);
        this.ruralTag = ecsWorld.entity(RURAL_TAG);
        this.employeeTag = ecsWorld.entity(EMPLOYEE_TAG);
        this.wageEarnerTag = ecsWorld.entity(WAGE_EARNER_TAG);
        this.incomeTaxExemptTag = ecsWorld.entity(INCOME_TAX_EXEMPT_TAG);
        this.conscriptTag = ecsWorld.entity(CONSCRIPT_TAG);
        this.religiousTag = ecsWorld.entity(RELIGIOUS_TAG);
        this.seaForceTag = ecsWorld.entity(SEA_FORCE_TAG);
        this.landForceTag = ecsWorld.entity(LAND_FORCE_TAG);
        this.airForceTag = ecsWorld.entity(AIR_FORCE_TAG);
        this.baseWorkforceShares = new float[POP_TYPE_COUNT];
        this.incomeTypes = new int[POP_TYPE_COUNT];
        this.assistedTypes = new boolean[POP_TYPE_COUNT];
        this.ruralPopTypes = new boolean[POP_TYPE_COUNT];
        this.employeePopTypes = new boolean[POP_TYPE_COUNT];
        this.wageEarnerPopTypes = new boolean[POP_TYPE_COUNT];
        this.incomeTaxExemptPopTypes = new boolean[POP_TYPE_COUNT];
        this.conscriptPopTypes = new boolean[POP_TYPE_COUNT];
        this.goodCosts = new float[GOOD_COUNT];
        this.civilianGoodCosts = new float[GOOD_COUNT];
        this.technologyIds = new long[MAX_TECHNOLOGIES];
        this.technologyYears = new int[MAX_TECHNOLOGIES];
        this.technologyTimes = new int[MAX_TECHNOLOGIES];
        this.technologyTrees = new int[MAX_TECHNOLOGIES];
        this.technologyPrerequisites = new int[MAX_TECHNOLOGIES][];
        this.technologyModifiers = new int[MAX_TECHNOLOGIES][0];
        this.technologyModifierValues = new float[MAX_TECHNOLOGIES][0];
        this.technologyRgoGoods = new int[MAX_TECHNOLOGIES][0];
        this.technologyRgoProductivities = new float[MAX_TECHNOLOGIES][0];
        this.technologyFactoryTypes = new int[MAX_TECHNOLOGIES][0];
        this.technologyFactoryProductivities = new float[MAX_TECHNOLOGIES][0];
        this.technologyRecipeTypes = new int[MAX_TECHNOLOGIES][0];
        this.technologyUnlockTypes = new int[MAX_TECHNOLOGIES][0];
        this.lockedBuildingTypes = new boolean[MAX_ECONOMY_BUILDING_TYPES];
        this.technologyMechanizationGoods = new int[MAX_TECHNOLOGIES][0];
        this.technologyMechanizationCaps = new int[MAX_TECHNOLOGIES][0];
        this.technologyRgoModes = new int[MAX_TECHNOLOGIES][0];
        this.rgoMechanization = ecsWorld.entity("RgoMechanization");
        this.goodStockDecays = new float[GOOD_COUNT];
        this.goodStockDays = new float[GOOD_COUNT];
        this.localGoods = new boolean[GOOD_COUNT];
        this.networkGoods = new boolean[GOOD_COUNT];
        this.householdBasketShares = new float[GOOD_COUNT];
        this.householdFoods = new boolean[GOOD_COUNT];
        this.planSectors = new int[GOOD_COUNT];
        this.goodTariffCategories = new int[GOOD_COUNT];
        this.declareTypeInheritance(ecsWorld);
    }

    public void resolveGlobals(World ecsWorld) {
        this.globalMarket = ecsWorld.lookup(GLOBAL_MARKET);
        this.globalPopulationType = ecsWorld.lookup(GLOBAL_POPULATION_TYPE);
        this.globalGood = ecsWorld.lookup(GLOBAL_GOOD);
        this.globalStrategicStorage = ecsWorld.lookup(GLOBAL_STRATEGIC_STORAGE);
        this.globalMilitaryFacilities = ecsWorld.lookup(GLOBAL_MILITARY_FACILITIES);
        this.globalStateConsumption = ecsWorld.lookup(GLOBAL_STATE_CONSUMPTION);
        this.globalArtisanCrafts = ecsWorld.lookup(GLOBAL_ARTISAN_CRAFTS);
        this.economyCalendar = ecsWorld.lookup(ECONOMY_CALENDAR);
        this.eventSettings = ecsWorld.lookup(EVENT_SETTINGS);
        this.volunteerUnitType = ecsWorld.lookup(VOLUNTEER_UNIT_TYPE);
        this.infantryTag = ecsWorld.lookup(UNIT_TYPE_INFANTRY);
        this.assaultTag = ecsWorld.lookup(UNIT_TYPE_ASSAULT);
        this.specialTag = ecsWorld.lookup(UNIT_TYPE_SPECIAL);
        this.supportTag = ecsWorld.lookup(UNIT_TYPE_SUPPORT);
        this.lightShipTag = ecsWorld.lookup(UNIT_TYPE_LIGHT_SHIP);
        this.submarineShipTag = ecsWorld.lookup(UNIT_TYPE_SUBMARINE_SHIP);
        this.carrierShipTag = ecsWorld.lookup(UNIT_TYPE_CARRIER_SHIP);
        GlobalPopulationTypeView globalPopulationTypeData = ecsWorld.obtainEntityView(this.globalPopulationType).getView(GlobalPopulationType.class);
        this.statePostIndex = globalPopulationTypeData.statePostPopTypeIndex();
        for (int p = 0; p < POP_TYPE_COUNT; p++) {
            this.baseWorkforceShares[p] = globalPopulationTypeData.workforceShareByPopType(p);
            EntityView populationTypeEntity = ecsWorld.obtainEntityView(globalPopulationTypeData.popTypeIds(p));
            PopulationTypeView populationType = populationTypeEntity.getView(PopulationType.class);
            this.incomeTypes[p] = populationType.incomeType();
            this.assistedTypes[p] = StateBudgetUtils.assisted(populationType.strata(), populationType.incomeType());
            this.ruralPopTypes[p] = populationTypeEntity.has(this.ruralTag);
            this.employeePopTypes[p] = populationTypeEntity.has(this.employeeTag);
            this.wageEarnerPopTypes[p] = populationTypeEntity.has(this.wageEarnerTag);
            this.incomeTaxExemptPopTypes[p] = populationTypeEntity.has(this.incomeTaxExemptTag);
            this.conscriptPopTypes[p] = populationTypeEntity.has(this.conscriptTag);
            this.popTypeStrata[p] = populationType.strata();
            this.religiousPopTypes[p] = populationTypeEntity.has(this.religiousTag);
            this.naturalIdeologyCounts[p] = 0;
            for (int i = 0; i < IDEOLOGY_COUNT; i++) {
                this.naturalIdeologies[p][i] = populationType.naturalIdeologies(i);
                if (this.naturalIdeologies[p][i]) {
                    this.naturalIdeologyCounts[p]++;
                }
            }
        }
        GlobalGoodView globalGoodData = ecsWorld.obtainEntityView(this.globalGood).getView(GlobalGood.class);
        for (int g = 0; g < GOOD_COUNT; g++) {
            EntityView goodEntity = ecsWorld.obtainEntityView(globalGoodData.goodIds(g));
            GoodView good = goodEntity.getView(Good.class);
            this.goodCosts[g] = good.cost();
            this.goodStockDecays[g] = good.stockDecay();
            this.goodStockDays[g] = good.stockDays();
            this.localGoods[g] = goodEntity.has(this.localGoodTag);
            this.networkGoods[g] = goodEntity.has(this.networkGoodTag);
            this.goodTariffCategories[g] = good.tariffCategory();
            this.civilianGoodCosts[g] = goodEntity.has(this.militaryGoodTag) ? 0f : good.cost();
        }
        this.resolveHouseholdBasket(ecsWorld, globalPopulationTypeData);
        this.resolvePlanSectors(ecsWorld, globalGoodData, globalPopulationTypeData);
        this.resolveTechnologies(ecsWorld);
        this.resolveRgoModes(ecsWorld);
        this.resolvePolitics(ecsWorld);
        this.resolveRegions(ecsWorld);
        for (int k = 0; k < RGO_MECHANIZATION_COST_GOODS.length; k++) {
            this.mechanizationCostGoods[k] = goodIndex(ecsWorld, globalGoodData, RGO_MECHANIZATION_COST_GOODS[k]);
        }
        for (int k = 0; k < RGO_MECHANIZATION_UPKEEP_GOODS.length; k++) {
            this.mechanizationUpkeepGoods[k] = goodIndex(ecsWorld, globalGoodData, RGO_MECHANIZATION_UPKEEP_GOODS[k]);
        }
        this.ammunitionGood = goodIndex(ecsWorld, globalGoodData, AMMUNITION_GOOD);
        this.fuelGood = goodIndex(ecsWorld, globalGoodData, FUEL_GOOD);
        this.globalsResolved = true;
    }

    private void resolveRegions(World ecsWorld) {
        this.regionIds.clear();
        Query regionQuery = ecsWorld.query().with(this.regionTag).build();
        regionQuery.each(regionId -> {
            this.regionIds.add(regionId);
        });
        regionQuery.destruct();
    }

    private void resolveHouseholdBasket(World ecsWorld, GlobalPopulationTypeView globalPopulationType) {
        Arrays.fill(this.householdBasketShares, 0f);
        Arrays.fill(this.householdFoods, false);
        for (int p = 0; p < POP_TYPE_COUNT; p++) {
            PopulationTypeView populationType = ecsWorld.obtainEntityView(globalPopulationType.popTypeIds(p)).getView(PopulationType.class);
            float basketValue = 0f;
            for (int k = 0; k < MAX_EVERYDAY_NEEDS_GOODS && populationType.everydayNeedsGoodIndexes(k) >= 0; k++) {
                basketValue += populationType.everydayNeedsGoodAmounts(k) * this.goodCosts[populationType.everydayNeedsGoodIndexes(k)];
            }
            for (int k = 0; k < MAX_EVERYDAY_NEEDS_GOODS && populationType.everydayNeedsGoodIndexes(k) >= 0; k++) {
                int good = populationType.everydayNeedsGoodIndexes(k);
                this.householdBasketShares[good] += populationType.everydayNeedsGoodAmounts(k) * this.goodCosts[good] / basketValue / POP_TYPE_COUNT;
                this.householdFoods[good] = this.goodTariffCategories[good] == TARIFF_FOOD;
            }
        }
    }

    private void resolvePlanSectors(World ecsWorld, GlobalGoodView globalGood, GlobalPopulationTypeView globalPopulationType) {
        Arrays.fill(this.planSectors, PlanUtils.HEAVY_SECTOR);
        for (int p = 0; p < POP_TYPE_COUNT; p++) {
            PopulationTypeView populationType = ecsWorld.obtainEntityView(globalPopulationType.popTypeIds(p)).getView(PopulationType.class);
            for (int k = 0; k < MAX_EVERYDAY_NEEDS_GOODS && populationType.everydayNeedsGoodIndexes(k) >= 0; k++) {
                this.planSectors[populationType.everydayNeedsGoodIndexes(k)] = PlanUtils.CONSUMER_SECTOR;
            }
            for (int k = 0; k < MAX_LUXURY_DEMAND_GOODS && populationType.luxuryNeedsGoodIndexes(k) >= 0; k++) {
                this.planSectors[populationType.luxuryNeedsGoodIndexes(k)] = PlanUtils.CONSUMER_SECTOR;
            }
        }
        for (int g = 0; g < GOOD_COUNT; g++) {
            EntityView good = ecsWorld.obtainEntityView(globalGood.goodIds(g));
            if (good.has(this.militaryGoodTag)) {
                this.planSectors[g] = PlanUtils.DEFENCE_SECTOR;
            } else if (good.has(this.ressourceGoodTag)) {
                this.planSectors[g] = this.goodTariffCategories[g] == TARIFF_FOOD ? PlanUtils.AGRICULTURE_SECTOR : PlanUtils.HEAVY_SECTOR;
            } else if (this.networkGoods[g] || this.goodTariffCategories[g] == TARIFF_RAW && !this.localGoods[g]) {
                this.planSectors[g] = PlanUtils.HEAVY_SECTOR;
            }
        }
    }

    private void resolvePolitics(World ecsWorld) {
        Query ideologyQuery = ecsWorld.query().with(Ideology.class).build();
        ideologyQuery.each(ideologyId -> {
            IdeologyView ideology = ecsWorld.obtainEntityView(ideologyId).getView(Ideology.class);
            this.ideologyIds[ideology.index()] = ideologyId;
            this.radicalIdeologies[ideology.index()] = ideology.radical();
        });
        Query governmentQuery = ecsWorld.query().with(GovernmentPolicy.class).build();
        this.governmentCount = 0;
        governmentQuery.each(governmentId -> {
            GovernmentPolicyView government = ecsWorld.obtainEntityView(governmentId).getView(GovernmentPolicy.class);
            this.governmentIds[government.index()] = governmentId;
            this.governmentCount = Math.max(this.governmentCount, government.index() + 1);
        });
    }

    public long[] ideologyIds() {
        return this.ideologyIds;
    }

    public int ideologyIndex(long ideologyId) {
        for (int i = 0; i < IDEOLOGY_COUNT; i++) {
            if (this.ideologyIds[i] == ideologyId) {
                return i;
            }
        }
        return -1;
    }

    public boolean[] radicalIdeologies() {
        return this.radicalIdeologies;
    }

    public boolean[][] naturalIdeologies() {
        return this.naturalIdeologies;
    }

    public int[] naturalIdeologyCounts() {
        return this.naturalIdeologyCounts;
    }

    public int[] popTypeStrata() {
        return this.popTypeStrata;
    }

    public boolean[] religiousPopTypes() {
        return this.religiousPopTypes;
    }

    public long[] governmentIds() {
        return this.governmentIds;
    }

    public int governmentCount() {
        return this.governmentCount;
    }

    private void resolveTechnologies(World ecsWorld) {
        Query technologyQuery = ecsWorld.query().with(Technology.class).build();
        technologyQuery.each(technologyId -> {
            TechnologyView technology = ecsWorld.obtainEntityView(technologyId).getView(Technology.class);
            int index = technology.index();
            this.technologyIds[index] = technologyId;
            this.technologyYears[index] = technology.year();
            this.technologyTimes[index] = technology.time();
            this.technologyTrees[index] = technology.tree();
            this.technologyCount = Math.max(this.technologyCount, index + 1);
            long[] prerequisiteIds = new long[technology.prerequisiteIdsLength()];
            int prerequisiteCount = 0;
            for (int p = 0; p < prerequisiteIds.length; p++) {
                if (technology.prerequisiteIds(p) != 0) {
                    prerequisiteIds[prerequisiteCount++] = technology.prerequisiteIds(p);
                }
            }
            int[] prerequisites = new int[prerequisiteCount];
            for (int p = 0; p < prerequisiteCount; p++) {
                prerequisites[p] = ecsWorld.obtainEntityView(prerequisiteIds[p]).<TechnologyView>getView(Technology.class).index();
            }
            this.technologyPrerequisites[index] = prerequisites;
            EntityView technologyEntity = ecsWorld.obtainEntityView(technologyId);
            if (technologyEntity.has(Modifiers.class)) {
                ModifiersView modifiers = technologyEntity.getView(Modifiers.class);
                int[] kinds = new int[MAX_MODIFIERS];
                float[] values = new float[MAX_MODIFIERS];
                int count = 0;
                for (int m = 0; m < modifiers.tagIdsLength(); m++) {
                    long tagId = modifiers.tagIds(m);
                    if (tagId <= 0) {
                        break;
                    }
                    PolicyModifier modifier = PolicyModifier.forTechnology(ecsWorld.obtainEntityView(tagId).name());
                    if (modifier != null) {
                        kinds[count] = modifier.ordinal();
                        values[count] = modifiers.values(m);
                        count++;
                    }
                }
                this.technologyModifiers[index] = Arrays.copyOf(kinds, count);
                this.technologyModifierValues[index] = Arrays.copyOf(values, count);
            }
            if (technologyEntity.has(TechnologyProduction.class)) {
                TechnologyProductionView production = technologyEntity.getView(TechnologyProduction.class);
                int rgoCount = 0;
                int factoryCount = 0;
                int recipeCount = 0;
                int unlockCount = 0;
                int[] rgoGoods = new int[MAX_TECHNOLOGY_EFFECTS];
                float[] rgoProductivities = new float[MAX_TECHNOLOGY_EFFECTS];
                int[] factoryTypes = new int[MAX_TECHNOLOGY_EFFECTS];
                float[] factoryProductivities = new float[MAX_TECHNOLOGY_EFFECTS];
                int[] recipeTypes = new int[MAX_TECHNOLOGY_EFFECTS];
                int[] unlockTypes = new int[MAX_TECHNOLOGY_EFFECTS];
                int[] mechanizationGoods = new int[MAX_TECHNOLOGY_EFFECTS];
                int[] mechanizationCaps = new int[MAX_TECHNOLOGY_EFFECTS];
                int mechanizationCount = 0;
                for (int e = 0; e < MAX_TECHNOLOGY_EFFECTS; e++) {
                    if (production.rgoGoodIndexes(e) >= 0) {
                        rgoGoods[rgoCount] = production.rgoGoodIndexes(e);
                        rgoProductivities[rgoCount] = production.rgoProductivities(e);
                        rgoCount++;
                    }
                    if (production.factoryTypeIndexes(e) >= 0) {
                        factoryTypes[factoryCount] = production.factoryTypeIndexes(e);
                        factoryProductivities[factoryCount] = production.factoryProductivities(e);
                        factoryCount++;
                    }
                    if (production.mechanizationGoodIndexes(e) >= 0) {
                        mechanizationGoods[mechanizationCount] = production.mechanizationGoodIndexes(e);
                        mechanizationCaps[mechanizationCount] = production.mechanizationCaps(e);
                        mechanizationCount++;
                    }
                    if (production.unlockTypeIndexes(e) >= 0) {
                        unlockTypes[unlockCount] = production.unlockTypeIndexes(e);
                        this.lockedBuildingTypes[unlockTypes[unlockCount]] = true;
                        unlockCount++;
                    }
                    if (production.recipeTypeIndexes(e) >= 0) {
                        recipeTypes[recipeCount] = production.recipeTypeIndexes(e);
                        recipeCount++;
                    }
                }
                this.technologyRgoGoods[index] = Arrays.copyOf(rgoGoods, rgoCount);
                this.technologyRgoProductivities[index] = Arrays.copyOf(rgoProductivities, rgoCount);
                this.technologyFactoryTypes[index] = Arrays.copyOf(factoryTypes, factoryCount);
                this.technologyFactoryProductivities[index] = Arrays.copyOf(factoryProductivities, factoryCount);
                this.technologyRecipeTypes[index] = Arrays.copyOf(recipeTypes, recipeCount);
                this.technologyUnlockTypes[index] = Arrays.copyOf(unlockTypes, unlockCount);
                this.technologyMechanizationGoods[index] = Arrays.copyOf(mechanizationGoods, mechanizationCount);
                this.technologyMechanizationCaps[index] = Arrays.copyOf(mechanizationCaps, mechanizationCount);
            }
        });
        technologyQuery.destruct();
    }

    private void resolveRgoModes(World ecsWorld) {
        Arrays.fill(this.rgoModeGoods[0], true);
        this.rgoModeOutputs[0] = 1f;
        int[][] modesByTechnology = new int[MAX_TECHNOLOGIES][MAX_RGO_MODES];
        int[] counts = new int[MAX_TECHNOLOGIES];
        Query modeQuery = ecsWorld.query().with(RgoMode.class).build();
        modeQuery.each(modeId -> {
            RgoModeView mode = ecsWorld.obtainEntityView(modeId).getView(RgoMode.class);
            int index = mode.index();
            this.rgoModeCount = Math.max(this.rgoModeCount, index + 1);
            for (int g = 0; g < GOOD_COUNT; g++) {
                this.rgoModeGoods[index][g] = mode.goods(g);
            }
            int inputs = 0;
            while (inputs < MAX_RGO_MODE_INPUTS && mode.inputGoodIndexes(inputs) >= 0) {
                inputs++;
            }
            this.rgoModeInputGoods[index] = new int[inputs];
            this.rgoModeInputAmounts[index] = new float[inputs];
            for (int k = 0; k < inputs; k++) {
                this.rgoModeInputGoods[index][k] = mode.inputGoodIndexes(k);
                this.rgoModeInputAmounts[index][k] = mode.inputAmounts(k);
            }
            this.rgoModeOutputs[index] = mode.output();
            EntityView technology = ecsWorld.obtainEntityView(mode.technologyId());
            if (technology.has(Technology.class)) {
                int t = technology.<TechnologyView>getView(Technology.class).index();
                modesByTechnology[t][counts[t]++] = index;
            }
        });
        modeQuery.destruct();
        for (int t = 0; t < MAX_TECHNOLOGIES; t++) {
            this.technologyRgoModes[t] = Arrays.copyOf(modesByTechnology[t], counts[t]);
        }
    }

    public int rgoModeCount() {
        this.requireGlobals();
        return this.rgoModeCount;
    }

    public boolean[][] rgoModeGoods() {
        this.requireGlobals();
        return this.rgoModeGoods;
    }

    public int[][] rgoModeInputGoods() {
        this.requireGlobals();
        return this.rgoModeInputGoods;
    }

    public float[][] rgoModeInputAmounts() {
        this.requireGlobals();
        return this.rgoModeInputAmounts;
    }

    public float[] rgoModeOutputs() {
        this.requireGlobals();
        return this.rgoModeOutputs;
    }

    public int[][] technologyRgoModes() {
        this.requireGlobals();
        return this.technologyRgoModes;
    }

    private void requireGlobals() {
        if (!this.globalsResolved) {
            throw new IllegalStateException("Global entities are resolved by EconomyPipelines.initialize()");
        }
    }

    public long globalMarket() {
        this.requireGlobals();
        return this.globalMarket;
    }

    public long globalPopulationType() {
        this.requireGlobals();
        return this.globalPopulationType;
    }

    public long globalGood() {
        this.requireGlobals();
        return this.globalGood;
    }

    public long globalStrategicStorage() {
        this.requireGlobals();
        return this.globalStrategicStorage;
    }

    public long globalMilitaryFacilities() {
        this.requireGlobals();
        return this.globalMilitaryFacilities;
    }

    public long globalStateConsumption() {
        this.requireGlobals();
        return this.globalStateConsumption;
    }

    public long globalArtisanCrafts() {
        this.requireGlobals();
        return this.globalArtisanCrafts;
    }

    public long economyCalendar() {
        this.requireGlobals();
        return this.economyCalendar;
    }

    public int statePostIndex() {
        this.requireGlobals();
        return this.statePostIndex;
    }

    public float[] baseWorkforceShares() {
        this.requireGlobals();
        return this.baseWorkforceShares;
    }

    public int[] incomeTypes() {
        this.requireGlobals();
        return this.incomeTypes;
    }

    public boolean[] assistedTypes() {
        this.requireGlobals();
        return this.assistedTypes;
    }

    public boolean[] ruralPopTypes() {
        this.requireGlobals();
        return this.ruralPopTypes;
    }

    public boolean[] employeePopTypes() {
        this.requireGlobals();
        return this.employeePopTypes;
    }

    public boolean[] wageEarnerPopTypes() {
        this.requireGlobals();
        return this.wageEarnerPopTypes;
    }

    public boolean[] incomeTaxExemptPopTypes() {
        this.requireGlobals();
        return this.incomeTaxExemptPopTypes;
    }

    public boolean[] conscriptPopTypes() {
        this.requireGlobals();
        return this.conscriptPopTypes;
    }

    public LongList regionIds() {
        this.requireGlobals();
        return this.regionIds;
    }

    public float[] civilianGoodCosts() {
        this.requireGlobals();
        return this.civilianGoodCosts;
    }

    public int technologyCount() {
        this.requireGlobals();
        return this.technologyCount;
    }

    public long[] technologyIds() {
        this.requireGlobals();
        return this.technologyIds;
    }

    public int[] technologyYears() {
        this.requireGlobals();
        return this.technologyYears;
    }

    public int[] technologyTimes() {
        this.requireGlobals();
        return this.technologyTimes;
    }

    public int[] technologyTrees() {
        this.requireGlobals();
        return this.technologyTrees;
    }

    public int[][] technologyPrerequisites() {
        this.requireGlobals();
        return this.technologyPrerequisites;
    }

    public int[][] technologyModifiers() {
        this.requireGlobals();
        return this.technologyModifiers;
    }

    public float[][] technologyModifierValues() {
        this.requireGlobals();
        return this.technologyModifierValues;
    }

    public int[][] technologyRgoGoods() {
        this.requireGlobals();
        return this.technologyRgoGoods;
    }

    public float[][] technologyRgoProductivities() {
        this.requireGlobals();
        return this.technologyRgoProductivities;
    }

    public int[][] technologyFactoryTypes() {
        this.requireGlobals();
        return this.technologyFactoryTypes;
    }

    public float[][] technologyFactoryProductivities() {
        this.requireGlobals();
        return this.technologyFactoryProductivities;
    }

    public int[][] technologyUnlockTypes() {
        this.requireGlobals();
        return this.technologyUnlockTypes;
    }

    public boolean[] lockedBuildingTypes() {
        this.requireGlobals();
        return this.lockedBuildingTypes;
    }

    public int[][] technologyRecipeTypes() {
        this.requireGlobals();
        return this.technologyRecipeTypes;
    }

    private static int goodIndex(World ecsWorld, GlobalGoodView globalGoodData, String name) {
        long goodId = ecsWorld.lookup(name);
        for (int g = 0; g < GOOD_COUNT; g++) {
            if (globalGoodData.goodIds(g) == goodId) {
                return g;
            }
        }
        throw new IllegalArgumentException("Unknown good: " + name);
    }

    public int[][] technologyMechanizationGoods() {
        this.requireGlobals();
        return this.technologyMechanizationGoods;
    }

    public int[][] technologyMechanizationCaps() {
        this.requireGlobals();
        return this.technologyMechanizationCaps;
    }

    public long rgoMechanization() {
        return this.rgoMechanization;
    }

    public int[] mechanizationCostGoods() {
        this.requireGlobals();
        return this.mechanizationCostGoods;
    }

    public int ammunitionGood() {
        this.requireGlobals();
        return this.ammunitionGood;
    }

    public int fuelGood() {
        this.requireGlobals();
        return this.fuelGood;
    }

    public int[] mechanizationUpkeepGoods() {
        this.requireGlobals();
        return this.mechanizationUpkeepGoods;
    }

    public float[] goodCosts() {
        this.requireGlobals();
        return this.goodCosts;
    }

    public float[] goodStockDecays() {
        this.requireGlobals();
        return this.goodStockDecays;
    }

    public float[] goodStockDays() {
        this.requireGlobals();
        return this.goodStockDays;
    }

    public boolean[] localGoods() {
        this.requireGlobals();
        return this.localGoods;
    }

    public boolean[] networkGoods() {
        this.requireGlobals();
        return this.networkGoods;
    }

    public float[] householdBasketShares() {
        this.requireGlobals();
        return this.householdBasketShares;
    }

    public int[] planSectors() {
        this.requireGlobals();
        return this.planSectors;
    }

    public boolean[] householdFoods() {
        this.requireGlobals();
        return this.householdFoods;
    }

    public int[] goodTariffCategories() {
        this.requireGlobals();
        return this.goodTariffCategories;
    }

    private void declareTypeInheritance(World ecsWorld) {
        ecsWorld.obtainEntity(ecsWorld.component(PopulationType.class)).add(Flecs.OnInstantiate, Flecs.Inherit);
        ecsWorld.obtainEntity(ecsWorld.component(Color.class)).add(Flecs.OnInstantiate, Flecs.DontInherit);
        ecsWorld.obtainEntity(this.capitalistTag).add(Flecs.OnInstantiate, Flecs.Inherit);
        ecsWorld.obtainEntity(this.aristocratTag).add(Flecs.OnInstantiate, Flecs.Inherit);
        ecsWorld.obtainEntity(this.ruralTag).add(Flecs.OnInstantiate, Flecs.Inherit);
        ecsWorld.obtainEntity(this.religiousTag).add(Flecs.OnInstantiate, Flecs.Inherit);
        ecsWorld.obtainEntity(ecsWorld.component(EconomyBuildingType.class)).add(Flecs.OnInstantiate, Flecs.Inherit);
        ecsWorld.obtainEntity(ecsWorld.component(SpecialBuildingType.class)).add(Flecs.OnInstantiate, Flecs.Inherit);
        ecsWorld.obtainEntity(ecsWorld.component(DevelopmentBuildingType.class)).add(Flecs.OnInstantiate, Flecs.Inherit);
        ecsWorld.obtainEntity(ecsWorld.component(Modifiers.class)).add(Flecs.OnInstantiate, Flecs.Inherit);
        ecsWorld.obtainEntity(this.onMap).add(Flecs.OnInstantiate, Flecs.Inherit);
    }

    public long seaProvinceTag() {
        return this.seaProvinceTag;
    }

    public long regionTag() {
        return this.regionTag;
    }

    public long seaZoneTag() {
        return this.seaZoneTag;
    }

    public long seaCanalTag() {
        return this.seaCanalTag;
    }

    public long continentTag() {
        return this.continentTag;
    }

    public long countryTag() {
        return this.countryTag;
    }

    public long cultureTag() {
        return this.cultureTag;
    }

    public long religionTag() {
        return this.religionTag;
    }

    public long identityTag() {
        return this.identityTag;
    }

    public long attitudeTag() {
        return this.attitudeTag;
    }

    public long alliedWith() {
        return this.alliedWith;
    }

    public long guarantees() {
        return this.guarantees;
    }

    public long isGuaranteedBy() {
        return this.isGuaranteedBy;
    }

    public long isPuppetMasterOf() {
        return this.isPuppetMasterOf;
    }

    public long isPuppetOf() {
        return this.isPuppetOf;
    }

    public long warAttacker() {
        return this.warAttacker;
    }

    public long warDefender() {
        return this.warDefender;
    }

    public long occupiedByWar() {
        return this.occupiedByWar;
    }

    public long warLedger() {
        return this.warLedger;
    }

    public long warWithdrawal() {
        return this.warWithdrawal;
    }

    public long formationRouted() {
        return this.formationRouted;
    }

    public long formationDisbandOrder() {
        return this.formationDisbandOrder;
    }

    public long onFront() {
        return this.onFront;
    }

    public long warFront() {
        return this.warFront;
    }

    public long warTheatre() {
        return this.warTheatre;
    }

    public long rebels() {
        return this.rebels;
    }

    public long volunteerUnitType() {
        return this.volunteerUnitType;
    }

    public long infantryTag() {
        return this.infantryTag;
    }

    public long assaultTag() {
        return this.assaultTag;
    }

    public long specialTag() {
        return this.specialTag;
    }

    public long supportTag() {
        return this.supportTag;
    }

    public long lightShipTag() {
        return this.lightShipTag;
    }

    public long submarineShipTag() {
        return this.submarineShipTag;
    }

    public long carrierShipTag() {
        return this.carrierShipTag;
    }

    public long colonizes() {
        return this.colonizes;
    }

    public long isColonyOf() {
        return this.isColonyOf;
    }

    public long mandates() {
        return this.mandates;
    }

    public long isMandateOf() {
        return this.isMandateOf;
    }

    public long hasMilitaryAccessIn() {
        return this.hasMilitaryAccessIn;
    }

    public long grantsMilitaryAccessTo() {
        return this.grantsMilitaryAccessTo;
    }

    public long doesNotRecognise() {
        return this.doesNotRecognise;
    }

    public long ressourceGoodTag() {
        return this.ressourceGoodTag;
    }

    public long advancedGoodTag() {
        return this.advancedGoodTag;
    }

    public long militaryGoodTag() {
        return this.militaryGoodTag;
    }

    public long serviceGoodTag() {
        return this.serviceGoodTag;
    }

    public long localGoodTag() {
        return this.localGoodTag;
    }

    public long networkGoodTag() {
        return this.networkGoodTag;
    }

    public long onMap() {
        return this.onMap;
    }

    public long suspended() {
        return this.suspended;
    }

    public long leveledUp() {
        return this.leveledUp;
    }

    public long unitDelivered() {
        return this.unitDelivered;
    }

    public long rgoType() {
        return this.rgoType;
    }

    public long workersTag() {
        return this.workersTag;
    }

    public long capitalistTag() {
        return this.capitalistTag;
    }

    public long aristocratTag() {
        return this.aristocratTag;
    }

    public long ruralTag() {
        return this.ruralTag;
    }

    public long employeeTag() {
        return this.employeeTag;
    }

    public long wageEarnerTag() {
        return this.wageEarnerTag;
    }

    public long incomeTaxExemptTag() {
        return this.incomeTaxExemptTag;
    }

    public long conscriptTag() {
        return this.conscriptTag;
    }

    public long religiousTag() {
        return this.religiousTag;
    }

    public long seaForceTag() {
        return this.seaForceTag;
    }

    public long landForceTag() {
        return this.landForceTag;
    }

    public long airForceTag() {
        return this.airForceTag;
    }

    public long countryFlag() {
        return this.countryFlag;
    }

    public long globalFlagSet() {
        return this.globalFlagSet;
    }

    public long eventFired() {
        return this.eventFired;
    }

    public long player() {
        return this.player;
    }

    public long eventSettings() {
        return this.eventSettings;
    }

    public long getAllianceRelation(String type, boolean isFirstCountry) {
        return switch (type) {
            case "standard" -> this.alliedWith();
            case "guarantee" -> isFirstCountry ? this.guarantees() : this.isGuaranteedBy();
            case "puppet_state" -> isFirstCountry ? this.isPuppetMasterOf() : this.isPuppetOf();
            case "colony" -> isFirstCountry ? this.colonizes() : this.isColonyOf();
            case "mandate" -> isFirstCountry ? this.mandates() : this.isMandateOf();
            case "military_access" -> isFirstCountry ? this.hasMilitaryAccessIn() : this.grantsMilitaryAccessTo();
            default -> throw new IllegalArgumentException("Invalid alliance type: " + type);
        };
    }

    public long getForceTypeTag(String forceType) {
        return switch (forceType) {
            case "land" -> this.landForceTag();
            case "sea" -> this.seaForceTag();
            case "air" -> this.airForceTag();
            default -> throw new IllegalArgumentException("Invalid force type: " + forceType);
        };
    }

}
