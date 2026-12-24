package com.populaire.projetguerrefroide.system.construction;

import com.github.tommyettinger.ds.LongFloatMap;
import com.github.tommyettinger.ds.LongIntMap;
import com.github.tommyettinger.ds.LongList;
import com.github.tommyettinger.ds.LongObjectMap;
import com.github.tommyettinger.ds.ObjectList;
import com.populaire.projetguerrefroide.util.collection.LongFloatSlotMap;
import com.populaire.projetguerrefroide.util.collection.LongObjectSlotMap;
import com.populaire.projetguerrefroide.util.collection.ObjectPool;
import io.github.elebras1.flecs.EntityView;
import io.github.elebras1.flecs.Field;
import io.github.elebras1.flecs.Flecs;
import io.github.elebras1.flecs.Iter;
import io.github.elebras1.flecs.Query;
import io.github.elebras1.flecs.World;
import io.github.elebras1.flecs.callback.EntityCallback;
import io.github.elebras1.flecs.callback.IterCallback;
import com.populaire.projetguerrefroide.component.*;
import com.populaire.projetguerrefroide.simulation.EcsConstants;
import com.populaire.projetguerrefroide.system.population.EmploymentUtils;
import com.populaire.projetguerrefroide.system.population.PopulationMobilityUtils;
import com.populaire.projetguerrefroide.system.market.MarketUtils;
import com.populaire.projetguerrefroide.system.modernization.ModernizationUtils;
import com.populaire.projetguerrefroide.system.plan.PlanPriority;
import com.populaire.projetguerrefroide.system.plan.PlanUtils;
import java.util.Arrays;
import java.util.Comparator;

import com.populaire.projetguerrefroide.system.rgo.RgoUtils;

import com.populaire.projetguerrefroide.system.state.BankUtils;
import com.populaire.projetguerrefroide.system.technology.TechnologyEffectUtils;
import static com.populaire.projetguerrefroide.simulation.Constants.*;
import static com.populaire.projetguerrefroide.system.construction.ConstructionUtils.levelCost;
import static com.populaire.projetguerrefroide.system.construction.ConstructionUtils.startMechanizationSite;
import static com.populaire.projetguerrefroide.system.construction.ConstructionUtils.startSite;
import static com.populaire.projetguerrefroide.system.building.EconomyBuildingUtils.effectiveScale;
import static com.populaire.projetguerrefroide.system.building.EconomyBuildingUtils.infrastructureBonus;
import static com.populaire.projetguerrefroide.system.building.EconomyBuildingUtils.inputScale;
import static com.populaire.projetguerrefroide.system.building.EconomyBuildingUtils.managementBonus;
import static com.populaire.projetguerrefroide.system.building.EconomyBuildingUtils.maxWorkers;
import static com.populaire.projetguerrefroide.system.building.EconomyBuildingUtils.recipeCost;
import static com.populaire.projetguerrefroide.system.building.EconomyBuildingUtils.secondaryFill;
import static com.populaire.projetguerrefroide.system.building.EconomyBuildingUtils.outputScale;
import static com.populaire.projetguerrefroide.system.building.OwnerUtils.ownerIndex;
import static com.populaire.projetguerrefroide.system.building.OwnerUtils.ownerTag;
import static com.populaire.projetguerrefroide.system.state.StateBudgetUtils.paidOnPosts;
import static com.populaire.projetguerrefroide.system.state.StateBudgetUtils.stateInterestRate;

public class InvestmentDecisionSystem {

    private static final Comparator<Candidate> CANDIDATE_ORDER = Comparator.comparingDouble((Candidate candidate) -> candidate.annualReturn()).reversed();
    private static final Comparator<Candidate> MARKET_ORDER = CANDIDATE_ORDER.thenComparingInt((Candidate candidate) -> candidate.isNewBuilding() ? 1 : 0);

    private static final class Candidate {
        private long buildingId;
        private long buildingTypeId;
        private long regionInstanceId;
        private long countryId;
        private long ownerTagId;
        private int owner;
        private int primaryWorkerPopTypeIndex;
        private float workersPerLevel;
        private int freeLevels;
        private double levelCost;
        private float annualReturn;
        private boolean mechanization;
        private double baseValue;
        private int goodIndex;
        private float extraOutput;
        private boolean newBuilding;

        private Candidate mechanization(double baseValue, int goodIndex, float extraOutput) {
            this.mechanization = true;
            this.baseValue = baseValue;
            this.goodIndex = goodIndex;
            this.extraOutput = extraOutput;
            return this;
        }

        private Candidate building(int goodIndex, boolean newBuilding) {
            this.goodIndex = goodIndex;
            this.newBuilding = newBuilding;
            return this;
        }

        private Candidate set(long buildingId, long buildingTypeId, long regionInstanceId, long countryId, long ownerTagId, int owner, int primaryWorkerPopTypeIndex,
                              float workersPerLevel, int freeLevels, double levelCost, float annualReturn) {
            this.buildingId = buildingId;
            this.buildingTypeId = buildingTypeId;
            this.regionInstanceId = regionInstanceId;
            this.countryId = countryId;
            this.ownerTagId = ownerTagId;
            this.owner = owner;
            this.primaryWorkerPopTypeIndex = primaryWorkerPopTypeIndex;
            this.workersPerLevel = workersPerLevel;
            this.freeLevels = freeLevels;
            this.levelCost = levelCost;
            this.annualReturn = annualReturn;
            this.mechanization = false;
            this.baseValue = 0.0;
            this.newBuilding = false;
            return this;
        }

        private boolean isNewBuilding() {
            return this.newBuilding;
        }

        private boolean isMechanization() {
            return this.mechanization;
        }

        private double baseValue() {
            return this.baseValue;
        }

        private long buildingId() {
            return this.buildingId;
        }

        private long buildingTypeId() {
            return this.buildingTypeId;
        }

        private long regionInstanceId() {
            return this.regionInstanceId;
        }

        private long countryId() {
            return this.countryId;
        }

        private long ownerTagId() {
            return this.ownerTagId;
        }

        private int owner() {
            return this.owner;
        }

        private int primaryWorkerPopTypeIndex() {
            return this.primaryWorkerPopTypeIndex;
        }

        private float workersPerLevel() {
            return this.workersPerLevel;
        }

        private int freeLevels() {
            return this.freeLevels;
        }

        private double levelCost() {
            return this.levelCost;
        }

        private float annualReturn() {
            return this.annualReturn;
        }
    }

    private static final class TypeReturn {
        private long buildingTypeId;
        private float annualReturn;
        private double levelCost;
        private float workersPerLevel;
        private int primaryWorkerPopTypeIndex;

        private TypeReturn set(long buildingTypeId, float annualReturn, double levelCost, float workersPerLevel, int primaryWorkerPopTypeIndex) {
            this.buildingTypeId = buildingTypeId;
            this.annualReturn = annualReturn;
            this.levelCost = levelCost;
            this.workersPerLevel = workersPerLevel;
            this.primaryWorkerPopTypeIndex = primaryWorkerPopTypeIndex;
            return this;
        }

        private long buildingTypeId() {
            return this.buildingTypeId;
        }

        private float annualReturn() {
            return this.annualReturn;
        }

        private double levelCost() {
            return this.levelCost;
        }

        private float workersPerLevel() {
            return this.workersPerLevel;
        }

        private int primaryWorkerPopTypeIndex() {
            return this.primaryWorkerPopTypeIndex;
        }
    }

