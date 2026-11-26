package com.populaire.projetguerrefroide.system.building;

import io.github.elebras1.flecs.EntityView;
import io.github.elebras1.flecs.World;
import com.populaire.projetguerrefroide.component.Building;
import com.populaire.projetguerrefroide.component.BuildingView;
import com.populaire.projetguerrefroide.component.CountryInvestment;
import com.populaire.projetguerrefroide.component.CountryInvestmentMutView;
import com.populaire.projetguerrefroide.component.CountryLaborPolicyView;
import com.populaire.projetguerrefroide.component.CountryMarket;
import com.populaire.projetguerrefroide.component.CountryMarketMutView;
import com.populaire.projetguerrefroide.component.CountryMarketView;
import com.populaire.projetguerrefroide.component.CountryProductionPolicyView;
import com.populaire.projetguerrefroide.component.CountryProductionTechnologyView;
import com.populaire.projetguerrefroide.component.EconomyBuilding;
import com.populaire.projetguerrefroide.component.EconomyBuildingMutView;
import com.populaire.projetguerrefroide.component.EconomyBuildingTypeView;
import com.populaire.projetguerrefroide.component.EconomyBuildingView;
import com.populaire.projetguerrefroide.component.RegionInstanceView;
import com.populaire.projetguerrefroide.simulation.EcsConstants;

import static com.populaire.projetguerrefroide.simulation.Constants.DAYS_PER_YEAR;
import static com.populaire.projetguerrefroide.simulation.Constants.FACTORY_MAINTENANCE_RATE;
import static com.populaire.projetguerrefroide.simulation.Constants.MAX_GOODS;
import static com.populaire.projetguerrefroide.simulation.Constants.NEEDS_SCALING_FACTOR;

public class EconomyBuildingUtils {

    public static EconomyBuilding newEconomyBuilding(EconomyBuildingTypeView buildingType, boolean advancedRecipe, long ownerTagId) {
        int[] activeInputGoodIndexes = new int[MAX_GOODS];
        float[] activeInputAmounts = new float[MAX_GOODS];
        for (int g = 0; g < MAX_GOODS; g++) {
            activeInputGoodIndexes[g] = advancedRecipe ? buildingType.advancedGoodInputIndexes(g) : buildingType.goodInputIndexes(g);
            activeInputAmounts[g] = advancedRecipe ? buildingType.advancedGoodInputAmounts(g) : buildingType.goodInputAmounts(g);
        }
        return new EconomyBuilding(ownerTagId, 0f, 1f, 0f, 0f, 0f, 0f, 0f, 0d, 0, 0, 0f, 0f, new float[MAX_GOODS], new float[MAX_GOODS], activeInputGoodIndexes, activeInputAmounts, new float[MAX_GOODS], 0f, 1f, 0f, 0f, 0f, advancedRecipe, 0, 0, false);
    }

    public static void releaseAssets(World world, EcsConstants ecsConstants, long buildingId) {
        EntityView building = world.obtainEntityView(buildingId);
        if (!building.has(EconomyBuilding.class)) {
            return;
        }
        BuildingView buildingData = building.getView(Building.class);
        EconomyBuildingMutView economyBuilding = building.getMutView(EconomyBuilding.class);
        EntityView country = world.obtainEntityView(buildingData.countryId());
        CountryInvestmentMutView countryInvestment = country.getMutView(CountryInvestment.class);
        CountryMarketMutView countryMarket = country.getMutView(CountryMarket.class);
        int owner = OwnerUtils.ownerIndex(economyBuilding.ownerTagId(), ecsConstants);
        countryInvestment.funds(owner, countryInvestment.funds(owner) + economyBuilding.treasury());
        economyBuilding.treasury(0d);
        for (int slot = 0; slot < economyBuilding.activeInputGoodIndexesLength(); slot++) {
            int goodIndex = economyBuilding.activeInputGoodIndexes(slot);
            if (goodIndex < 0) {
                break;
            }
            float stock = economyBuilding.inputStocks(slot);
            countryMarket.goodStocks(goodIndex, countryMarket.goodStocks(goodIndex) + stock);
            countryMarket.goodReturnedAmounts(goodIndex, countryMarket.goodReturnedAmounts(goodIndex) + stock);
            economyBuilding.inputStocks(slot, 0f);
        }
    }

    public static float throughput(CountryProductionPolicyView productionPolicy, int level) {
        return 1f + Math.min(productionPolicy.maximumEconomyScaleFactor(), level * 0.01f);
    }

    public static float maxWorkers(EconomyBuildingTypeView buildingType, int level, float popTypeRatio) {
        return level * buildingType.workforce() * popTypeRatio;
    }

    public static float effectiveScale(EconomyBuildingView economyBuilding, EconomyBuildingTypeView buildingType, int level) {
        float maxPrimary = maxWorkers(buildingType, level, buildingType.primaryWorkerPopTypeRatio());
        float primaryRatio = economyBuilding.primaryWorkerAmount() / Math.max(1f, maxPrimary);
        return Math.min(economyBuilding.utilization() * level, primaryRatio * level);
    }

    public static float inputScale(CountryProductionPolicyView productionPolicy, int level, float effectiveScale) {
        return (1f + productionPolicy.factoryInputModifier()) * throughput(productionPolicy, level) * effectiveScale;
    }

