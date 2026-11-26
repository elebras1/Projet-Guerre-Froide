package com.populaire.projetguerrefroide.system.building;

import io.github.elebras1.flecs.EntityView;
import io.github.elebras1.flecs.Field;
import io.github.elebras1.flecs.Iter;
import io.github.elebras1.flecs.World;
import com.populaire.projetguerrefroide.component.*;
import com.populaire.projetguerrefroide.system.market.MarketUtils;

import static com.populaire.projetguerrefroide.simulation.Constants.*;
import static com.populaire.projetguerrefroide.system.building.EconomyBuildingUtils.maintenanceScale;

public class EconomyBuildingPurchaseSystem {

    public EconomyBuildingPurchaseSystem(World ecsWorld, long phaseId) {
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
            float maintenanceScale = maintenanceScale(building.size());
            double maintenancePaid = 0.0;
            double neededValue = 0.0;
            double deliveredValue = 0.0;
            for (int k = 0; k < buildingType.goodCostIndexesLength(); k++) {
                int goodIndex = buildingType.goodCostIndexes(k);
                if (goodIndex < 0) {
                    break;
                }
                float price = countryMarket.goodBudgetPrices(goodIndex);
                neededValue += (double) maintenanceScale * buildingType.goodCostAmounts(k) * price;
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
            float served = neededValue > 0.0 ? (float) Math.min(1.0, deliveredValue / neededValue) : 1f;
            economyBuilding.maintenancePaid((float) maintenancePaid);
            economyBuilding.maintenanceState(economyBuilding.maintenanceState() + (served - economyBuilding.maintenanceState()) * FACTORY_MAINTENANCE_RATE / DAYS_PER_YEAR);
            economyBuilding.treasury(economyBuilding.treasury() - paid - maintenancePaid);
        }
    }
}
