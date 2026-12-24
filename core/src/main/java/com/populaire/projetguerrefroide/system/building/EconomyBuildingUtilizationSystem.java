package com.populaire.projetguerrefroide.system.building;

import io.github.elebras1.flecs.EntityView;
import io.github.elebras1.flecs.Field;
import io.github.elebras1.flecs.Iter;
import io.github.elebras1.flecs.World;
import com.populaire.projetguerrefroide.component.*;
import com.populaire.projetguerrefroide.simulation.EcsConstants;
import com.populaire.projetguerrefroide.system.market.MarketUtils;
import com.populaire.projetguerrefroide.system.modernization.ModernizationUtils;
import com.populaire.projetguerrefroide.system.plan.PlanUtils;

import static com.populaire.projetguerrefroide.simulation.Constants.*;
import static com.populaire.projetguerrefroide.system.building.EconomyBuildingUtils.*;
import static com.populaire.projetguerrefroide.system.building.OwnerUtils.ownerIndex;

public class EconomyBuildingUtilizationSystem {

    private final EcsConstants ecsConstants;
    private final long stateOwnerTag;

    public EconomyBuildingUtilizationSystem(World ecsWorld, EcsConstants ecsConstants, long phaseId) {
        this.ecsConstants = ecsConstants;
        this.stateOwnerTag = ecsConstants.countryTag();
        ecsWorld.system("EconomyBuildingUtilizationSystem")
            .kind(phaseId)
            .with(Building.class)
            .with(EconomyBuilding.class)
            .with(EconomyBuildingType.class)
            .with(ecsConstants.suspended()).optional()
            .multiThreaded()
            .iter(this::adjust);
    }

    private void adjust(Iter iter) {
        long countryId = 0;
        CountryMarketView countryMarket = null;
        CountryLaborPolicyView countryLaborPolicy = null;
        CountryProductionPolicyView countryProductionPolicy = null;
        float factoryProductivity = 0f;
        CountryBudgetView countryBudget = null;
        float technicalLevel = 0f;
        float lendingRate = 0f;
        float plannedRetooling = 0f;
        double machinePrice = 0.0;

        long regionId = 0;
        RegionInstanceView regionInstance = null;

        Field<Building> buildingField = iter.field(Building.class, 0);
        Field<EconomyBuilding> economyBuildingField = iter.field(EconomyBuilding.class, 1);
        EconomyBuildingTypeView buildingTypeData = iter.field(EconomyBuildingType.class, 2).getView(0);
        boolean ordered = iter.isSet(3);
        int goodIndex = buildingTypeData.goodOutputIndex();
        float stockDays = this.ecsConstants.localGoods()[goodIndex] ? 0f : this.ecsConstants.goodStockDays()[goodIndex];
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
                factoryProductivity = country.<CountryProductionTechnologyView>getView(CountryProductionTechnology.class).factoryProductivities(buildingTypeData.typeIndex());
                countryBudget = country.getView(CountryBudget.class);
                technicalLevel = country.<CountryModernizationView>getView(CountryModernization.class).technicalLevel();
                lendingRate = country.<CountryBankView>getView(CountryBank.class).lendingRate();
                plannedRetooling = country.<CountryPlanView>getView(CountryPlan.class).modernization();
                machinePrice = ModernizationUtils.machinePrice(buildingTypeData, countryMarket);
            }

