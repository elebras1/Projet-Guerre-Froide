package com.populaire.projetguerrefroide.loader;

import com.github.tommyettinger.ds.*;
import com.populaire.projetguerrefroide.component.*;
import com.populaire.projetguerrefroide.dao.json.*;
import com.populaire.projetguerrefroide.simulation.EcsConstants;
import com.populaire.projetguerrefroide.system.state.IncomeTypeUtils;
import com.populaire.projetguerrefroide.system.population.StrataUtils;
import io.github.elebras1.flecs.Entity;
import io.github.elebras1.flecs.EntityView;
import io.github.elebras1.flecs.Flecs;
import io.github.elebras1.flecs.World;
import java.time.LocalDate;
import java.util.Arrays;
import java.util.Map;

import static com.populaire.projetguerrefroide.simulation.Constants.*;

public final class EconomyLoader {
    private final WorldLoadingContext context;
    private final World ecsWorld;
    private final EcsConstants ecsConstants;

    public EconomyLoader(WorldLoadingContext context) {
        this.context = context;
        this.ecsWorld = context.ecsWorld();
        this.ecsConstants = context.ecsConstants();
    }

    public void createGlobalMarket(LocalDate startDate) {
        long calendarId = this.ecsWorld.entity("economy_calendar");
        float startYear = startDate.getYear() + (startDate.getDayOfYear() - 1) / DAYS_PER_YEAR;
        this.ecsWorld.obtainEntity(calendarId).set(new EconomyCalendar(0, startYear, (int) startDate.toEpochDay()));
        long globalMarketId = this.ecsWorld.entity("global_market");
        this.ecsWorld.obtainEntity(globalMarketId).set(new GlobalMarket(new float[GOOD_COUNT], new float[GOOD_COUNT], new float[GOOD_COUNT], new float[GOOD_COUNT], new double[GOOD_COUNT], new double[GOOD_COUNT], new double[GOOD_COUNT], new double[GOOD_COUNT], new double[GOOD_COUNT], new boolean[GOOD_COUNT], new float[GOOD_COUNT], new float[GOOD_COUNT], 1f));
    }

    public void loadGoods(GoodsJson goods) {
        try {
            int goodIndex = 0;

            for(var resourceGoodEntry : goods.resourceGoods().entrySet()) {
                GoodJson resourceGood = resourceGoodEntry.getValue();
                long goodId = this.ecsWorld.entity(resourceGoodEntry.getKey());
                EntityView good = this.ecsWorld.obtainEntityView(goodId);
                good.add(this.ecsConstants.ressourceGoodTag());
                good.set(new Color(this.context.parseColor(resourceGood.color())));
                good.set(new Good((float) resourceGood.cost(), resourceGood.value().floatValue(), stockDecay(resourceGood), stockDays(resourceGood), tariffCategory(resourceGood)));
                if (Boolean.FALSE.equals(resourceGood.tradable())) {
                    good.add(this.ecsConstants.localGoodTag());
                }
                if (Boolean.TRUE.equals(resourceGood.network())) {
                    good.add(this.ecsConstants.networkGoodTag());
                }
                this.context.goodIds()[goodIndex] = goodId;
                goodIndex++;
            }

            for(var advancedGoodEntry : goods.advancedGoods().entrySet()) {
                GoodJson advancedGood = advancedGoodEntry.getValue();
                long goodId = this.ecsWorld.entity(advancedGoodEntry.getKey());
                EntityView good = this.ecsWorld.obtainEntityView(goodId);
                good.add(this.ecsConstants.advancedGoodTag());
                good.set(new Color(this.context.parseColor(advancedGood.color())));
                good.set(new Good((float) advancedGood.cost(), 1, stockDecay(advancedGood), stockDays(advancedGood), tariffCategory(advancedGood)));
                if (Boolean.FALSE.equals(advancedGood.tradable())) {
                    good.add(this.ecsConstants.localGoodTag());
                }
                if (Boolean.TRUE.equals(advancedGood.network())) {
                    good.add(this.ecsConstants.networkGoodTag());
                }
                this.context.goodIds()[goodIndex] = goodId;
                goodIndex++;
            }

            int serviceGoodStartIndex = goodIndex;
            for(var serviceGoodEntry : goods.serviceGoods().entrySet()) {
                GoodJson serviceGood = serviceGoodEntry.getValue();
                long goodId = this.ecsWorld.entity(serviceGoodEntry.getKey());
                EntityView good = this.ecsWorld.obtainEntityView(goodId);
                good.add(this.ecsConstants.serviceGoodTag());
                good.set(new Color(this.context.parseColor(serviceGood.color())));
                good.set(new Good((float) serviceGood.cost(), 1, stockDecay(serviceGood), stockDays(serviceGood), tariffCategory(serviceGood)));
                if (Boolean.FALSE.equals(serviceGood.tradable())) {
                    good.add(this.ecsConstants.localGoodTag());
                }
                if (Boolean.TRUE.equals(serviceGood.network())) {
                    good.add(this.ecsConstants.networkGoodTag());
                }
                this.context.goodIds()[goodIndex] = goodId;
                goodIndex++;
            }
            int serviceGoodEndIndex = goodIndex;

            for(var militaryGoodEntry : goods.militaryGoods().entrySet()) {
                GoodJson militaryGood = militaryGoodEntry.getValue();
                long goodId = this.ecsWorld.entity(militaryGoodEntry.getKey());
                EntityView good = this.ecsWorld.obtainEntityView(goodId);
                good.add(this.ecsConstants.militaryGoodTag());
                good.set(new Color(this.context.parseColor(militaryGood.color())));
                good.set(new Good((float) militaryGood.cost(), 1, stockDecay(militaryGood), stockDays(militaryGood), tariffCategory(militaryGood)));
                if (Boolean.FALSE.equals(militaryGood.tradable())) {
                    good.add(this.ecsConstants.localGoodTag());
                }
                if (Boolean.TRUE.equals(militaryGood.network())) {
                    good.add(this.ecsConstants.networkGoodTag());
                }
                this.context.goodIds()[goodIndex] = goodId;
                goodIndex++;
            }

            Entity globalGood = this.ecsWorld.obtainEntity(this.ecsWorld.entity("global_good"));
            globalGood.set(new GlobalGood(this.context.goodIds(), serviceGoodStartIndex, serviceGoodEndIndex));
        } catch (Exception exception) {
            throw new RuntimeException(exception);
        }
    }