    private final EcsConstants ecsConstants;
    private final Query buildingQuery;
    private final Query siteQuery;
    private final Query regionQuery;
    private final Query rgoQuery;
    private final Query planQuery;
    private final Query typeQuery;
    private final LongIntMap queuedLevels = new LongIntMap();
    private final LongFloatMap reservedWorkers = new LongFloatMap();
    private float[] ruralPull;
    private final LongObjectMap<LongIntMap> typesByRegion = new LongObjectMap<>();
    private final LongObjectMap<LongFloatMap> parkLevels = new LongObjectMap<>();
    private final LongObjectMap<LongFloatMap> parkEquipment = new LongObjectMap<>();
    private final LongObjectMap<ObjectList<Candidate>> candidatesByCountry = new LongObjectMap<>();
    private final LongObjectMap<LongObjectSlotMap<TypeReturn>> typeReturnsByCountry = new LongObjectMap<>();
    private final LongFloatMap outputsByType = new LongFloatMap();
    private final LongFloatMap capacitiesByType = new LongFloatMap();
    private final LongIntMap planPriorities = new LongIntMap();
    private final LongFloatMap expansionCredits = new LongFloatMap();
    private final LongList buildingTypes = new LongList();
    private final double[] buildingOutputs = new double[GOOD_COUNT];
    private final double[] buildingCapacities = new double[GOOD_COUNT];
    private final LongFloatSlotMap levelsByType = new LongFloatSlotMap();
    private final LongObjectMap<LongList> regionsByCountry = new LongObjectMap<>();
    private final float[] pendingOutputs = new float[GOOD_COUNT];
    private final double[] rgoPendingOutputs = new double[GOOD_COUNT];
    private final double[] rgoCandidateGains = new double[GOOD_COUNT];
    private final double[] rgoPendingModeGains = new double[GOOD_COUNT];
    private final double[] rgoDiffusion = new double[GOOD_COUNT];
    private final double[] rgoShares = new double[GOOD_COUNT];
    private final double[] worldNeeds = new double[GOOD_COUNT];
    private final LongObjectMap<double[]> fundsByCountry = new LongObjectMap<>();
    private final LongObjectMap<double[]> localNeedsByCountry = new LongObjectMap<>();
    private final ObjectList<Candidate> noCandidates = new ObjectList<>();
    private final ObjectList<Candidate> marketCandidates = new ObjectList<>();
    private final ObjectList<Candidate> stateCandidates = new ObjectList<>();
    private final ObjectList<Candidate> planCandidates = new ObjectList<>();
    private final ObjectPool<LongIntMap> regionTypesPool = new ObjectPool<>(LongIntMap::new, LongIntMap::clear);
    private final ObjectPool<LongFloatMap> parkPool = new ObjectPool<>(LongFloatMap::new, LongFloatMap::clear);
    private final ObjectPool<ObjectList<Candidate>> candidateListPool = new ObjectPool<>(ObjectList::new, ObjectList::clear);
    private final ObjectPool<LongObjectSlotMap<TypeReturn>> typeReturnMapPool = new ObjectPool<>(LongObjectSlotMap::new, LongObjectSlotMap::clear);
    private final ObjectPool<LongList> regionListPool = new ObjectPool<>(LongList::new, LongList::clear);
    private final ObjectPool<double[]> fundsPool = new ObjectPool<>(() -> new double[OWNER_COUNT], funds -> {
    });
    private final ObjectPool<double[]> needsPool = new ObjectPool<>(() -> new double[GOOD_COUNT], needs -> {
    });
    private final ObjectPool<Candidate> candidatePool = new ObjectPool<>(Candidate::new, candidate -> {
    });
    private final ObjectPool<TypeReturn> typeReturnPool = new ObjectPool<>(TypeReturn::new, typeReturn -> {
    });
    private final EntityCallback siteReader = this::readSite;
    private final EntityCallback regionReader = this::readRegion;
    private final IterCallback buildingReader = this::readBuildings;
    private final IterCallback rgoReader = this::readRgos;
    private final IterCallback planReader = this::readPlans;
    private final EntityCallback typeReader = this.buildingTypes::add;
    private World world;

    public InvestmentDecisionSystem(World ecsWorld, EcsConstants ecsConstants, long phaseId) {
        this.ecsConstants = ecsConstants;
        this.buildingQuery = ecsWorld.query().with(Building.class).with(EconomyBuilding.class).with(EconomyBuildingType.class).build();
        this.siteQuery = ecsWorld.query().with(ConstructionSite.class).build();
        this.regionQuery = ecsWorld.query().with(RegionInstance.class).build();
        this.rgoQuery = ecsWorld.query().with(Province.class).with(ResourceGathering.class).with(Demographics.class)
            .with(ResourceGatheringType.class).up(ecsConstants.rgoType()).build();
        this.planQuery = ecsWorld.query().with(CountryPlan.class).with(CountryProductionPolicy.class).build();
        this.typeQuery = ecsWorld.query().with(EconomyBuildingType.class).self().with(Flecs.Prefab).build();
        ecsWorld.system("InvestmentDecisionSystem")
            .kind(phaseId)
            .with(CountryInvestment.class)
            .with(CountryBudget.class)
            .with(CountryBank.class)
            .with(CountryMarket.class)
            .run(this::decide);
    }