            int level = building.size();
            double value = (double) economyBuilding.unitRevenue() * buildingTypeData.goodOutputAmount() * outputScale(countryProductionPolicy, economyBuilding.equipment(), factoryProductivity, buildingTypeData, level, 1f, level)
                * (1f + managementBonus(economyBuilding, regionInstance, this.stateOwnerTag)) * (1f + infrastructureBonus(regionInstance)) * economyBuilding.maintenanceState();
            float wageBill = wageBill(countryMarket, regionInstance, buildingTypeData, countryLaborPolicy.minWageFactor(),
                    administeredWage(economyBuilding, countryLaborPolicy, this.stateOwnerTag),
                    maxWorkers(buildingTypeData, level, buildingTypeData.primaryWorkerPopTypeRatio()),
                    maxWorkers(buildingTypeData, level, buildingTypeData.secondaryWorkerPopTypeRatio()));
            double costs = inputCost(economyBuilding, countryMarket, inputScale(countryProductionPolicy, economyBuilding.equipment(), level, level)) + wageBill
                + machinePrice * ModernizationUtils.wearScale(level, economyBuilding.equipment());
            economyBuilding.normalCost((float) costs);
            economyBuilding.fullOutput(buildingTypeData.goodOutputAmount() * outputScale(countryProductionPolicy, economyBuilding.equipment(), factoryProductivity, buildingTypeData, level, 1f, level)
                * (1f + managementBonus(economyBuilding, regionInstance, this.stateOwnerTag)) * (1f + infrastructureBonus(regionInstance)) * economyBuilding.maintenanceState());
            float unitMargin = costs > 0.0 ? (float) ((value - costs) / costs) : (value > 0.0 ? 1f : 0f);
            if (economyBuilding.markup() <= 0f) {
                economyBuilding.markup(Math.max(BASE_MARKUP, unitMargin));
            }
            economyBuilding.unitMargin(unitMargin);
            float coveredMargin = unitMargin < 0f ? unitMargin * (1f - countryProductionPolicy.industrySubsidyRate()) : unitMargin;
            economyBuilding.lossDays(coveredMargin < 0f ? economyBuilding.lossDays() + 1 : 0);
            int owner = ownerIndex(economyBuilding.ownerTagId(), this.ecsConstants);
            if (owner != STATE_OWNER) {
                if (economyBuilding.suspended()) {
                    if (unitMargin > 0f) {
                        economyBuilding.suspended(false);
                        economyBuilding.suspendedDays(0);
                    } else {
                        economyBuilding.suspendedDays(economyBuilding.suspendedDays() + 1);
                    }
                } else if (economyBuilding.lossDays() >= FACTORY_LOSS_SUSPENSION_DAYS && (owner == CAPITALIST_OWNER || economyBuilding.treasury() <= 0.0)) {
                    economyBuilding.suspended(true);
                    economyBuilding.suspendedDays(0);
                }
            }
            if (ordered || economyBuilding.suspended()) {
                economyBuilding.utilization(0f);
                economyBuilding.retoolingRate(0f);
                continue;
            }
            float signal;
            if (coveredMargin < 0f && !(economyBuilding.ownerTagId() == this.stateOwnerTag && countryMarket.treasury() > countryBudget.targetTreasury())) {
                signal = Math.clamp(coveredMargin, -1f, 1f);
            } else {
                signal = Math.clamp(FACTORY_CLEARING_GAIN * MarketUtils.stockedClearingGap(countryMarket, goodIndex, stockDays), -1f, 1f);
            }
            float utilization = economyBuilding.utilization() + FACTORY_UTILIZATION_RATE * signal;
            boolean planned = economyBuilding.ownerTagId() == this.stateOwnerTag && PlanUtils.planned(countryProductionPolicy);
            float retoolingRate = economyBuilding.retoolingRate();
            float maximum = 1f - ModernizationUtils.stoppedShare(planned ? retoolingRate : ModernizationUtils.wearRetooling(retoolingRate), buildingTypeData.time());
            float minimum = planned ? Math.min(maximum, PLANNED_MINIMUM_UTILIZATION * countryProductionPolicy.centralPlanning()) : 0f;
            economyBuilding.utilization(Math.clamp(utilization, minimum, maximum));
            economyBuilding.retoolingRate(planned ? plannedRetooling : ModernizationUtils.profitableRetooling(economyBuilding.equipment(), technicalLevel,
                wageBill / level * DAYS_PER_YEAR, machinePrice, lendingRate, economyBuilding.utilization(), buildingTypeData.time()));
        }
    }
}