    private float stockDecay(GoodJson good) {
        return good.stockDecay() != null ? good.stockDecay().floatValue() : 0f;
    }

    private float stockDays(GoodJson good) {
        return good.stockDays() != null ? good.stockDays().floatValue() : STOCK_TARGET_DAYS;
    }

    private int tariffCategory(GoodJson good) {
        return switch (good.tariffCategory()) {
            case "food" -> TARIFF_FOOD;
            case "raw" -> TARIFF_RAW;
            case "manufactured" -> TARIFF_MANUFACTURED;
            default -> throw new IllegalArgumentException("Unknown tariff category: " + good.tariffCategory());
        };
    }

    public void loadPopulationTypes(Map<String, PopulationTypeJson> populationTypes) {
        try {
            int index = 0;
            int capitalistPopTypeIndex = -1;
            int aristocratPopTypeIndex = -1;
            int statePostPopTypeIndex = -1;
            int religiousPopTypeIndex = -1;
            float[] workforceShareByPopType = new float[POP_TYPE_COUNT];
            for (Map.Entry<String, PopulationTypeJson> populationType : populationTypes.entrySet()) {
                this.loadPopulationType(populationType.getValue(), populationType.getKey(), index);
                long populationTypeId = this.ecsWorld.lookup(populationType.getKey());
                this.context.populationTypeIds()[index] = populationTypeId;
                Double workforceShare = populationType.getValue().workforceShare();
                workforceShareByPopType[index] = workforceShare != null ? workforceShare.floatValue() : 1f;

                EntityView populationTypeEntity = this.ecsWorld.obtainEntityView(populationTypeId);
                if (populationTypeEntity.has(this.ecsConstants.capitalistTag())) {
                    capitalistPopTypeIndex = index;
                } else if (populationTypeEntity.has(this.ecsConstants.aristocratTag())) {
                    aristocratPopTypeIndex = index;
                }
                if (populationTypeEntity.has(this.ecsConstants.religiousTag())) {
                    if (religiousPopTypeIndex >= 0) {
                        throw new IllegalArgumentException("Only one population type can have the religious income type: " + populationType.getKey());
                    }
                    religiousPopTypeIndex = index;
                }
                if (populationTypeEntity.has(StatePostType.class)) {
                    if (statePostPopTypeIndex >= 0) {
                        throw new IllegalArgumentException("Only one population type can hold state posts: " + populationType.getKey());
                    }
                    statePostPopTypeIndex = index;
                }
                index++;
            }
            for (Map.Entry<String, PopulationTypeJson> populationType : populationTypes.entrySet()) {
                PopulationTypeMutView populationTypeData = this.ecsWorld.obtainEntityView(this.ecsWorld.lookup(populationType.getKey())).getMutView(PopulationType.class);
                this.fillMobilityWeights(populationType.getValue().promoteTo(), true, populationTypeData);
                this.fillMobilityWeights(populationType.getValue().demoteTo(), false, populationTypeData);
            }
            long globalPopType = this.ecsWorld.entity("global_population_type");
            this.ecsWorld.obtainEntity(globalPopType).set(new GlobalPopulationType(this.context.populationTypeIds(), capitalistPopTypeIndex, aristocratPopTypeIndex, statePostPopTypeIndex, religiousPopTypeIndex, workforceShareByPopType));
        } catch (Exception exception) {
            throw new RuntimeException(exception);
        }
    }