    private void decide(Iter iter) {
        World world = iter.stage();
        this.world = world;
        this.reset();
        boolean[] ruralTypes = this.ecsConstants.ruralPopTypes();
        this.planQuery.iter(this.planReader);
        if (this.buildingTypes.isEmpty()) {
            this.typeQuery.each(this.typeReader);
            this.buildingTypes.sort();
        }
        this.siteQuery.each(this.siteReader);
        this.collectCandidates();
        boolean pioneering = PopulationMobilityUtils.isMobilityDay(world, this.ecsConstants);
        this.regionQuery.each(this.regionReader);

        GlobalMarketView globalMarket = world.obtainEntityView(this.ecsConstants.globalMarket()).getMutView(GlobalMarket.class);
        MarketUtils.updateTrendDemands(world.obtainEntityView(this.ecsConstants.globalMarket()).getMutView(GlobalMarket.class));
        this.rationMechanization(globalMarket);
        float[] decays = this.ecsConstants.goodStockDecays();
        this.buildingCapacities(world);
        for (int g = 0; g < GOOD_COUNT; g++) {
            this.worldNeeds[g] = MarketUtils.trendClearingProduction(globalMarket, g, decays[g], this.ecsConstants.goodStockDays()[g]) - globalMarket.goodProductionAmounts(g) + this.buildingOutputs[g] - this.buildingCapacities[g]
                - this.pendingOutputs[g];
        }
        LongObjectMap<ObjectList<Candidate>> candidatesByCountry = this.candidatesByCountry;
        LongObjectMap<LongObjectSlotMap<TypeReturn>> typeReturnsByCountry = this.typeReturnsByCountry;
        while (iter.next()) {
            Field<CountryInvestment> countryInvestmentField = iter.field(CountryInvestment.class, 0);
            Field<CountryBudget> countryBudgetField = iter.field(CountryBudget.class, 1);
            Field<CountryBank> countryBankField = iter.field(CountryBank.class, 2);
            Field<CountryMarket> countryMarketField = iter.field(CountryMarket.class, 3);
            for (int i = 0; i < iter.count(); i++) {
                long countryId = iter.entity(i);
                CountryInvestmentMutView countryInvestment = countryInvestmentField.getMutView(i);
                CountryBudgetView countryBudget = countryBudgetField.getMutView(i);
                CountryBankMutView countryBank = countryBankField.getMutView(i);
                CountryMarketMutView countryMarket = countryMarketField.getMutView(i);
                double[] availableFunds = this.fundsPool.obtain();
                for (int o = 0; o < OWNER_COUNT; o++) {
                    availableFunds[o] = countryInvestment.funds(o) - countryInvestment.committed(o);
                }
                availableFunds[STATE_OWNER] = countryBudget.investableSurplus();
                this.fundsByCountry.put(countryId, availableFunds);
                int planPriority = this.planPriorities.getOrDefault(countryId, 0) - 1;
                PlanPriority plan = planPriority >= 0 ? PlanPriority.of(planPriority) : null;
                this.localNeeds(world, countryId, countryMarket, plan);
                float yearlyExpansion = this.yearlyExpansion(world, countryId, plan != null);
                this.expansionCredits.put(countryId, Math.min(countryInvestment.expansionCredit() + yearlyExpansion / DAYS_PER_YEAR, Math.max(1f, yearlyExpansion * EXPANSION_CREDIT_YEARS)));
                ObjectList<Candidate> candidates = candidatesByCountry.get(countryId);
                if (candidates == null) {
                    candidates = this.noCandidates;
                }
                candidates.sort(CANDIDATE_ORDER);
                double resourceFloor = plan == null ? 0.0 : availableFunds[STATE_OWNER] * (1.0 - PLANNED_RESOURCE_BUDGET_SHARE * plan.weight(PlanUtils.AGRICULTURE_SECTOR));
                for (int c = 0; c < candidates.size(); c++) {
                    Candidate candidate = candidates.get(c);
                    if (!candidate.isMechanization()) {
                        if (plan == null) {
                            this.marketCandidates.add(candidate);
                        } else {
                            this.addPlanCandidate(candidate, countryMarket, plan, this.levelOutput(world, countryId, candidate.buildingTypeId()));
                        }
                        continue;
                    }

                    int freeLevels = plan == null ? this.rationedLevels(candidate) : this.plannedLevels(candidate, countryMarket);
                    while (freeLevels > 0 && (plan == null || availableFunds[STATE_OWNER] > resourceFloor) && finance(countryBank, countryInvestment, countryMarket, availableFunds, candidate.owner(), candidate.levelCost(), candidate.annualReturn())) {
                        startMechanizationSite(world, this.ecsConstants, candidate.buildingId(), candidate.regionInstanceId(), candidate.countryId(), candidate.ownerTagId(), candidate.baseValue());
                        this.rgoPendingOutputs[candidate.goodIndex] += candidate.extraOutput;
                        availableFunds[candidate.owner()] -= candidate.levelCost();
                        freeLevels--;
                    }
                }

                if (this.regionsByCountry.get(countryId) == null) {
                    continue;
                }

                if (pioneering) {
                    this.addPioneers(world, countryId, countryMarket, countryBank.lendingRate(), globalMarket, plan);
                }
                LongObjectSlotMap<TypeReturn> typeReturns = typeReturnsByCountry.get(countryId);
                if (typeReturns == null) {
                    continue;
                }

                EntityView country = world.obtainEntityView(countryId);
                CountryProfitDistributionPolicyView profitPolicy = country.getView(CountryProfitDistributionPolicy.class);
                boolean stateConstruction = country.<CountryProductionPolicyView>getView(CountryProductionPolicy.class).stateConstruction() > 0f;
                long countryOwnerTag = ownerTag(profitPolicy.capitalistProfitShareRate(), profitPolicy.workerProfitShareRate(), profitPolicy.stateProfitShareRate(), this.ecsConstants);
                long stateTag = this.ecsConstants.countryTag();
                for (int slot = 0; slot < typeReturns.slotCount(); slot++) {
                    if (typeReturns.slotKey(slot) == 0) {
                        continue;
                    }
                    TypeReturn typeReturn = typeReturns.slotValue(slot);
                    if (plan != null) {
                        this.addPlanCandidate(this.newBuilding(world, countryId, stateTag, typeReturn), countryMarket, plan, this.levelOutput(world, countryId, typeReturn.buildingTypeId()));
                        continue;
                    }
                    this.addNewBuilding(world, this.marketCandidates, countryId, countryOwnerTag, typeReturn, countryBank.lendingRate(), true);
                    if (stateConstruction && countryOwnerTag != stateTag) {
                        this.addNewBuilding(world, this.marketCandidates, countryId, stateTag, typeReturn, countryBank.lendingRate(), true);
                    }
                    if (stateConstruction) {
                        this.addNewBuilding(world, this.stateCandidates, countryId, stateTag, typeReturn, countryBank.lendingRate(), false);
                    }
                }
            }
        }

        this.marketCandidates.sort(MARKET_ORDER);
        for (int c = 0; c < this.marketCandidates.size(); c++) {
            this.invest(world, this.marketCandidates.get(c), ruralTypes);
        }
        this.stateCandidates.sort(CANDIDATE_ORDER);
        for (int c = 0; c < this.stateCandidates.size(); c++) {
            this.buildForNeed(world, this.stateCandidates.get(c), ruralTypes);
        }
        this.planCandidates.sort(CANDIDATE_ORDER);
        for (int c = 0; c < this.planCandidates.size(); c++) {
            this.fulfilPlan(world, this.planCandidates.get(c), ruralTypes);
        }
        for (LongFloatMap.Entry credit : this.expansionCredits) {
            CountryInvestmentMutView countryInvestment = world.obtainEntityView(credit.key).getMutView(CountryInvestment.class);
            countryInvestment.expansionCredit(credit.value);
        }
        GlobalMarketMutView market = world.obtainEntityView(this.ecsConstants.globalMarket()).getMutView(GlobalMarket.class);
        for (int g = 0; g < GOOD_COUNT; g++) {
            market.goodPendingRgoOutputs(g, (float) this.rgoPendingOutputs[g]);
        }
    }

    private void buildingCapacities(World world) {
        Arrays.fill(this.buildingOutputs, 0.0);
        Arrays.fill(this.buildingCapacities, 0.0);
        LongFloatSlotMap levelsByType = this.levelsByType;
        for (int slot = 0; slot < levelsByType.slotCount(); slot++) {
            long buildingTypeId = levelsByType.slotKey(slot);
            if (buildingTypeId == 0) {
                continue;
            }
            int good = world.obtainEntityView(buildingTypeId).<EconomyBuildingTypeView>getView(EconomyBuildingType.class).goodOutputIndex();
            this.buildingOutputs[good] += this.outputsByType.get(buildingTypeId);
            this.buildingCapacities[good] += this.capacitiesByType.get(buildingTypeId);
        }
    }

    private void readPlans(Iter planIter) {
        Field<CountryPlan> countryPlanField = planIter.field(CountryPlan.class, 0);
        Field<CountryProductionPolicy> productionPolicyField = planIter.field(CountryProductionPolicy.class, 1);
        for (int i = 0; i < planIter.count(); i++) {
            if (PlanUtils.planned(productionPolicyField.getMutView(i))) {
                CountryPlanView countryPlan = countryPlanField.getMutView(i);
                this.planPriorities.put(planIter.entity(i), countryPlan.priority() + 1);
            }
        }
    }

    private float yearlyExpansion(World world, long countryId, boolean planned) {
        float levels = 0f;
        LongFloatMap countryPark = this.parkLevels.get(countryId);
        if (countryPark != null) {
            for (LongFloatMap.Entry type : countryPark) {
                levels += type.value;
            }
        }
        EntityView country = world.obtainEntityView(countryId);
        float literacy = country.<CountryDevelopmentView>getView(CountryDevelopment.class).literacy();
        levels += country.<CountryDemographicsView>getView(CountryDemographics.class).totalAdults() * EXPANSION_LEVELS_PER_ADULT;
        return levels * INDUSTRIAL_EXPANSION_RATE * (ILLITERATE_EXPANSION_SHARE + (1f - ILLITERATE_EXPANSION_SHARE) * literacy) * (planned ? 1f + PLANNED_EXPANSION_BONUS : 1f);
    }

    private boolean hasCredit(long countryId) {
        return this.expansionCredits.get(countryId) >= 1f;
    }

    private void takeCredit(long countryId) {
        this.expansionCredits.put(countryId, this.expansionCredits.get(countryId) - 1f);
    }

    private float levelOutput(World world, long countryId, long buildingTypeId) {
        return this.levelOutput(world, countryId, buildingTypeId, world.obtainEntityView(countryId).<CountryModernizationView>getView(CountryModernization.class).technicalLevel());
    }

