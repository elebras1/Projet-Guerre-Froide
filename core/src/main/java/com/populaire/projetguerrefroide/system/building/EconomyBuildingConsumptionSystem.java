package com.populaire.projetguerrefroide.system.building;

import io.github.elebras1.flecs.*;
import com.populaire.projetguerrefroide.component.*;
import com.populaire.projetguerrefroide.system.modernization.ModernizationUtils;

import static com.populaire.projetguerrefroide.simulation.Constants.INPUT_STOCK_DAYS;
import static com.populaire.projetguerrefroide.simulation.Constants.MODERNIZATION_CASH_RESERVE_DAYS;
import static com.populaire.projetguerrefroide.system.building.EconomyBuildingUtils.*;

public class EconomyBuildingConsumptionSystem {

    public EconomyBuildingConsumptionSystem(World ecsWorld, long phaseId) {
        ecsWorld.system("EconomyBuildingConsumptionSystem")
            .kind(phaseId)
            .with(Building.class)
            .with(EconomyBuilding.class)
            .with(EconomyBuildingType.class)
            .iter(this::consume);
    }

    private void consume(Iter iter) {
        long countryId = 0;
        CountryMarketMutView countryMarket = null;
        CountryProductionPolicyView countryProductionPolicy = null;
        CountryModernizationView countryModernization = null;
        Field<Building> buildingField = iter.field(Building.class, 0);
        Field<EconomyBuilding> economyBuildingField = iter.field(EconomyBuilding.class, 1);
        EconomyBuildingTypeView economyBuildingTypeData = iter.field(EconomyBuildingType.class, 2).getView(0);

        for (int i = 0; i < iter.count(); i++) {
            BuildingView building = buildingField.getMutView(i);
            EconomyBuildingMutView economyBuilding = economyBuildingField.getMutView(i);

            if (building.countryId() != countryId) {
                countryId = building.countryId();
                EntityView country = iter.stage().obtainEntityView(countryId);
                countryMarket = country.getMutView(CountryMarket.class);
                countryProductionPolicy = country.getMutView(CountryProductionPolicy.class);
                countryModernization = country.getView(CountryModernization.class);
            }

            int level = building.size();
            float inputScale = inputScale(countryProductionPolicy, economyBuilding.equipment(), level, effectiveScale(economyBuilding, economyBuildingTypeData, level));
            double budgetCost = 0.0;
            for (int g = 0; g < economyBuilding.activeInputGoodIndexesLength(); g++) {
                int goodIndex = economyBuilding.activeInputGoodIndexes(g);
                if (goodIndex < 0) {
                    break;
                }
                float need = inputScale * economyBuilding.activeInputAmounts(g);
                float purchase = Math.max(0f, need + (INPUT_STOCK_DAYS * need - economyBuilding.inputStocks(g)) / INPUT_STOCK_DAYS);
                economyBuilding.goodInputDemandAmounts(g, purchase);
                budgetCost += (double) purchase * countryMarket.goodBudgetPrices(goodIndex);
            }
            float technicalLevel = countryModernization.technicalLevel();
            float wearScale = ModernizationUtils.wearScale(level, economyBuilding.equipment());
            double machinePrice = ModernizationUtils.machinePrice(economyBuildingTypeData, countryMarket);
            budgetCost += wearScale * machinePrice;
            double available = Math.max(0.0, economyBuilding.treasury());
            economyBuilding.retoolingRate(ModernizationUtils.affordableRetooling(level, economyBuilding.equipment(), technicalLevel, economyBuilding.retoolingRate(), machinePrice,
                Math.max(0.0, available - MODERNIZATION_CASH_RESERVE_DAYS * budgetCost)));
            float retoolingScale = ModernizationUtils.retoolingScale(level, economyBuilding.equipment(), technicalLevel, economyBuilding.retoolingRate());
            float budgetRatio = budgetCost > available ? (float) (available / budgetCost) : 1f;

            for (int g = 0; g < economyBuilding.activeInputGoodIndexesLength(); g++) {
                int goodIndex = economyBuilding.activeInputGoodIndexes(g);
                if (goodIndex < 0) {
                    break;
                }
                float demand = economyBuilding.goodInputDemandAmounts(g) * budgetRatio;
                economyBuilding.goodInputDemandAmounts(g, demand);
                countryMarket.goodDemandAmounts(goodIndex, countryMarket.goodDemandAmounts(goodIndex) + demand);
            }
            for (int k = 0; k < economyBuildingTypeData.goodCostIndexesLength(); k++) {
                int goodIndex = economyBuildingTypeData.goodCostIndexes(k);
                if (goodIndex < 0) {
                    break;
                }
                float demand = economyBuildingTypeData.goodCostAmounts(k) * (wearScale * budgetRatio + retoolingScale);
                economyBuilding.maintenanceDemandAmounts(k, demand);
                countryMarket.goodDemandAmounts(goodIndex, countryMarket.goodDemandAmounts(goodIndex) + demand);
                countryMarket.goodDeferrableDemandAmounts(goodIndex, countryMarket.goodDeferrableDemandAmounts(goodIndex) + demand);
            }
        }
    }
}