    public void loadStateConsumption(Map<String, Map<String, Double>> stateConsumption) {
        int[] administrationGoodIndexes = new int[MAX_GOODS];
        float[] administrationGoodAmounts = new float[MAX_GOODS];
        int[] publicHealthGoodIndexes = new int[MAX_GOODS];
        float[] publicHealthGoodAmounts = new float[MAX_GOODS];
        Arrays.fill(administrationGoodIndexes, -1);
        Arrays.fill(publicHealthGoodIndexes, -1);
        this.context.fillGoods(stateConsumption.get("administration"), administrationGoodIndexes, new long[MAX_GOODS], administrationGoodAmounts);
        this.context.fillGoods(stateConsumption.get("public_health"), publicHealthGoodIndexes, new long[MAX_GOODS], publicHealthGoodAmounts);
        long globalStateConsumption = this.ecsWorld.entity("global_state_consumption");
        this.ecsWorld.obtainEntity(globalStateConsumption).set(new GlobalStateConsumption(administrationGoodIndexes, administrationGoodAmounts, publicHealthGoodIndexes, publicHealthGoodAmounts));
    }

    private void fillMobilityWeights(Map<String, Double> targets, boolean promotion, PopulationTypeMutView populationTypeData) {
        if (targets == null) {
            return;
        }
        for (Map.Entry<String, Double> target : targets.entrySet()) {
            long targetId = this.ecsWorld.lookup(target.getKey());
            if (targetId == 0) {
                throw new IllegalArgumentException("Unknown population type: " + target.getKey());
            }
            int targetIndex = this.context.getPopulationTypeIndex(targetId);
            if (promotion) {
                populationTypeData.promotionWeights(targetIndex, target.getValue().floatValue());
            } else {
                populationTypeData.demotionWeights(targetIndex, target.getValue().floatValue());
            }
        }
    }