    private float levelOutput(World world, long countryId, long buildingTypeId, float equipment) {
        EntityView country = world.obtainEntityView(countryId);
        return levelOutput(country.getView(CountryProductionTechnology.class), country.getView(CountryProductionPolicy.class), equipment, world.obtainEntityView(buildingTypeId).getView(EconomyBuildingType.class));
    }

    private static float levelOutput(CountryProductionTechnologyView production, CountryProductionPolicyView productionPolicy, float equipment, EconomyBuildingTypeView buildingType) {
        return buildingType.goodOutputAmount() * outputScale(productionPolicy, equipment, production.factoryProductivities(buildingType.typeIndex()), buildingType, 1, 1f, 1f);
    }

    private int plannedLevels(Candidate candidate, CountryMarketView countryMarket) {
        return MarketUtils.stockedClearingGap(countryMarket, candidate.goodIndex, this.ecsConstants.goodStockDays()[candidate.goodIndex]) > 0f ? candidate.freeLevels() : 0;
    }

    private void addPlanCandidate(Candidate candidate, CountryMarketView countryMarket, PlanPriority plan, float levelOutput) {
        int good = candidate.goodIndex;
        double demand = Math.max(countryMarket.goodDemandAmounts(good), levelOutput);
        float score = PlanUtils.score(plan, this.ecsConstants.planSectors()[good], this.localNeedsByCountry.get(candidate.countryId())[good], demand);
        if (score > 0f) {
            candidate.annualReturn = score;
            this.planCandidates.add(candidate);
        }
    }

    private Candidate newBuilding(World world, long countryId, long ownerTagId, TypeReturn typeReturn) {
        int good = world.obtainEntityView(typeReturn.buildingTypeId()).<EconomyBuildingTypeView>getView(EconomyBuildingType.class).goodOutputIndex();
        return this.candidatePool.obtain().set(0, typeReturn.buildingTypeId(), 0, countryId, ownerTagId, ownerIndex(ownerTagId, this.ecsConstants), typeReturn.primaryWorkerPopTypeIndex(),
            typeReturn.workersPerLevel(), 1, typeReturn.levelCost(), typeReturn.annualReturn()).building(good, true);
    }

    private void addPioneers(World world, long countryId, CountryMarketView countryMarket, float lendingRate, GlobalMarketView globalMarket, PlanPriority plan) {
        EntityView country = world.obtainEntityView(countryId);
        CountryProductionTechnologyView production = country.getView(CountryProductionTechnology.class);
        CountryProductionPolicyView productionPolicy = country.getView(CountryProductionPolicy.class);
        float technicalLevel = country.<CountryModernizationView>getView(CountryModernization.class).technicalLevel();
        CountryProfitDistributionPolicyView profitPolicy = country.getView(CountryProfitDistributionPolicy.class);
        float minWageFactor = country.<CountryLaborPolicyView>getView(CountryLaborPolicy.class).minWageFactor();
        long ownerTagId = ownerTag(profitPolicy.capitalistProfitShareRate(), profitPolicy.workerProfitShareRate(), profitPolicy.stateProfitShareRate(), this.ecsConstants);
        LongFloatMap countryPark = this.parkLevels.get(countryId);
        for (int t = 0; t < this.buildingTypes.size(); t++) {
            long buildingTypeId = this.buildingTypes.get(t);
            if (countryPark != null && countryPark.containsKey(buildingTypeId)) {
                continue;
            }
            EconomyBuildingTypeView buildingType = world.obtainEntityView(buildingTypeId).getView(EconomyBuildingType.class);
            if (!TechnologyEffectUtils.unlocked(this.ecsConstants, production, buildingType.typeIndex())) {
                continue;
            }
            int good = buildingType.goodOutputIndex();
            float output = levelOutput(production, productionPolicy, technicalLevel, buildingType);
            double[] needs = this.needs(countryId, good);
            if (globalMarket.goodProductionAmounts(good) <= 0f && this.pendingOutputs[good] <= 0f) {
                needs[good] = Math.max(needs[good], PIONEER_LEVELS * output);
            }
            double levelCost = levelCost(world, buildingTypeId, countryMarket);
            if (needs[good] <= 0.0 || levelCost <= 0.0) {
                continue;
            }
            double wages = ((double) countryMarket.wageCostsByPopType(buildingType.primaryWorkerPopTypeIndex()) * buildingType.primaryWorkerPopTypeRatio()
                + (double) countryMarket.wageCostsByPopType(buildingType.secondaryWorkerPopTypeIndex()) * buildingType.secondaryWorkerPopTypeRatio())
                * (1f + minWageFactor) * buildingType.workforce() / NEEDS_SCALING_FACTOR;
            double inputs = recipeCost(buildingType, false, countryMarket) * inputScale(productionPolicy, technicalLevel, 1, 1f);
            double dailyProfit = (double) output * countryMarket.goodBudgetPrices(good) - wages - inputs
                - ModernizationUtils.machinePrice(buildingType, countryMarket) * ModernizationUtils.wearScale(1, technicalLevel);
            float annualReturn = (float) (dailyProfit * DAYS_PER_YEAR / levelCost);
            TypeReturn typeReturn = this.typeReturnPool.obtain().set(buildingTypeId, annualReturn, levelCost,
                buildingType.workforce() * buildingType.primaryWorkerPopTypeRatio(), buildingType.primaryWorkerPopTypeIndex());
            if (plan != null) {
                this.addPlanCandidate(this.newBuilding(world, countryId, this.ecsConstants.countryTag(), typeReturn), countryMarket, plan, output);
            } else {
                this.addNewBuilding(world, this.marketCandidates, countryId, ownerTagId, typeReturn, lendingRate, true);
            }
        }
    }

    private static boolean fundPlan(EntityView country, double[] availableFunds, double cost) {
        double shortfall = cost - availableFunds[STATE_OWNER];
        if (shortfall <= 0.0) {
            return true;
        }
        CountryBankMutView countryBank = country.getMutView(CountryBank.class);
        if (countryBank.loans(STATE_OWNER) + shortfall > PLANNED_CREDIT_SHARE * countryBank.creditLimit()) {
            return false;
        }
        CountryMarketMutView countryMarket = country.getMutView(CountryMarket.class);
        BankUtils.draw(countryBank, shortfall);
        countryBank.loans(STATE_OWNER, countryBank.loans(STATE_OWNER) + shortfall);
        countryBank.borrowed(STATE_OWNER, countryBank.borrowed(STATE_OWNER) + shortfall);
        countryMarket.treasury(countryMarket.treasury() + shortfall);
        availableFunds[STATE_OWNER] += shortfall;
        return true;
    }

    private void fulfilPlan(World world, Candidate candidate, boolean[] ruralTypes) {
        long countryId = candidate.countryId();
        double[] needs = this.localNeedsByCountry.get(countryId);
        double[] availableFunds = this.fundsByCountry.get(countryId);
        int good = candidate.goodIndex;
        float levelOutput = this.levelOutput(world, countryId, candidate.buildingTypeId());
        int freeLevels = candidate.freeLevels();
        while (freeLevels > 0 && levelOutput > 0f && needs[good] > 0.0 && this.hasCredit(countryId)) {
            long regionInstanceId = candidate.isNewBuilding() ? this.bestRegion(world, candidate, this.regionsByCountry.get(countryId), ruralTypes) : candidate.regionInstanceId();
            if (regionInstanceId == 0 || !candidate.isNewBuilding()
                && this.availableWorkers(world, regionInstanceId, candidate.primaryWorkerPopTypeIndex(), candidate.buildingTypeId(), ruralTypes) - this.reservedWorkers.get(regionInstanceId) < candidate.workersPerLevel()) {
                return;
            }
            if (!fundPlan(world.obtainEntityView(countryId), availableFunds, candidate.levelCost())) {
                return;
            }
            if (candidate.isNewBuilding()) {
                this.startNewBuilding(world, candidate, regionInstanceId, availableFunds);
            } else {
                startSite(world, this.ecsConstants, candidate.buildingId(), candidate.buildingTypeId(), regionInstanceId, countryId, candidate.ownerTagId());
                this.takeCredit(countryId);
                availableFunds[STATE_OWNER] -= candidate.levelCost();
                this.reservedWorkers.put(regionInstanceId, this.reservedWorkers.get(regionInstanceId) + candidate.workersPerLevel());
            }
            needs[good] -= levelOutput;
            freeLevels--;
        }
    }

