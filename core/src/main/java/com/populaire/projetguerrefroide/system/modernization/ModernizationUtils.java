package com.populaire.projetguerrefroide.system.modernization;

import com.populaire.projetguerrefroide.component.CountryMarketView;
import com.populaire.projetguerrefroide.component.CountryTechnologyView;
import com.populaire.projetguerrefroide.component.EconomyBuildingMutView;
import com.populaire.projetguerrefroide.component.EconomyBuildingTypeView;
import com.populaire.projetguerrefroide.simulation.EcsConstants;

import static com.populaire.projetguerrefroide.simulation.Constants.*;

public final class ModernizationUtils {

    private ModernizationUtils() {
    }

    public static double technicalProgress(EcsConstants ecsConstants, CountryTechnologyView countryTechnology) {
        int[] technologyTrees = ecsConstants.technologyTrees();
        int acquired = 0;
        for (int t = 0; t < ecsConstants.technologyCount(); t++) {
            if (technologyTrees[t] == TECHNOLOGY_TREE_PRODUCTION && countryTechnology.acquired(t)) {
                acquired++;
            }
        }
        return Math.pow(1.0 + INDUSTRIAL_PROGRESS_PER_TECHNOLOGY, acquired);
    }

    public static float usableLevel(float startProductivity, double technicalProgress, float literacy) {
        return (float) (startProductivity + literacy * Math.max(0.0, technicalProgress - startProductivity));
    }

    public static float oldestEquipment(float equipment, float technicalLevel) {
        return equipment * equipment / Math.max(equipment, technicalLevel);
    }

    public static float startMachineYear(float startYear) {
        return startYear - 0.5f / FACTORY_MAINTENANCE_RATE;
    }

    public static float wearRetooling(float retoolingRate) {
        return Math.min(retoolingRate, FACTORY_MAINTENANCE_RATE);
    }

    public static float earlyRetooling(float retoolingRate) {
        return Math.max(0f, retoolingRate - FACTORY_MAINTENANCE_RATE);
    }

    public static float wearScale(int level, float equipment) {
        return level * FACTORY_MAINTENANCE_RATE * equipment / DAYS_PER_YEAR;
    }

    public static float retoolingScale(int level, float equipment, float technicalLevel, float retoolingRate) {
        return level * (wearRetooling(retoolingRate) * Math.max(0f, technicalLevel - equipment) + earlyRetooling(retoolingRate) * technicalLevel) / DAYS_PER_YEAR;
    }

    public static float affordableRetooling(int level, float equipment, float technicalLevel, float retoolingRate, double machinePrice, double funds) {
        if (retoolingScale(level, equipment, technicalLevel, retoolingRate) * machinePrice <= funds) {
            return retoolingRate;
        }
        float wearRate = wearRetooling(retoolingRate);
        double wearCost = retoolingScale(level, equipment, technicalLevel, wearRate) * machinePrice;
        if (funds < wearCost) {
            return (float) (wearRate * funds / wearCost);
        }
        return wearRate + (float) ((funds - wearCost) * DAYS_PER_YEAR / (level * technicalLevel * machinePrice));
    }

    public static float stoppedShare(float retoolingRate, int constructionDays) {
        return Math.min(1f, retoolingRate * constructionDays / DAYS_PER_YEAR);
    }

    public static float profitableRetooling(float equipment, float technicalLevel, double yearlyWages, double machinePrice, float lendingRate, float utilization, int constructionDays) {
        if (technicalLevel <= equipment || machinePrice <= 0.0) {
            return 0f;
        }
        float oldest = oldestEquipment(equipment, technicalLevel);
        double savedWages = yearlyWages * (1.0 - oldest / technicalLevel);
        if (savedWages <= (lendingRate + FACTORY_MAINTENANCE_RATE) * machinePrice * oldest) {
            return FACTORY_MAINTENANCE_RATE;
        }
        return FACTORY_MAINTENANCE_RATE + (1f - utilization) * DAYS_PER_YEAR / Math.max(1, constructionDays);
    }

    public static float expectedGain(float equipmentShare, float retoolingRate, float years) {
        if (equipmentShare <= 0f) {
            return 0f;
        }
        double catchUp = Math.tanh(retoolingRate * years);
        return (float) ((1.0 / equipmentShare - equipmentShare) * catchUp / (1.0 + equipmentShare * catchUp));
    }

    public static double machinePrice(EconomyBuildingTypeView buildingType, CountryMarketView countryMarket) {
        double price = 0.0;
        for (int k = 0; k < buildingType.goodCostIndexesLength(); k++) {
            int goodIndex = buildingType.goodCostIndexes(k);
            if (goodIndex < 0) {
                break;
            }
            price += (double) buildingType.goodCostAmounts(k) * countryMarket.goodBudgetPrices(goodIndex);
        }
        return price;
    }

    public static void expand(EconomyBuildingMutView economyBuilding, float share, float technicalLevel, float year) {
        economyBuilding.equipment(economyBuilding.equipment() + (Math.max(technicalLevel, economyBuilding.equipment()) - economyBuilding.equipment()) * share);
        economyBuilding.machineYear(economyBuilding.machineYear() + (year - economyBuilding.machineYear()) * share);
    }

    public static void install(EconomyBuildingMutView economyBuilding, float share, float technicalLevel, float year) {
        float equipment = economyBuilding.equipment();
        economyBuilding.equipment(equipment + (Math.max(technicalLevel, equipment) - oldestEquipment(equipment, technicalLevel)) * share);
        economyBuilding.machineYear(economyBuilding.machineYear() + 2f * (year - economyBuilding.machineYear()) * share);
    }
}