    private void loadPopulationType(PopulationTypeJson populationTypeJson, String name, int index) {
        try {
            int color = this.context.parseColor(populationTypeJson.color());
            long populationTypeId = this.ecsWorld.entity(name);
            EntityView populationType = this.ecsWorld.obtainEntityView(populationTypeId);
            populationType.add(Flecs.Prefab);
            populationType.set(new Color(color));
            int incomeType = IncomeTypeUtils.getIncomeType(populationTypeJson.incomeType());
            switch (incomeType) {
                case IncomeTypeUtils.ARISTOCRAT_INCOME_TYPE -> populationType.add(this.ecsConstants.aristocratTag());
                case IncomeTypeUtils.CAPITALIST_INCOME_TYPE -> populationType.add(this.ecsConstants.capitalistTag());
                case IncomeTypeUtils.RELIGIOUS_INCOME_TYPE -> populationType.add(this.ecsConstants.religiousTag());
                case IncomeTypeUtils.MILITARY_INCOME_TYPE -> populationType.add(this.ecsConstants.employeeTag());
            }
            StatePostsJson statePosts = populationTypeJson.statePosts();
            if (statePosts != null) {
                populationType.set(new StatePostType((float) statePosts.managementRatio(), (float) statePosts.administrationRatio(),
                    (float) statePosts.taxCollectionFloor(), (float) statePosts.managementOutputBonus()));
                populationType.add(this.ecsConstants.employeeTag());
            }
            if (Boolean.TRUE.equals(populationTypeJson.wageEarner())) {
                populationType.add(this.ecsConstants.wageEarnerTag());
            }
            if (Boolean.FALSE.equals(populationTypeJson.incomeTax())) {
                populationType.add(this.ecsConstants.incomeTaxExemptTag());
            }
            if (Boolean.TRUE.equals(populationTypeJson.conscript())) {
                populationType.add(this.ecsConstants.conscriptTag());
            }

            int[] lifeNeedsGoodIndexes = new int[MAX_LIFE_NEEDS_GOODS];
            Arrays.fill(lifeNeedsGoodIndexes, -1);
            long[] lifeNeedsGoodIds = new long[MAX_LIFE_NEEDS_GOODS];
            float[] lifeNeedsGoodAmounts = new float[MAX_LIFE_NEEDS_GOODS];
            this.context.fillGoods(populationTypeJson.lifeNeeds(), lifeNeedsGoodIndexes, lifeNeedsGoodIds, lifeNeedsGoodAmounts);

            int[] everydayNeedsGoodIndexes = new int[MAX_EVERYDAY_NEEDS_GOODS];
            Arrays.fill(everydayNeedsGoodIndexes, -1);
            long[] everydayNeedsGoodIds = new long[MAX_EVERYDAY_NEEDS_GOODS];
            float[] everydayNeedsGoodAmounts = new float[MAX_EVERYDAY_NEEDS_GOODS];
            this.context.fillGoods(populationTypeJson.everydayNeeds(), everydayNeedsGoodIndexes, everydayNeedsGoodIds, everydayNeedsGoodAmounts);

            int[] luxuryNeedsGoodIndexes = new int[MAX_LUXURY_DEMAND_GOODS];
            Arrays.fill(luxuryNeedsGoodIndexes, -1);
            long[] luxuryNeedsGoodIds = new long[MAX_LUXURY_DEMAND_GOODS];
            float[] luxuryNeedsGoodAmounts = new float[MAX_LUXURY_DEMAND_GOODS];
            this.context.fillGoods(populationTypeJson.luxuryNeeds(), luxuryNeedsGoodIndexes, luxuryNeedsGoodIds, luxuryNeedsGoodAmounts);

            int strata = StrataUtils.getStrata(populationTypeJson.strata());
            boolean[] naturalIdeologies = new boolean[IDEOLOGY_COUNT];
            if (populationTypeJson.ideologies() != null) {
                for (String ideologyName : populationTypeJson.ideologies()) {
                    naturalIdeologies[this.ecsWorld.obtainEntityView(this.ecsWorld.lookup(ideologyName)).<IdeologyView>getView(Ideology.class).index()] = true;
                }
            }
            populationType.set(new PopulationType(lifeNeedsGoodIndexes, lifeNeedsGoodIds, lifeNeedsGoodAmounts, everydayNeedsGoodIndexes, everydayNeedsGoodIds, everydayNeedsGoodAmounts, luxuryNeedsGoodIndexes, luxuryNeedsGoodIds, luxuryNeedsGoodAmounts, new float[POP_TYPE_COUNT], new float[POP_TYPE_COUNT], naturalIdeologies, strata, incomeType, index));
        } catch (Exception exception) {
            throw new RuntimeException(exception);
        }
    }

    public Map<String, ProductionType> loadProductionTypes(ProductionTypesJson productionTypesJson) {
        try {
            Map<String, ProductionType> productionTypes = new ObjectObjectMap<>(16, 1f);

            ObjectLongMap<String> workerPopTypeIdsByType = new ObjectLongMap<>(16, 1f);
            ObjectFloatMap<String> workerPopTypeRatiosByType = new ObjectFloatMap<>(16, 1f);
            ObjectFloatMap<String> workerPopTypeEffectMultiplierByType = new ObjectFloatMap<>(16, 1f);
            for(var typeWorkerEntry : productionTypesJson.typesWorkers().entrySet()) {
                String workerTypeName = typeWorkerEntry.getKey();
                WorkerTypeJson typeWorker = typeWorkerEntry.getValue();
                workerPopTypeIdsByType.put(workerTypeName, this.ecsWorld.lookup(typeWorker.poptype()));
                workerPopTypeRatiosByType.put(workerTypeName, (float) typeWorker.ratio());
                workerPopTypeEffectMultiplierByType.put(workerTypeName, (float) typeWorker.effectMultiplier());
            }

            for(var typeBuildingEntry : productionTypesJson.typesBuildings().entrySet()) {
                productionTypes.put(typeBuildingEntry.getKey(), this.createProductionType(typeBuildingEntry.getValue(), workerPopTypeIdsByType, workerPopTypeRatiosByType, workerPopTypeEffectMultiplierByType));
                for(String workerTypeName : typeBuildingEntry.getValue().workers()) {
                    this.ecsWorld.obtainEntityView(workerPopTypeIdsByType.get(workerTypeName)).add(this.ecsConstants.employeeTag());
                }
            }

            for(var typeRgoEntry : productionTypesJson.typesRgo().entrySet()) {
                productionTypes.put(typeRgoEntry.getKey(), this.createProductionType(typeRgoEntry.getValue(), workerPopTypeIdsByType, workerPopTypeRatiosByType, workerPopTypeEffectMultiplierByType));
                for(String workerTypeName : typeRgoEntry.getValue().workers()) {
                    this.ecsWorld.obtainEntityView(workerPopTypeIdsByType.get(workerTypeName)).add(this.ecsConstants.ruralTag());
                }
            }

            return productionTypes;
        } catch (Exception exception) {
            throw new RuntimeException(exception);
        }
    }