    private void localNeeds(World world, long countryId, CountryMarketView countryMarket, PlanPriority plan) {
        boolean[] localGoods = this.ecsConstants.localGoods();
        double[] needs = this.needsPool.obtain();
        double paidExports = plan != null ? this.importCoverage(countryMarket) : 0.0;
        for (int g = 0; g < GOOD_COUNT; g++) {
            if (plan != null) {
                needs[g] = countryMarket.goodDemandAmounts(g) * (1.0 + PlanUtils.advance(plan, this.ecsConstants.planSectors()[g])) + countryMarket.goodExportedAmounts(g) * paidExports;
            } else {
                needs[g] = localGoods[g] ? countryMarket.goodDemandAmounts(g) : 0.0;
            }
        }
        LongFloatMap countryPark = this.parkLevels.get(countryId);
        LongFloatMap countryEquipment = this.parkEquipment.get(countryId);
        if (countryPark != null) {
            for (LongFloatMap.Entry type : countryPark) {
                int good = world.obtainEntityView(type.key).<EconomyBuildingTypeView>getView(EconomyBuildingType.class).goodOutputIndex();
                if (plan != null || localGoods[good]) {
                    needs[good] -= countryEquipment.get(type.key) * this.levelOutput(world, countryId, type.key, 1f);
                }
            }
        }
        this.localNeedsByCountry.put(countryId, needs);
    }

    private double importCoverage(CountryMarketView countryMarket) {
        float[] planPrices = this.ecsConstants.goodCosts();
        double imports = 0.0;
        double exports = 0.0;
        for (int g = 0; g < GOOD_COUNT; g++) {
            imports += (double) countryMarket.goodImportedAmounts(g) * planPrices[g];
            exports += (double) countryMarket.goodExportedAmounts(g) * planPrices[g];
        }
        return exports > imports ? imports / exports : 1.0;
    }

    private double[] needs(long countryId, int good) {
        return this.ecsConstants.localGoods()[good] || this.planPriorities.containsKey(countryId) ? this.localNeedsByCountry.get(countryId) : this.worldNeeds;
    }

    private void addNewBuilding(World world, ObjectList<Candidate> candidates, long countryId, long ownerTagId, TypeReturn typeReturn, float lendingRate, boolean profitable) {
        int owner = ownerIndex(ownerTagId, this.ecsConstants);
        if (profitable && !qualifies(owner, typeReturn.annualReturn(), lendingRate)) {
            return;
        }
        int good = world.obtainEntityView(typeReturn.buildingTypeId()).<EconomyBuildingTypeView>getView(EconomyBuildingType.class).goodOutputIndex();
        candidates.add(this.candidatePool.obtain().set(0, typeReturn.buildingTypeId(), 0, countryId, ownerTagId, owner, typeReturn.primaryWorkerPopTypeIndex(),
            typeReturn.workersPerLevel(), 1, typeReturn.levelCost(), typeReturn.annualReturn()).building(good, true));
    }

    private void invest(World world, Candidate candidate, boolean[] ruralTypes) {
        float levelOutput = this.levelOutput(world, candidate.countryId(), candidate.buildingTypeId());
        double[] needs = this.needs(candidate.countryId(), candidate.goodIndex);
        if (levelOutput <= 0f || needs[candidate.goodIndex] <= 0.0 || !this.hasCredit(candidate.countryId())) {
            return;
        }
        long countryId = candidate.countryId();
        EntityView country = world.obtainEntityView(countryId);
        CountryBankMutView countryBank = country.getMutView(CountryBank.class);
        CountryInvestmentMutView countryInvestment = country.getMutView(CountryInvestment.class);
        CountryMarketMutView countryMarket = country.getMutView(CountryMarket.class);
        double[] availableFunds = this.fundsByCountry.get(countryId);
        LongFloatMap reservedWorkers = this.reservedWorkers;
        if (candidate.isNewBuilding()) {
            long regionInstanceId = this.bestRegion(world, candidate, this.regionsByCountry.get(countryId), ruralTypes);
            if (regionInstanceId == 0 || !finance(countryBank, countryInvestment, countryMarket, availableFunds, candidate.owner(), candidate.levelCost(), candidate.annualReturn())) {
                return;
            }
            this.startNewBuilding(world, candidate, regionInstanceId, availableFunds);
            needs[candidate.goodIndex] -= levelOutput;
            return;
        }
        int freeLevels = candidate.freeLevels();
        while (freeLevels > 0 && needs[candidate.goodIndex] > 0.0 && this.hasCredit(countryId)
            && this.availableWorkers(world, candidate.regionInstanceId(), candidate.primaryWorkerPopTypeIndex(), candidate.buildingTypeId(), ruralTypes) - reservedWorkers.get(candidate.regionInstanceId()) >= candidate.workersPerLevel()
            && finance(countryBank, countryInvestment, countryMarket, availableFunds, candidate.owner(), candidate.levelCost(), candidate.annualReturn())) {
            startSite(world, this.ecsConstants, candidate.buildingId(), candidate.buildingTypeId(), candidate.regionInstanceId(), countryId, candidate.ownerTagId());
            this.takeCredit(countryId);
            availableFunds[candidate.owner()] -= candidate.levelCost();
            reservedWorkers.put(candidate.regionInstanceId(), reservedWorkers.get(candidate.regionInstanceId()) + candidate.workersPerLevel());
            needs[candidate.goodIndex] -= levelOutput;
            freeLevels--;
        }
    }

    private void buildForNeed(World world, Candidate candidate, boolean[] ruralTypes) {
        float levelOutput = this.levelOutput(world, candidate.countryId(), candidate.buildingTypeId());
        double[] needs = this.needs(candidate.countryId(), candidate.goodIndex);
        double[] availableFunds = this.fundsByCountry.get(candidate.countryId());
        if (levelOutput <= 0f || needs[candidate.goodIndex] <= 0.0 || availableFunds[STATE_OWNER] < candidate.levelCost() || !this.hasCredit(candidate.countryId())) {
            return;
        }
        long regionInstanceId = this.bestRegion(world, candidate, this.regionsByCountry.get(candidate.countryId()), ruralTypes);
        if (regionInstanceId == 0) {
            return;
        }
        this.startNewBuilding(world, candidate, regionInstanceId, availableFunds);
        needs[candidate.goodIndex] -= levelOutput;
    }

    private void rationMechanization(GlobalMarketView globalMarket) {
        float[] decays = this.ecsConstants.goodStockDecays();
        int day = this.world.obtainEntityView(this.ecsConstants.economyCalendar()).<EconomyCalendarView>getView(EconomyCalendar.class).day();
        double offset = (day * 0.6180339887498949) % 1.0;
        for (int g = 0; g < GOOD_COUNT; g++) {
            this.rgoShares[g] = 0.0;
            this.rgoDiffusion[g] = offset;
            if (this.rgoCandidateGains[g] > 0.0) {
                double shortfall = MarketUtils.trendClearingProduction(globalMarket, g, decays[g], this.ecsConstants.goodStockDays()[g]) - globalMarket.goodProductionAmounts(g) - this.rgoPendingOutputs[g]
                    - this.rgoPendingModeGains[g];
                this.rgoShares[g] = Math.clamp(shortfall / this.rgoCandidateGains[g], 0.0, 1.0);
            }
        }
    }

