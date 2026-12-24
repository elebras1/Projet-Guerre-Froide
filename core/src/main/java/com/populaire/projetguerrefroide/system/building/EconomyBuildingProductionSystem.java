package com.populaire.projetguerrefroide.system.building;

import io.github.elebras1.flecs.*;
import com.populaire.projetguerrefroide.component.*;
import com.populaire.projetguerrefroide.simulation.EcsConstants;

import static com.populaire.projetguerrefroide.system.building.EconomyBuildingUtils.*;

public class EconomyBuildingProductionSystem {

    private final long stateOwnerTag;

    public EconomyBuildingProductionSystem(World ecsWorld, EcsConstants ecsConstants, long phaseId) {
        this.stateOwnerTag = ecsConstants.countryTag();
        ecsWorld.system("EconomyBuildingProductionSystem")
            .kind(phaseId)
            .with(EconomyBuilding.class)
            .with(Building.class)
            .with(EconomyBuildingType.class)
            .multiThreaded()
            .iter(this::produce);
    }

    private void produce(Iter iter) {
        long countryId = 0;
        CountryProductionPolicyView countryProductionPolicy = null;
        float factoryProductivity = 0f;

        long regionId = 0;
        RegionInstanceView regionInstance = null;

        Field<EconomyBuilding> economyBuildingField = iter.field(EconomyBuilding.class, 0);
        Field<Building> buildingField = iter.field(Building.class, 1);
        EconomyBuildingTypeView economyBuildingTypeData = iter.field(EconomyBuildingType.class, 2).getView(0);

        for (int i = 0; i < iter.count(); i++) {
            EconomyBuildingMutView economyBuilding = economyBuildingField.getMutView(i);
            BuildingView building = buildingField.getMutView(i);

            if (building.countryId() != countryId) {
                countryId = building.countryId();
                EntityView country = iter.stage().obtainEntityView(countryId);
                countryProductionPolicy = country.getMutView(CountryProductionPolicy.class);
                factoryProductivity = country.<CountryProductionTechnologyView>getView(CountryProductionTechnology.class).factoryProductivities(economyBuildingTypeData.typeIndex());
            }
            if (building.parentId() != regionId) {
                regionId = building.parentId();
                regionInstance = iter.stage().obtainEntityView(regionId).getView(RegionInstance.class);
            }

            int level = building.size();
            float effectiveScale = effectiveScale(economyBuilding, economyBuildingTypeData, level);
            float inputScale = inputScale(countryProductionPolicy, economyBuilding.equipment(), level, effectiveScale);

            float stockRatio = 1f;
            for (int g = 0; g < economyBuilding.activeInputGoodIndexesLength(); g++) {
                if (economyBuilding.activeInputGoodIndexes(g) < 0) {
                    break;
                }
                float need = inputScale * economyBuilding.activeInputAmounts(g);
                if (need > 0f) {
                    stockRatio = Math.min(stockRatio, economyBuilding.inputStocks(g) / need);
                }
            }

            for (int g = 0; g < economyBuilding.activeInputGoodIndexesLength(); g++) {
                if (economyBuilding.activeInputGoodIndexes(g) < 0) {
                    break;
                }
                float used = inputScale * economyBuilding.activeInputAmounts(g) * stockRatio;
                economyBuilding.inputStocks(g, Math.max(0f, economyBuilding.inputStocks(g) - used));
            }

            float secondaryFill = secondaryFill(economyBuilding, economyBuildingTypeData, level, effectiveScale);
            float outputScale = outputScale(countryProductionPolicy, economyBuilding.equipment(), factoryProductivity, economyBuildingTypeData, level, secondaryFill, effectiveScale) * (1f + managementBonus(economyBuilding, regionInstance, this.stateOwnerTag)) * (1f + infrastructureBonus(regionInstance));
            economyBuilding.production(economyBuildingTypeData.goodOutputAmount() * outputScale * stockRatio * economyBuilding.maintenanceState());
        }
    }
}