    private ProductionType createProductionType(ProductionTypeJson productionTypeJson, ObjectLongMap<String> workerPopTypeIdsByType, ObjectFloatMap<String> workerPopTypeRatiosByType, ObjectFloatMap<String> workerPopTypeEffectMultiplierByType) {
        long[] workerPopTypeIds = new long[MAX_POPS];
        int[] workerPopTypeIndexes = new int[MAX_POPS];
        float[] workerPopTypeRatios = new float[MAX_POPS];
        float[] workerPopTypeEffectMultipliers = new float[MAX_POPS];

        int i = 0;
        for(String workerTypeName : productionTypeJson.workers()) {
            long popTypeId = workerPopTypeIdsByType.get(workerTypeName);
            workerPopTypeIds[i] = popTypeId;
            workerPopTypeIndexes[i] = this.context.getPopulationTypeIndex(popTypeId);
            workerPopTypeRatios[i] = workerPopTypeRatiosByType.get(workerTypeName);
            workerPopTypeEffectMultipliers[i] = workerPopTypeEffectMultiplierByType.get(workerTypeName);
            i++;
        }

        return new ProductionType((int) productionTypeJson.workforce(), workerPopTypeIndexes, workerPopTypeIds, workerPopTypeRatios, workerPopTypeEffectMultipliers);
    }