    private int rationedLevels(Candidate candidate) {
        if (candidate.extraOutput <= 0f) {
            return 0;
        }
        int good = candidate.goodIndex;
        this.rgoDiffusion[good] += this.rgoShares[good] * candidate.freeLevels() * candidate.extraOutput;
        int levels = Math.min(candidate.freeLevels(), (int) (this.rgoDiffusion[good] / candidate.extraOutput));
        this.rgoDiffusion[good] -= levels * candidate.extraOutput;
        return levels;
    }

    private long bestRegion(World world, Candidate candidate, LongList regions, boolean[] ruralTypes) {
        long bestRegion = 0;
        float bestWorkers = candidate.workersPerLevel();
        for (int r = 0; r < regions.size(); r++) {
            long regionInstanceId = regions.get(r);
            LongIntMap regionTypes = this.typesByRegion.get(regionInstanceId);
            if (regionTypes != null && regionTypes.containsKey(candidate.buildingTypeId())) {
                continue;
            }
            float workers = this.availableWorkers(world, regionInstanceId, candidate.primaryWorkerPopTypeIndex(), candidate.buildingTypeId(), ruralTypes) - this.reservedWorkers.get(regionInstanceId);
            if (workers >= bestWorkers) {
                bestWorkers = workers;
                bestRegion = regionInstanceId;
            }
        }
        return bestRegion;
    }

    private void startNewBuilding(World world, Candidate candidate, long regionInstanceId, double[] availableFunds) {
        startSite(world, this.ecsConstants, 0, candidate.buildingTypeId(), regionInstanceId, candidate.countryId(), candidate.ownerTagId());
        this.takeCredit(candidate.countryId());
        availableFunds[candidate.owner()] -= candidate.levelCost();
        this.reservedWorkers.put(regionInstanceId, this.reservedWorkers.get(regionInstanceId) + candidate.workersPerLevel());
        LongIntMap regionTypes = this.typesByRegion.get(regionInstanceId);
        if (regionTypes == null) {
            regionTypes = this.regionTypesPool.obtain();
            this.typesByRegion.put(regionInstanceId, regionTypes);
        }
        regionTypes.put(candidate.buildingTypeId(), 1);
    }

    private static boolean finance(CountryBankMutView countryBank, CountryInvestmentMutView countryInvestment, CountryMarketMutView countryMarket,
                                   double[] availableFunds, int owner, double cost, float annualReturn) {
        boolean bankOnly = owner == CAPITALIST_OWNER && annualReturn < CAPITALIST_MINIMUM_RETURN;
        double shortfall = bankOnly ? cost : cost - availableFunds[owner];
        if (shortfall <= 0.0) {
            return true;
        }
        double loans = countryBank.loans(owner);
        boolean state = owner == STATE_OWNER;
        double rate = state ? stateInterestRate(loans, countryBank.creditLimit(), countryBank.lendingRate()) : countryBank.lendingRate();
        if (annualReturn < rate || (state ? loans + shortfall > countryBank.creditLimit() : shortfall > BankUtils.privateCreditHeadroom(countryBank, owner))) {
            return false;
        }
        BankUtils.draw(countryBank, shortfall);
        countryBank.loans(owner, countryBank.loans(owner) + shortfall);
        countryBank.borrowed(owner, countryBank.borrowed(owner) + shortfall);
        if (state) {
            countryMarket.treasury(countryMarket.treasury() + shortfall);
        } else {
            countryInvestment.funds(owner, countryInvestment.funds(owner) + shortfall);
        }
        availableFunds[owner] += shortfall;
        return true;
    }

    private static boolean qualifies(int owner, float annualReturn, float lendingRate) {
        return owner == CAPITALIST_OWNER ? annualReturn >= Math.min(CAPITALIST_MINIMUM_RETURN, lendingRate) : annualReturn > STATE_MINIMUM_RETURN;
    }

    private void reset() {
        this.queuedLevels.clear();
        this.reservedWorkers.clear();
        this.typesByRegion.clear();
        this.parkLevels.clear();
        this.parkEquipment.clear();
        this.fundsByCountry.clear();
        this.localNeedsByCountry.clear();
        this.marketCandidates.clear();
        this.stateCandidates.clear();
        this.candidatesByCountry.clear();
        this.typeReturnsByCountry.clear();
        this.outputsByType.clear();
        this.capacitiesByType.clear();
        this.planPriorities.clear();
        this.expansionCredits.clear();
        this.planCandidates.clear();
        Arrays.fill(this.pendingOutputs, 0f);
        this.levelsByType.clear();
        this.regionsByCountry.clear();
        this.regionTypesPool.releaseAll();
        this.parkPool.releaseAll();
        this.candidateListPool.releaseAll();
        this.typeReturnMapPool.releaseAll();
        this.regionListPool.releaseAll();
        this.candidatePool.releaseAll();
        this.typeReturnPool.releaseAll();
        this.fundsPool.releaseAll();
        this.needsPool.releaseAll();
    }

    private void readRegion(long regionInstanceId) {
        RegionInstanceView regionInstance = this.world.obtainEntityView(regionInstanceId).getView(RegionInstance.class);
        LongList regions = this.regionsByCountry.get(regionInstance.ownerId());
        if (regions == null) {
            regions = this.regionListPool.obtain();
            this.regionsByCountry.put(regionInstance.ownerId(), regions);
        }
        regions.add(regionInstanceId);
    }

    private void addLevels(LongObjectMap<LongFloatMap> park, long countryId, long buildingTypeId, float levels) {
        LongFloatMap countryPark = park.get(countryId);
        if (countryPark == null) {
            countryPark = this.parkPool.obtain();
            park.put(countryId, countryPark);
        }
        countryPark.put(buildingTypeId, countryPark.get(buildingTypeId) + levels);
    }

    private void readSite(long siteId) {
        World world = this.world;
        LongIntMap queuedLevels = this.queuedLevels;
        LongFloatMap reservedWorkers = this.reservedWorkers;
        LongObjectMap<LongIntMap> typesByRegion = this.typesByRegion;
        ConstructionSiteView site = world.obtainEntityView(siteId).getView(ConstructionSite.class);
        long buildingId = site.buildingId();
        long regionInstanceId = site.regionInstanceId();
        EntityView buildingType = world.obtainEntityView(site.buildingTypeId());
        if (buildingId != 0) {
            queuedLevels.put(buildingId, queuedLevels.get(buildingId) + 1);
        } else {
            LongIntMap types = typesByRegion.get(regionInstanceId);
            if (types == null) {
                types = this.regionTypesPool.obtain();
                typesByRegion.put(regionInstanceId, types);
            }
            types.put(site.buildingTypeId(), 1);
        }
        if (buildingType.has(EconomyBuildingType.class)) {
            this.addLevels(this.parkLevels, site.countryId(), site.buildingTypeId(), 1f);
            this.addLevels(this.parkEquipment, site.countryId(), site.buildingTypeId(), this.world.obtainEntityView(site.countryId()).<CountryModernizationView>getView(CountryModernization.class).technicalLevel());
            EconomyBuildingTypeView typeData = buildingType.getView(EconomyBuildingType.class);
            this.pendingOutputs[typeData.goodOutputIndex()] += this.levelOutput(world, site.countryId(), site.buildingTypeId());
            reservedWorkers.put(regionInstanceId, reservedWorkers.get(regionInstanceId) + typeData.workforce() * typeData.primaryWorkerPopTypeRatio());
        }
    }

    private void collectCandidates() {
        Arrays.fill(this.rgoPendingOutputs, 0.0);
        Arrays.fill(this.rgoPendingModeGains, 0.0);
        Arrays.fill(this.rgoCandidateGains, 0.0);
        this.buildingQuery.iter(this.buildingReader);
        this.rgoQuery.iter(this.rgoReader);
    }