    public static float secondaryFill(EconomyBuildingView economyBuilding, EconomyBuildingTypeView buildingType, int level, float effectiveScale) {
        float needed = maxWorkers(buildingType, level, buildingType.secondaryWorkerPopTypeRatio()) * effectiveScale / Math.max(1, level);
        return needed > 0f ? Math.min(1f, economyBuilding.secondaryWorkerAmount() / needed) : 0f;
    }

    public static float staffingFactor(EconomyBuildingTypeView buildingType, float secondaryFill) {
        if (buildingType.secondaryWorkerPopTypeRatio() <= 0f) {
            return 1f;
        }
        return 1f + (buildingType.secondaryWorkerEffectMultiplier() - 1f) * (2f * secondaryFill - 1f);
    }

    public static float outputScale(CountryProductionPolicyView productionPolicy, float productivity, EconomyBuildingTypeView buildingType, int level, float secondaryFill, float effectiveScale) {
        return throughput(productionPolicy, level) * (1f + productionPolicy.factoryOutputModifier() + productivity) * staffingFactor(buildingType, secondaryFill) * effectiveScale;
    }

    public static float infrastructureBonus(RegionInstanceView regionInstance) {
        return regionInstance.provinceCount() > 0 ? regionInstance.infrastructureBonusSum() / regionInstance.provinceCount() : 0f;
    }

    public static float managementBonus(EconomyBuildingView economyBuilding, RegionInstanceView regionInstance, long stateOwnerTag) {
        return economyBuilding.ownerTagId() == stateOwnerTag ? regionInstance.managementOutputBonus() : 0f;
    }

    public static float maintenanceScale(int level) {
        return level * FACTORY_MAINTENANCE_RATE / DAYS_PER_YEAR;
    }

    public static double maintenanceCost(EconomyBuildingTypeView buildingType, CountryMarketView countryMarket, int level) {
        float maintenanceScale = maintenanceScale(level);
        double cost = 0.0;
        for (int k = 0; k < buildingType.goodCostIndexesLength(); k++) {
            int goodIndex = buildingType.goodCostIndexes(k);
            if (goodIndex < 0) {
                break;
            }
            cost += (double) maintenanceScale * buildingType.goodCostAmounts(k) * countryMarket.goodBudgetPrices(goodIndex);
        }
        return cost;
    }

    public static double inputCost(EconomyBuildingView economyBuilding, CountryMarketView countryMarket, float inputScale) {
        double cost = 0.0;
        for (int g = 0; g < economyBuilding.activeInputGoodIndexesLength(); g++) {
            int goodIndex = economyBuilding.activeInputGoodIndexes(g);
            if (goodIndex < 0) {
                break;
            }
            cost += (double) inputScale * economyBuilding.activeInputAmounts(g) * countryMarket.goodBudgetPrices(goodIndex);
        }
        return cost;
    }

    public static double recipeCost(EconomyBuildingTypeView buildingType, boolean advanced, CountryMarketView countryMarket) {
        double cost = 0.0;
        for (int g = 0; g < MAX_GOODS; g++) {
            int goodIndex = advanced ? buildingType.advancedGoodInputIndexes(g) : buildingType.goodInputIndexes(g);
            if (goodIndex < 0) {
                break;
            }
            float amount = advanced ? buildingType.advancedGoodInputAmounts(g) : buildingType.goodInputAmounts(g);
            cost += (double) amount * countryMarket.goodBudgetPrices(goodIndex);
        }
        return cost;
    }

    public static boolean chooseAdvancedRecipe(EconomyBuildingTypeView buildingType, CountryProductionTechnologyView production, CountryMarketView countryMarket) {
        return buildingType.advancedGoodInputIndexes(0) >= 0
            && production.advancedRecipes(buildingType.typeIndex())
            && recipeCost(buildingType, true, countryMarket) < recipeCost(buildingType, false, countryMarket);
    }

    public static float wagePerUnit(CountryMarketView countryMarket, RegionInstanceView regionInstance, int popTypeIndex, float minWageFactor) {
        return wagePerUnit(countryMarket, regionInstance, popTypeIndex, minWageFactor, 0f);
    }

    public static float wagePerUnit(CountryMarketView countryMarket, RegionInstanceView regionInstance, int popTypeIndex, float minWageFactor, float administeredScale) {
        float minimumWage = countryMarket.wageCostsByPopType(popTypeIndex) * (1f + minWageFactor);
        return administeredScale > 0f ? minimumWage * administeredScale : minimumWage * (1f + regionInstance.wagePremiumByPopType(popTypeIndex));
    }

    public static float administeredWage(EconomyBuildingView economyBuilding, CountryLaborPolicyView laborPolicy, long stateOwnerTag) {
        return economyBuilding.ownerTagId() == stateOwnerTag ? laborPolicy.administeredWages() : 0f;
    }

    public static float wageBill(CountryMarketView countryMarket, RegionInstanceView regionInstance, EconomyBuildingTypeView buildingType, float minWageFactor, float administered, float primaryWorkers, float secondaryWorkers) {
        return (wagePerUnit(countryMarket, regionInstance, buildingType.primaryWorkerPopTypeIndex(), minWageFactor, administered) * primaryWorkers
            + wagePerUnit(countryMarket, regionInstance, buildingType.secondaryWorkerPopTypeIndex(), minWageFactor, administered) * secondaryWorkers) / NEEDS_SCALING_FACTOR;
    }
}