    public void loadBuildings(BuildingsJson buildings, Map<String, ProductionType> productionTypes) {
        try {
            long[] artisanCraftIds = new long[MAX_ARTISAN_CRAFTS];
            int artisanCraftCount = 0;
            int artisanPopTypeIndex = -1;
            int economyBuildingTypeCount = 0;
            for(var economyBuildingEntry : buildings.economyBuilding().entrySet()) {
                EntityView building = this.ecsWorld.obtainEntityView(this.ecsWorld.entity(economyBuildingEntry.getKey()));
                building.add(Flecs.Prefab);
                BuildingJson buildingJson = economyBuildingEntry.getValue();
                int time = (int) buildingJson.time();
                int maxLevel = buildingJson.maxLevel().intValue();
                int[] goodCostIndexes = new int[MAX_GOODS];
                Arrays.fill(goodCostIndexes, -1);
                long[] goodCostIds = new long[MAX_GOODS];
                float[] goodCostAmounts = new float[MAX_GOODS];
                this.context.fillGoods(buildingJson.goodsCost(), goodCostIndexes, goodCostIds, goodCostAmounts);
                int[] inputGoodIndexes = new int[MAX_GOODS];
                Arrays.fill(inputGoodIndexes, -1);
                long[] inputGoodIds = new long[MAX_GOODS];
                float[] inputGoodAmounts = new float[MAX_GOODS];
                this.context.fillGoods(buildingJson.inputGoods(), inputGoodIndexes, inputGoodIds, inputGoodAmounts);
                int[] advancedGoodInputIndexes = new int[MAX_GOODS];
                Arrays.fill(advancedGoodInputIndexes, -1);
                long[] advancedGoodInputIds = new long[MAX_GOODS];
                float[] advancedGoodInputAmounts = new float[MAX_GOODS];
                if(buildingJson.advancedInputGoods() != null) {
                    this.context.fillGoods(buildingJson.advancedInputGoods(), advancedGoodInputIndexes, advancedGoodInputIds, advancedGoodInputAmounts);
                }
                int outputGoodIndex = 0;
                long outputGoodId = 0;
                float outputGoodAmount = 0;
                var outputGoodsIterator = buildingJson.outputGoods().entrySet().iterator();
                if (outputGoodsIterator.hasNext()) {
                    var outputGood = outputGoodsIterator.next();
                    outputGoodId = this.ecsWorld.lookup(outputGood.getKey());
                    outputGoodIndex = this.context.getGoodIndex(outputGoodId);
                    outputGoodAmount = outputGood.getValue().floatValue();
                }
                ProductionType productionType = productionTypes.get(buildingJson.baseType());
                if (economyBuildingTypeCount >= MAX_ECONOMY_BUILDING_TYPES) {
                    throw new IllegalStateException("Too many economy building types: " + buildings.economyBuilding().size());
                }
                building.set(new EconomyBuildingType(
                    economyBuildingTypeCount++,
                    time,
                    maxLevel,
                    goodCostIndexes,
                    goodCostIds,
                    goodCostAmounts,
                    inputGoodIndexes,
                    inputGoodIds,
                    inputGoodAmounts,
                    advancedGoodInputIndexes,
                    advancedGoodInputIds,
                    advancedGoodInputAmounts,
                    outputGoodIndex,
                    outputGoodId,
                    outputGoodAmount,
                    productionType.workforce(),
                    productionType.workerPopTypeIndexes()[0],
                    productionType.workerPopTypeIds()[0],
                    productionType.workerPopTypeRatios()[0],
                    productionType.workerPopTypeEffectMultipliers()[0],
                    productionType.workerPopTypeIndexes()[1],
                    productionType.workerPopTypeIds()[1],
                    productionType.workerPopTypeRatios()[1],
                    productionType.workerPopTypeEffectMultipliers()[1]
                ));
                if (buildingJson.artisansType() != null) {
                    ProductionType artisanProductionType = productionTypes.get(buildingJson.artisansType());
                    if (artisanProductionType == null || artisanCraftCount >= MAX_ARTISAN_CRAFTS) {
                        throw new IllegalArgumentException("Invalid artisans type for building " + economyBuildingEntry.getKey());
                    }
                    artisanPopTypeIndex = artisanProductionType.workerPopTypeIndexes()[0];
                    building.set(new ArtisanCraft(artisanProductionType.workforce(), artisanPopTypeIndex));
                    artisanCraftIds[artisanCraftCount++] = this.ecsWorld.lookup(economyBuildingEntry.getKey());
                }
            }
            this.ecsWorld.obtainEntityView(this.ecsWorld.entity("global_artisan_crafts")).set(new GlobalArtisanCrafts(artisanCraftIds, artisanCraftCount, artisanPopTypeIndex));

            long academyTypeId = 0;
            int academyStaffPopTypeIndex = -1;
            for(var specialBuildingEntry : buildings.specialBuilding().entrySet()) {
                EntityView building = this.ecsWorld.obtainEntityView(this.ecsWorld.entity(specialBuildingEntry.getKey()));
                building.add(Flecs.Prefab);
                BuildingJson buildingJson = specialBuildingEntry.getValue();
                int[] goodCostIndexes = new int[MAX_GOODS];
                Arrays.fill(goodCostIndexes, -1);
                long[] goodCostIds = new long[MAX_GOODS];
                float[] goodCostAmounts = new float[MAX_GOODS];
                this.context.fillGoods(buildingJson.goodsCost(), goodCostIndexes, goodCostIds, goodCostAmounts);
                int[] maintenanceGoodIndexes = new int[MAX_GOODS];
                Arrays.fill(maintenanceGoodIndexes, -1);
                float[] maintenanceGoodAmounts = new float[MAX_GOODS];
                if (buildingJson.maintenanceGoods() != null) {
                    this.context.fillGoods(buildingJson.maintenanceGoods(), maintenanceGoodIndexes, new long[MAX_GOODS], maintenanceGoodAmounts);
                }
                int staffPopTypeIndex = -1;
                float staffPosts = 0f;
                if (buildingJson.staff() != null) {
                    if (buildingJson.staff().size() != 1) {
                        throw new IllegalArgumentException("Special building " + specialBuildingEntry.getKey() + " must have one staff pop type");
                    }
                    var staffEntry = buildingJson.staff().entrySet().iterator().next();
                    staffPopTypeIndex = this.context.getPopulationTypeIndex(this.ecsWorld.lookup(staffEntry.getKey()));
                    if (staffPopTypeIndex < 0) {
                        throw new IllegalArgumentException("Invalid staff pop type for special building " + specialBuildingEntry.getKey());
                    }
                    staffPosts = staffEntry.getValue().floatValue();
                }
                if (buildingJson.modifier() != null) {
                    building.set(this.createBuildingModifiers(buildingJson.modifier()));
                    Double storageCapacity = buildingJson.modifier().get(STORAGE_CAPACITY);
                    if (storageCapacity != null) {
                        boolean[] storedGoods = new boolean[GOOD_COUNT];
                        if (buildingJson.storedGoods() != null) {
                            for (String goodName : buildingJson.storedGoods()) {
                                int goodIndex = this.context.getGoodIndex(this.ecsWorld.lookup(goodName));
                                if (goodIndex < 0) {
                                    throw new IllegalArgumentException("Invalid stored good " + goodName + " for special building " + specialBuildingEntry.getKey());
                                }
                                storedGoods[goodIndex] = true;
                            }
                        }
                        EntityView globalStorage = this.ecsWorld.obtainEntityView(this.ecsWorld.entity("global_strategic_storage"));
                        if (globalStorage.has(GlobalStrategicStorage.class)) {
                            throw new IllegalArgumentException("Only one special building can have " + STORAGE_CAPACITY);
                        }
                        globalStorage.set(new GlobalStrategicStorage(building.id(), storageCapacity.floatValue(), storedGoods));
                    }
                    if (buildingJson.modifier().get(MILITARY_TRAINING) != null) {
                        if (academyTypeId != 0 || staffPopTypeIndex < 0) {
                            throw new IllegalArgumentException("Only one special building with staff can have " + MILITARY_TRAINING);
                        }
                        academyTypeId = building.id();
                        academyStaffPopTypeIndex = staffPopTypeIndex;
                    }
                }
                int maxLevel = buildingJson.maxLevel() != null ? buildingJson.maxLevel().intValue() : 1;
                building.set(new SpecialBuildingType((int) buildingJson.time(), goodCostIndexes, goodCostIds, goodCostAmounts, maintenanceGoodIndexes, maintenanceGoodAmounts,
                    maxLevel, staffPopTypeIndex, staffPosts));
            }

            long navalBaseTypeId = 0;
            float navalCapacityPerLevel = 0f;
            long airBaseTypeId = 0;
            float airCapacityPerLevel = 0f;
            for(var developmentBuildingEntry : buildings.developmentBuilding().entrySet()) {
                EntityView building = this.ecsWorld.obtainEntityView(this.ecsWorld.entity(developmentBuildingEntry.getKey()));
                building.add(Flecs.Prefab);
                BuildingJson buildingJson = developmentBuildingEntry.getValue();
                int[] goodCostIndexes = new int[MAX_GOODS];
                Arrays.fill(goodCostIndexes, -1);
                long[] goodCostIds = new long[MAX_GOODS];
                float[] goodCostAmounts = new float[MAX_GOODS];
                this.context.fillGoods(buildingJson.goodsCost(), goodCostIndexes, goodCostIds, goodCostAmounts);
                int[] maintenanceGoodIndexes = new int[MAX_GOODS];
                Arrays.fill(maintenanceGoodIndexes, -1);
                float[] maintenanceGoodAmounts = new float[MAX_GOODS];
                if (buildingJson.maintenanceGoods() != null) {
                    this.context.fillGoods(buildingJson.maintenanceGoods(), maintenanceGoodIndexes, new long[MAX_GOODS], maintenanceGoodAmounts);
                }
                if(buildingJson.onmap()) {
                    building.add(this.ecsConstants.onMap());
                }
                if (buildingJson.modifier() != null) {
                    building.set(this.createBuildingModifiers(buildingJson.modifier()));
                    Double navalCapacity = buildingJson.modifier().get(NAVAL_CAPACITY);
                    if (navalCapacity != null) {
                        if (navalBaseTypeId != 0) {
                            throw new IllegalArgumentException("Only one development building can have " + NAVAL_CAPACITY);
                        }
                        navalBaseTypeId = building.id();
                        navalCapacityPerLevel = navalCapacity.floatValue();
                    }
                    Double airCapacity = buildingJson.modifier().get(AIR_CAPACITY);
                    if (airCapacity != null) {
                        if (airBaseTypeId != 0) {
                            throw new IllegalArgumentException("Only one development building can have " + AIR_CAPACITY);
                        }
                        airBaseTypeId = building.id();
                        airCapacityPerLevel = airCapacity.floatValue();
                    }
                }
                building.set(new DevelopmentBuildingType((int) buildingJson.time(), goodCostIndexes, goodCostIds, goodCostAmounts, maintenanceGoodIndexes, maintenanceGoodAmounts, buildingJson.maxLevel().intValue()));
            }
            this.ecsWorld.obtainEntityView(this.ecsWorld.entity("global_military_facilities"))
                .set(new GlobalMilitaryFacilities(navalBaseTypeId, navalCapacityPerLevel, airBaseTypeId, airCapacityPerLevel, academyTypeId, academyStaffPopTypeIndex));
        } catch (Exception exception) {
            throw new RuntimeException(exception);
        }
    }