    private void readBuildings(Iter buildingIter) {
        World world = this.world;
        LongIntMap queuedLevels = this.queuedLevels;
        LongObjectMap<LongIntMap> typesByRegion = this.typesByRegion;
        LongObjectMap<ObjectList<Candidate>> candidatesByCountry = this.candidatesByCountry;
        LongObjectMap<LongObjectSlotMap<TypeReturn>> typeReturnsByCountry = this.typeReturnsByCountry;
        LongObjectMap<LongFloatMap> parkLevels = this.parkLevels;
        LongFloatMap outputsByType = this.outputsByType;
        LongFloatSlotMap levelsByType = this.levelsByType;
        EconomyBuildingTypeView buildingType = buildingIter.field(EconomyBuildingType.class, 2).getView(0);
        long buildingTypeId = buildingIter.src(2);
        int maxLevel = buildingType.maxLevel();
        int primaryWorkerPopTypeIndex = buildingType.primaryWorkerPopTypeIndex();
        float workersPerLevel = buildingType.workforce() * buildingType.primaryWorkerPopTypeRatio();

        long countryId = 0;
        double levelCost = 0.0;
        float lendingRate = 0f;
        float technicalLevel = 0f;
        CountryProductionPolicyView productionPolicy = null;
        float productivity = 0f;
        long stateTag = this.ecsConstants.countryTag();
        Field<Building> buildingField = buildingIter.field(Building.class, 0);
        Field<EconomyBuilding> economyBuildingField = buildingIter.field(EconomyBuilding.class, 1);
        for (int i = 0; i < buildingIter.count(); i++) {
            BuildingView building = buildingField.getMutView(i);
            EconomyBuildingView economyBuilding = economyBuildingField.getMutView(i);
            if (building.countryId() != countryId) {
                countryId = building.countryId();
                EntityView country = world.obtainEntityView(countryId);
                CountryMarketView countryMarket = country.getView(CountryMarket.class);
                CountryBankView countryBank = country.getView(CountryBank.class);
                levelCost = levelCost(world, buildingTypeId, countryMarket);
                lendingRate = countryBank.lendingRate();
                technicalLevel = Math.max(countryMarket.productivityIndex(), country.<CountryModernizationView>getView(CountryModernization.class).technicalLevel());
                productionPolicy = country.getView(CountryProductionPolicy.class);
                productivity = country.<CountryProductionTechnologyView>getView(CountryProductionTechnology.class).factoryProductivities(buildingType.typeIndex());
            }

            long buildingId = buildingIter.entity(i);
            LongIntMap regionTypes = typesByRegion.get(building.parentId());
            if (regionTypes == null) {
                regionTypes = this.regionTypesPool.obtain();
                typesByRegion.put(building.parentId(), regionTypes);
            }
            regionTypes.put(buildingTypeId, 1);
            this.addLevels(parkLevels, countryId, buildingTypeId, building.size());
            this.addLevels(this.parkEquipment, countryId, buildingTypeId, building.size() * economyBuilding.equipment());
            outputsByType.put(buildingTypeId, outputsByType.get(buildingTypeId) + economyBuilding.production());
            RegionInstanceView regionInstance = world.obtainEntityView(building.parentId()).getView(RegionInstance.class);
            float staffRatio = economyBuilding.primaryWorkerAmount() / Math.max(1f, maxWorkers(buildingType, building.size(), buildingType.primaryWorkerPopTypeRatio()));
            float staffScale = economyBuilding.utilization() > 0f ? building.size() * Math.min(1f, staffRatio / economyBuilding.utilization()) : 0f;
            float capacity = buildingType.goodOutputAmount() * outputScale(productionPolicy, economyBuilding.equipment(), productivity, buildingType, building.size(), secondaryFill(economyBuilding, buildingType, building.size(), effectiveScale(economyBuilding, buildingType, building.size())), staffScale)
                * (1f + managementBonus(economyBuilding, regionInstance, stateTag)) * (1f + infrastructureBonus(regionInstance)) * economyBuilding.maintenanceState();
            this.capacitiesByType.put(buildingTypeId, this.capacitiesByType.get(buildingTypeId) + capacity);
            levelsByType.put(buildingTypeId, levelsByType.get(buildingTypeId) + building.size());
            int freeLevels = maxLevel - building.size() - queuedLevels.get(buildingId);
            if (freeLevels <= 0 || levelCost <= 0.0) {
                continue;
            }

            if (economyBuilding.utilization() < EXPANSION_MINIMUM_UTILIZATION && !this.planPriorities.containsKey(countryId)) {
                continue;
            }

            float wages = economyBuilding.primaryWorkerMinWage() + economyBuilding.secondaryWorkerMinWage();
            float expectedProfit = (economyBuilding.profitTrend() + wages) * technicalLevel / economyBuilding.equipment() - wages;
            float annualReturn = (float) (expectedProfit / building.size() * DAYS_PER_YEAR / levelCost);
            LongObjectSlotMap<TypeReturn> typeReturns = typeReturnsByCountry.get(countryId);
            if (typeReturns == null) {
                typeReturns = this.typeReturnMapPool.obtain();
                typeReturnsByCountry.put(countryId, typeReturns);
            }
            TypeReturn typeReturn = typeReturns.get(buildingTypeId);
            if (typeReturn == null) {
                typeReturns.put(buildingTypeId, this.typeReturnPool.obtain().set(buildingTypeId, annualReturn, levelCost, workersPerLevel, primaryWorkerPopTypeIndex));
            } else if (annualReturn > typeReturn.annualReturn()) {
                typeReturn.set(buildingTypeId, annualReturn, levelCost, workersPerLevel, primaryWorkerPopTypeIndex);
            }
            int owner = ownerIndex(economyBuilding.ownerTagId(), this.ecsConstants);
            boolean qualifies = this.planPriorities.containsKey(countryId) || qualifies(owner, annualReturn, lendingRate);
            if (!qualifies) {
                continue;
            }

            ObjectList<Candidate> candidates = candidatesByCountry.get(countryId);
            if (candidates == null) {
                candidates = this.candidateListPool.obtain();
                candidatesByCountry.put(countryId, candidates);
            }
            candidates.add(this.candidatePool.obtain().set(buildingId, buildingTypeId, building.parentId(), countryId, economyBuilding.ownerTagId(), owner,
                primaryWorkerPopTypeIndex, workersPerLevel, freeLevels, levelCost, annualReturn).building(buildingType.goodOutputIndex(), false));
        }
    }

