package com.populaire.projetguerrefroide.system.building;

import io.github.elebras1.flecs.EntityView;
import io.github.elebras1.flecs.Field;
import io.github.elebras1.flecs.Iter;
import io.github.elebras1.flecs.World;
import com.populaire.projetguerrefroide.component.*;
import com.populaire.projetguerrefroide.simulation.EcsConstants;
import com.populaire.projetguerrefroide.system.state.BankUtils;

import static com.populaire.projetguerrefroide.simulation.Constants.*;
import static com.populaire.projetguerrefroide.system.building.EconomyBuildingUtils.*;
import static com.populaire.projetguerrefroide.system.building.OwnerUtils.ownerIndex;

public class EconomyBuildingWorkingCapitalSystem {

    private final EcsConstants ecsConstants;

    public EconomyBuildingWorkingCapitalSystem(World ecsWorld, EcsConstants ecsConstants, long phaseId) {
        this.ecsConstants = ecsConstants;
        ecsWorld.system("EconomyBuildingWorkingCapitalSystem")
            .kind(phaseId)
            .with(Building.class)
            .with(EconomyBuilding.class)
            .with(EconomyBuildingType.class)
            .iter(this::finance);
    }

    private void finance(Iter iter) {
        long countryId = 0;
        CountryMarketMutView countryMarket = null;
        CountryLaborPolicyView countryLaborPolicy = null;
        CountryProductionPolicyView countryProductionPolicy = null;
        CountryInvestmentMutView countryInvestment = null;
        CountryBudgetView countryBudget = null;
        CountryBankMutView countryBank = null;

        long regionId = 0;
        RegionInstanceView regionInstance = null;

        Field<Building> buildingField = iter.field(Building.class, 0);
        Field<EconomyBuilding> economyBuildingField = iter.field(EconomyBuilding.class, 1);
        EconomyBuildingTypeView buildingTypeData = iter.field(EconomyBuildingType.class, 2).getView(0);

        for (int i = 0; i < iter.count(); i++) {
            EconomyBuildingMutView economyBuilding = economyBuildingField.getMutView(i);
            int owner = ownerIndex(economyBuilding.ownerTagId(), this.ecsConstants);
            if ((owner != STATE_OWNER && economyBuilding.unitMargin() <= 0f) || economyBuilding.utilization() <= 0f) {
                continue;
            }
            BuildingView building = buildingField.getMutView(i);
            if (building.parentId() != regionId) {
                regionId = building.parentId();
                regionInstance = iter.stage().obtainEntityView(regionId).getView(RegionInstance.class);
            }
            if (building.countryId() != countryId) {
                countryId = building.countryId();
                EntityView country = iter.stage().obtainEntityView(countryId);
                countryMarket = country.getMutView(CountryMarket.class);
                countryLaborPolicy = country.getMutView(CountryLaborPolicy.class);
                countryProductionPolicy = country.getMutView(CountryProductionPolicy.class);
                countryInvestment = country.getMutView(CountryInvestment.class);
                countryBudget = country.getMutView(CountryBudget.class);
                countryBank = country.getMutView(CountryBank.class);
            }

            int level = building.size();
            float utilization = economyBuilding.utilization();
            double dailyCost = inputCost(economyBuilding, countryMarket, inputScale(countryProductionPolicy, economyBuilding.equipment(), level, utilization * level))
                + wageBill(countryMarket, regionInstance, buildingTypeData, countryLaborPolicy.minWageFactor(),
                    administeredWage(economyBuilding, countryLaborPolicy, this.ecsConstants.countryTag()),
                    utilization * maxWorkers(buildingTypeData, level, buildingTypeData.primaryWorkerPopTypeRatio()),
                    utilization * maxWorkers(buildingTypeData, level, buildingTypeData.secondaryWorkerPopTypeRatio()));
            if (economyBuilding.treasury() >= dailyCost) {
                continue;
            }

            double need = FACTORY_TREASURY_BUFFER_DAYS * dailyCost - economyBuilding.treasury();
            if (owner != STATE_OWNER && need > Math.max(0.0, countryInvestment.funds(owner))) {
                double loan = Math.min(need - Math.max(0.0, countryInvestment.funds(owner)), BankUtils.privateCreditHeadroom(countryBank, owner));
                if (loan > 0.0) {
                    BankUtils.draw(countryBank, loan);
                    countryBank.loans(owner, countryBank.loans(owner) + loan);
                    countryBank.borrowed(owner, countryBank.borrowed(owner) + loan);
                    countryBank.workingCapitalBorrowed(owner, countryBank.workingCapitalBorrowed(owner) + loan);
                    countryInvestment.funds(owner, countryInvestment.funds(owner) + loan);
                }
            }
            double available = owner == STATE_OWNER
                ? countryMarket.treasury() - countryBudget.reservedNeeds()
                : countryInvestment.funds(owner);
            double transfer = Math.min(need, Math.max(0.0, available));
            if (transfer <= 0.0) {
                continue;
            }
            if (owner == STATE_OWNER) {
                countryMarket.treasury(countryMarket.treasury() - transfer);
            } else {
                countryInvestment.funds(owner, countryInvestment.funds(owner) - transfer);
            }
            economyBuilding.treasury(economyBuilding.treasury() + transfer);
        }
    }
}