    private Modifiers createBuildingModifiers(Map<String, Double> modifiers) {
        long[] modifierIds = new long[MAX_MODIFIERS];
        float[] modifierValues = new float[MAX_MODIFIERS];
        int i = 0;
        for(var modifierEntry : modifiers.entrySet()) {
            modifierIds[i] = this.ecsWorld.entity(modifierEntry.getKey());
            modifierValues[i] = modifierEntry.getValue().floatValue();
            i++;
        }
        return new Modifiers(modifierValues, modifierIds);
    }

    public void loadRgoModes(RgoModesJson rgoModes) {
        if (rgoModes == null || rgoModes.modes() == null || Boolean.FALSE.equals(rgoModes.enabled())) {
            return;
        }
        int index = 1;
        for (var modeEntry : rgoModes.modes().entrySet()) {
            if (index >= MAX_RGO_MODES) {
                throw new IllegalArgumentException("Too many RGO modes, at most " + (MAX_RGO_MODES - 1));
            }
            RgoModeJson mode = modeEntry.getValue();
            boolean[] goods = new boolean[GOOD_COUNT];
            for (String good : mode.goods()) {
                long goodId = this.ecsWorld.lookup(good);
                if (goodId == 0) {
                    throw new IllegalArgumentException("Unknown good " + good + " in RGO mode " + modeEntry.getKey());
                }
                goods[this.context.getGoodIndex(goodId)] = true;
            }
            int[] inputGoodIndexes = new int[MAX_RGO_MODE_INPUTS];
            float[] inputAmounts = new float[MAX_RGO_MODE_INPUTS];
            java.util.Arrays.fill(inputGoodIndexes, -1);
            int inputCount = 0;
            if (mode.inputs() != null) {
                for (var input : mode.inputs().entrySet()) {
                    if (inputCount >= MAX_RGO_MODE_INPUTS) {
                        throw new IllegalArgumentException("Too many inputs in RGO mode " + modeEntry.getKey());
                    }
                    long goodId = this.ecsWorld.lookup(input.getKey());
                    if (goodId == 0) {
                        throw new IllegalArgumentException("Unknown good " + input.getKey() + " in RGO mode " + modeEntry.getKey());
                    }
                    inputGoodIndexes[inputCount] = this.context.getGoodIndex(goodId);
                    inputAmounts[inputCount] = input.getValue().floatValue();
                    inputCount++;
                }
            }
            long technologyId = this.ecsWorld.entity(mode.technology());
            EntityView modeEntity = this.ecsWorld.obtainEntityView(this.ecsWorld.entity("rgo_mode_" + modeEntry.getKey()));
            modeEntity.set(new RgoMode(index, technologyId, goods, inputGoodIndexes, inputAmounts, mode.output().floatValue()));
            index++;
        }
    }