    private void readRgos(Iter rgoIter) {
        World world = this.world;
        Field<Province> provinceField = rgoIter.field(Province.class, 0);
        Field<ResourceGathering> rgoField = rgoIter.field(ResourceGathering.class, 1);
        Field<Demographics> demographicsField = rgoIter.field(Demographics.class, 2);
        ResourceGatheringTypeView rgoType = rgoIter.field(ResourceGatheringType.class, 3).getView(0);
        int workerIndex = rgoType.workerPopTypeIndex();
        float baseShare = this.ecsConstants.baseWorkforceShares()[workerIndex];
        float[] goodCosts = this.ecsConstants.goodCosts();
        int[] costGoods = this.ecsConstants.mechanizationCostGoods();
        int[] upkeepGoods = this.ecsConstants.mechanizationUpkeepGoods();
        long countryId = 0;
        CountryProductionTechnologyView production = null;
        CountryMarketView countryMarket = null;
        float lendingRate = 0f;
        long ownerTagId = 0;
        int owner = 0;
        float ownerShare = 0f;
        float workforceShare = 0f;
        double costPerBaseValue = 0.0;
        double upkeepPerBaseValue = 0.0;
        float[] modeOutputs = this.ecsConstants.rgoModeOutputs();
        for (int i = 0; i < rgoIter.count(); i++) {
            ProvinceView province = provinceField.getMutView(i);
            if (province.ownerId() != countryId) {
                countryId = province.ownerId();
                EntityView country = world.obtainEntityView(countryId);
                production = country.getView(CountryProductionTechnology.class);
                countryMarket = country.getView(CountryMarket.class);
                lendingRate = country.<CountryBankView>getView(CountryBank.class).lendingRate();
                CountryProfitDistributionPolicyView profitPolicy = country.getView(CountryProfitDistributionPolicy.class);
                float capitalistShare = profitPolicy.capitalistProfitShareRate();
                float workerShare = profitPolicy.workerProfitShareRate();
                float stateShare = capitalistShare > 0f ? 0f : profitPolicy.stateProfitShareRate();
                float total = capitalistShare + workerShare + stateShare + profitPolicy.aristocratProfitShareRate();
                ownerTagId = ownerTag(capitalistShare, workerShare, stateShare, this.ecsConstants);
                owner = ownerIndex(ownerTagId, this.ecsConstants);
                float share = owner == CAPITALIST_OWNER ? capitalistShare : owner == WORKERS_OWNER ? workerShare : stateShare;
                ownerShare = total > 0f ? share / total : 1f;
                workforceShare = EmploymentUtils.activeShare(baseShare, country.<CountryPopulationPolicyView>getView(CountryPopulationPolicy.class).workforceShareModifier());
                costPerBaseValue = 0.0;
                for (int k = 0; k < costGoods.length; k++) {
                    costPerBaseValue += RGO_MECHANIZATION_COST_SHARES[k] * countryMarket.goodBudgetPrices(costGoods[k]) / goodCosts[costGoods[k]];
                }
                upkeepPerBaseValue = 0.0;
                for (int k = 0; k < upkeepGoods.length; k++) {
                    upkeepPerBaseValue += RGO_MECHANIZATION_UPKEEP_SHARES[k] * countryMarket.goodBudgetPrices(upkeepGoods[k]) / goodCosts[upkeepGoods[k]];
                }
            }
            ResourceGatheringView rgo = rgoField.getMutView(i);
            int good = rgo.goodIndex();
            long provinceId = rgoIter.entity(i);
            float extraDaily = rgo.production() / Math.max(1e-6f, rgo.efficiency()) * RGO_MECHANIZATION_EFFICIENCY;
            int queued = this.queuedLevels.get(provinceId);
            this.rgoPendingOutputs[good] += (double) queued * extraDaily;
            if (rgo.mode() > 0) {
                this.rgoPendingModeGains[good] += (double) rgo.modeBaseProduction() * (modeOutputs[rgo.mode()] - 1f) * (1f - rgo.modeServed());
            }
            int freeLevels = production.mechanizationCaps(good) - rgo.mechanization() - queued;
            if (freeLevels <= 0 || rgo.production() <= 0f || ownerShare <= 0f) {
                continue;
            }
            DemographicsView demographics = demographicsField.getMutView(i);
            int activeWorkers = EmploymentUtils.activeWorkers(demographics.totalByPopType(workerIndex), workforceShare);
            int maximumWorkers = !rgoType.familyFarm() ? (int) (EXTRACTION_FULL_EMPLOYMENT * activeWorkers) : rgo.endowmentShare() > 0f ? RgoUtils.neededWorkers(activeWorkers, RgoUtils.addedLevel(rgo))
                : Math.min((int) (rgo.endowment() * rgoType.workforce() * rgoType.workerPopTypeRatio()), activeWorkers);
            if (maximumWorkers <= 0 || rgo.workerAmount() < maximumWorkers) {
                continue;
            }
            double baseValue = (double) extraDaily * DAYS_PER_YEAR * goodCosts[good];
            double levelCost = baseValue * costPerBaseValue;
            if (levelCost <= 0.0) {
                continue;
            }
            double upkeepDaily = baseValue * RGO_MECHANIZATION_UPKEEP_RATE / DAYS_PER_YEAR * upkeepPerBaseValue;
            double grossAnnual = ((double) extraDaily * countryMarket.goodProducerPrices(good) - upkeepDaily) * DAYS_PER_YEAR;
            float annualReturn = (float) (grossAnnual * ownerShare / levelCost);
            if (!qualifies(owner, annualReturn, lendingRate)) {
                continue;
            }
            ObjectList<Candidate> candidates = this.candidatesByCountry.get(countryId);
            if (candidates == null) {
                candidates = this.candidateListPool.obtain();
                this.candidatesByCountry.put(countryId, candidates);
            }
            candidates.add(this.candidatePool.obtain().set(provinceId, this.ecsConstants.rgoMechanization(), province.regionInstanceId(), countryId, ownerTagId, owner,
                workerIndex, 0f, freeLevels, levelCost, annualReturn).mechanization(baseValue, good, extraDaily));
            this.rgoCandidateGains[good] += (double) freeLevels * extraDaily;
        }
    }

    private float[] ruralPull(World world) {
        if (this.ruralPull == null) {
            float[] pull = new float[POP_TYPE_COUNT * POP_TYPE_COUNT];
            float[] weights = new float[POP_TYPE_COUNT];
            GlobalPopulationTypeView globalPopulationType = world.obtainEntityView(this.ecsConstants.globalPopulationType()).getView(GlobalPopulationType.class);
            for (int p = 0; p < POP_TYPE_COUNT; p++) {
                long popTypeId = globalPopulationType.popTypeIds(p);
                if (popTypeId == 0) {
                    continue;
                }
                PopulationTypeView populationType = world.obtainEntityView(popTypeId).getView(PopulationType.class);
                PopulationMobilityUtils.normalizedWeights(populationType, true, weights);
                System.arraycopy(weights, 0, pull, p * POP_TYPE_COUNT, POP_TYPE_COUNT);
            }
            this.ruralPull = pull;
        }
        return this.ruralPull;
    }

    private float availableWorkers(World world, long regionInstanceId, int primaryWorkerPopTypeIndex, long buildingTypeId, boolean[] ruralTypes) {
        EntityView regionInstanceEntity = world.obtainEntityView(regionInstanceId);
        RegionDemographicsView regionDemographics = regionInstanceEntity.getView(RegionDemographics.class);
        RegionInstanceView regionInstance = regionInstanceEntity.getView(RegionInstance.class);
        CountryPopulationPolicyView populationPolicy = world.obtainEntityView(regionInstance.ownerId()).getView(CountryPopulationPolicy.class);
        float[] baseWorkforceShares = this.ecsConstants.baseWorkforceShares();
        float availableWorkers = 0f;
        for (int p = 0; p < POP_TYPE_COUNT; p++) {
            if (p == primaryWorkerPopTypeIndex || ruralTypes[p]) {
                availableWorkers += Math.max(0f, regionDemographics.totalByPopType(p) * EmploymentUtils.activeShare(baseWorkforceShares[p], populationPolicy.workforceShareModifier()) - regionDemographics.employmentByPopType(p));
            }
        }
        float openness = Math.max(0f, 1f - world.obtainEntityView(regionInstance.ownerId()).<CountryPoliticalPolicyView>getView(CountryPoliticalPolicy.class).classRigidity());
        float buildMonths = (float) world.obtainEntityView(buildingTypeId).<EconomyBuildingTypeView>getView(EconomyBuildingType.class).time() / DAYS_PER_MONTH;
        float[] ruralPull = this.ruralPull(world);
        for (int p = 0; p < POP_TYPE_COUNT; p++) {
            if (ruralTypes[p]) {
                availableWorkers += regionDemographics.employmentByPopType(p) * PROMOTION_RATE * openness * ruralPull[p * POP_TYPE_COUNT + primaryWorkerPopTypeIndex] * buildMonths;
            }
        }
        boolean[] employeeTypes = this.ecsConstants.employeePopTypes();
        int[] incomeTypes = this.ecsConstants.incomeTypes();
        int statePostIndex = world.obtainEntityView(this.ecsConstants.globalPopulationType()).<GlobalPopulationTypeView>getView(GlobalPopulationType.class).statePostPopTypeIndex();
        for (int p = 0; p < POP_TYPE_COUNT; p++) {
            if (employeeTypes[p] && !paidOnPosts(p, statePostIndex, incomeTypes[p])) {
                availableWorkers -= regionInstance.vacanciesByPopType(p);
            }
        }
        return availableWorkers;
    }
}
