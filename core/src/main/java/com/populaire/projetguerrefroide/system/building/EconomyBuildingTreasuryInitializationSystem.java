package com.populaire.projetguerrefroide.system.building;

import io.github.elebras1.flecs.EntityView;
import io.github.elebras1.flecs.Field;
import io.github.elebras1.flecs.Iter;
import io.github.elebras1.flecs.World;
import com.populaire.projetguerrefroide.component.*;
import com.populaire.projetguerrefroide.simulation.EcsConstants;

import static com.populaire.projetguerrefroide.simulation.Constants.DIVIDEND_RATE;
import static com.populaire.projetguerrefroide.simulation.Constants.FACTORY_TREASURY_BUFFER_DAYS;
import static com.populaire.projetguerrefroide.system.building.EconomyBuildingUtils.*;

public class EconomyBuildingTreasuryInitializationSystem {
    private final long stateOwnerTag;

    public EconomyBuildingTreasuryInitializationSystem(World ecsWorld, EcsConstants ecsConstants, long phaseId) {
        this.stateOwnerTag = ecsConstants.countryTag();
        ecsWorld.system("EconomyBuildingTreasuryInitializationSystem")
            .kind(phaseId)
            .with(Building.class)
            .with(EconomyBuilding.class)
            .with(EconomyBuildingType.class)
            .iter(this::initialize);
    }

    private void initialize(Iter iter) {
        long countryId = 0;
        CountryMarketView countryMarket = null;
        CountryLaborPolicyView countryLaborPolicy = null;
        CountryProductionPolicyView countryProductionPolicy = null;

        long regionId = 0;
        RegionInstanceView regionInstance = null;

        Field<Building> buildingField = iter.field(Building.class, 0);
        Field<EconomyBuilding> economyBuildingField = iter.field(EconomyBuilding.class, 1);
        EconomyBuildingTypeView buildingTypeData = iter.field(EconomyBuildingType.class, 2).getView(0);
        for (int i = 0; i < iter.count(); i++) {
            BuildingView building = buildingField.getMutView(i);
            if (building.parentId() != regionId) {
                regionId = building.parentId();
                regionInstance = iter.stage().obtainEntityView(regionId).getView(RegionInstance.class);
            }
            EconomyBuildingMutView economyBuilding = economyBuildingField.getMutView(i);

            if (building.countryId() != countryId) {
                countryId = building.countryId();
                EntityView country = iter.stage().obtainEntityView(countryId);
                countryMarket = country.getMutView(CountryMarket.class);
                countryLaborPolicy = country.getMutView(CountryLaborPolicy.class);
                countryProductionPolicy = country.getMutView(CountryProductionPolicy.class);
            }

            int level = building.size();
            float inputScale = inputScale(countryProductionPolicy, economyBuilding.equipment(), level, effectiveScale(economyBuilding, buildingTypeData, level));
            double dailyCost = inputCost(economyBuilding, countryMarket, inputScale)
                + wageBill(countryMarket, regionInstance, buildingTypeData, countryLaborPolicy.minWageFactor(),
                    administeredWage(economyBuilding, countryLaborPolicy, this.stateOwnerTag), economyBuilding.primaryWorkerAmount(), economyBuilding.secondaryWorkerAmount());
            economyBuilding.treasury(FACTORY_TREASURY_BUFFER_DAYS * dailyCost + Math.max(0f, economyBuilding.profit()) / DIVIDEND_RATE);
            economyBuilding.profitTrend(economyBuilding.profit());
        }
    }
}
