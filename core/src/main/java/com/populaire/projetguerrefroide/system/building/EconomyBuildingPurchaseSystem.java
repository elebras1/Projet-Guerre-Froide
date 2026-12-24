package com.populaire.projetguerrefroide.system.building;

import io.github.elebras1.flecs.EntityView;
import io.github.elebras1.flecs.Field;
import io.github.elebras1.flecs.Iter;
import io.github.elebras1.flecs.World;
import com.populaire.projetguerrefroide.component.*;
import com.populaire.projetguerrefroide.simulation.EcsConstants;
import com.populaire.projetguerrefroide.system.market.MarketUtils;
import com.populaire.projetguerrefroide.system.modernization.ModernizationUtils;

import static com.populaire.projetguerrefroide.simulation.Constants.*;

public class EconomyBuildingPurchaseSystem {

    private final EcsConstants ecsConstants;

    public EconomyBuildingPurchaseSystem(World ecsWorld, EcsConstants ecsConstants, long phaseId) {
        this.ecsConstants = ecsConstants;
        ecsWorld.system("EconomyBuildingPurchaseSystem")
            .kind(phaseId)
            .with(Building.class)
            .with(EconomyBuilding.class)
            .with(EconomyBuildingType.class)
            .iter(this::purchase);
    }

    private void purchase(Iter iter) {
        long countryId = 0;
        CountryMarketMutView countryMarket = null;
        CountryModernizationMutView countryModernization = null;
        float factoryProductivity = 0f;
        EconomyCalendarView calendar = iter.stage().obtainEntityView(this.ecsConstants.economyCalendar()).getView(EconomyCalendar.class);
        float year = calendar.startYear() + calendar.day() / DAYS_PER_YEAR;
        Field<Building> buildingField = iter.field(Building.class, 0);
        Field<EconomyBuilding> economyBuildingField = iter.field(EconomyBuilding.class, 1);
        EconomyBuildingTypeView buildingType = iter.field(EconomyBuildingType.class, 2).getView(0);
        for (int i = 0; i < iter.count(); i++) {
            BuildingView building = buildingField.getMutView(i);
            EconomyBuildingMutView economyBuilding = economyBuildingField.getMutView(i);

            if (building.countryId() != countryId) {
                countryId = building.countryId();
                EntityView country = iter.stage().obtainEntityView(countryId);
                countryMarket = country.getMutView(CountryMarket.class);
                countryModernization = country.getMutView(CountryModernization.class);
                factoryProductivity = country.<CountryProductionTechnologyView>getView(CountryProductionTechnology.class).factoryProductivities(buildingType.typeIndex());
            }

            double paid = 0.0;
            for (int g = 0; g < economyBuilding.activeInputGoodIndexesLength(); g++) {
                int goodIndex = economyBuilding.activeInputGoodIndexes(g);
                if (goodIndex < 0) {
                    break;
                }
                float demand = countryMarket.goodDemandAmounts(goodIndex);
                if (demand <= 0f) {
                    continue;
                }
                float delivered = economyBuilding.goodInputDemandAmounts(g) * MarketUtils.deliveredShare(countryMarket, goodIndex, false);
                double cost = (double) delivered * countryMarket.goodPrices(goodIndex);
                economyBuilding.inputStocks(g, economyBuilding.inputStocks(g) + delivered);
                countryMarket.goodRevenues(goodIndex, countryMarket.goodRevenues(goodIndex) + cost);
                paid += cost;
            }
            float retoolingRate = economyBuilding.retoolingRate();
            float technicalLevel = countryModernization.technicalLevel();
            double maintenancePaid = 0.0;
            double machinePrice = ModernizationUtils.machinePrice(buildingType, countryMarket);
            double deliveredValue = 0.0;
            for (int k = 0; k < buildingType.goodCostIndexesLength(); k++) {
                int goodIndex = buildingType.goodCostIndexes(k);
                if (goodIndex < 0) {
                    break;
                }
                float price = countryMarket.goodBudgetPrices(goodIndex);
                float demand = countryMarket.goodDemandAmounts(goodIndex);
                if (demand <= 0f) {
                    continue;
                }
                float delivered = economyBuilding.maintenanceDemandAmounts(k) * MarketUtils.deliveredShare(countryMarket, goodIndex, true);
                double cost = (double) delivered * countryMarket.goodPrices(goodIndex);
                countryMarket.goodRevenues(goodIndex, countryMarket.goodRevenues(goodIndex) + cost);
                maintenancePaid += cost;
                deliveredValue += (double) delivered * price;
            }
            double wearValue = ModernizationUtils.wearScale(building.size(), economyBuilding.equipment()) * machinePrice;
            double retoolingValue = ModernizationUtils.retoolingScale(building.size(), economyBuilding.equipment(), technicalLevel, retoolingRate) * machinePrice;
            float served = wearValue > 0.0 ? (float) Math.min(1.0, deliveredValue / wearValue) : 1f;
            if (retoolingValue > 0.0) {
                float deliveredRate = (float) (retoolingRate * Math.clamp((deliveredValue - wearValue) / retoolingValue, 0.0, 1.0));
                ModernizationUtils.install(economyBuilding, deliveredRate / DAYS_PER_YEAR, technicalLevel, year);
                economyBuilding.retoolingRate(deliveredRate);
            }
            double capital = building.size() * machinePrice;
            countryModernization.capital(countryModernization.capital() + capital);
            countryModernization.equipmentCapital(countryModernization.equipmentCapital() + capital * economyBuilding.equipment());
            countryModernization.usedCapital(countryModernization.usedCapital() + capital * economyBuilding.utilization());
            countryModernization.efficientCapital(countryModernization.efficientCapital() + capital * (1f + factoryProductivity));
            economyBuilding.maintenancePaid((float) (deliveredValue > wearValue ? maintenancePaid * wearValue / deliveredValue : maintenancePaid));
            economyBuilding.maintenanceState(economyBuilding.maintenanceState() + (served - economyBuilding.maintenanceState()) * FACTORY_MAINTENANCE_RATE / DAYS_PER_YEAR);
            economyBuilding.treasury(economyBuilding.treasury() - paid - maintenancePaid);
        }
    }
}