    public void loadResourceProductions(Map<String, ResourceProductionJson> resourceProductions, Map<String, ProductionType> productionTypes) {
        try {
            for(var resourceProductionEntry : resourceProductions.entrySet()) {
                String goodNameId = resourceProductionEntry.getKey();
                ProductionType productionType = productionTypes.get(resourceProductionEntry.getValue().baseType());
                boolean familyFarm = "type_rgo_farmers".equals(resourceProductionEntry.getValue().baseType());
                long rgoTypeId = this.ecsWorld.entity("rgo_" + goodNameId);
                EntityView rgoType = this.ecsWorld.obtainEntityView(rgoTypeId);
                rgoType.set(new ResourceGatheringType(
                    productionType.workforce(),
                    productionType.workerPopTypeIndexes()[0],
                    productionType.workerPopTypeIds()[0],
                    productionType.workerPopTypeRatios()[0],
                    productionType.workerPopTypeEffectMultipliers()[0],
                    productionType.workerPopTypeIndexes()[1],
                    productionType.workerPopTypeIds()[1],
                    productionType.workerPopTypeRatios()[1],
                    productionType.workerPopTypeEffectMultipliers()[1],
                    familyFarm ? RGO_ENDOWMENT_SHARE_FARMERS : RGO_ENDOWMENT_SHARE_LABOURERS,
                    familyFarm
                ));
            }
        } catch (Exception exception) {
            throw new RuntimeException(exception);
        }
    }
}
