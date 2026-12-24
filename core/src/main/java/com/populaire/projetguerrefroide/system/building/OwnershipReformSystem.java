package com.populaire.projetguerrefroide.system.building;

import com.github.tommyettinger.ds.LongLongMap;
import com.populaire.projetguerrefroide.component.*;
import com.populaire.projetguerrefroide.simulation.EcsConstants;
import io.github.elebras1.flecs.EntityView;
import io.github.elebras1.flecs.Field;
import io.github.elebras1.flecs.Iter;
import io.github.elebras1.flecs.Query;
import io.github.elebras1.flecs.World;
import io.github.elebras1.flecs.callback.IterCallback;

import static com.populaire.projetguerrefroide.simulation.Constants.*;

public class OwnershipReformSystem {
    private final EcsConstants ecsConstants;
    private final Query buildingQuery;
    private final Query siteQuery;
    private final LongLongMap reforms = new LongLongMap();
    private final IterCallback buildingReformer = this::reformBuildings;
    private final IterCallback siteReformer = this::reformSites;

    public OwnershipReformSystem(World ecsWorld, EcsConstants ecsConstants, long phaseId) {
        this.ecsConstants = ecsConstants;
        this.buildingQuery = ecsWorld.query().with(Building.class).with(EconomyBuilding.class).build();
        this.siteQuery = ecsWorld.query().with(ConstructionSite.class).build();
        ecsWorld.system("OwnershipReformSystem")
            .kind(phaseId)
            .with(CountryOwnership.class)
            .with(CountryProfitDistributionPolicy.class)
            .run(this::reform);
    }

    private void reform(Iter iter) {
        World world = iter.stage();
        this.reforms.clear();
        while (iter.next()) {
            Field<CountryOwnership> countryOwnershipField = iter.field(CountryOwnership.class, 0);
            Field<CountryProfitDistributionPolicy> profitPolicyField = iter.field(CountryProfitDistributionPolicy.class, 1);
            for (int i = 0; i < iter.count(); i++) {
                CountryOwnershipMutView countryOwnership = countryOwnershipField.getMutView(i);
                CountryProfitDistributionPolicyView profitPolicy = profitPolicyField.getMutView(i);
                long ownerTagId = OwnerUtils.ownerTag(profitPolicy.capitalistProfitShareRate(), profitPolicy.workerProfitShareRate(), profitPolicy.stateProfitShareRate(), this.ecsConstants);
                if (countryOwnership.ownerTagId() != 0 && countryOwnership.ownerTagId() != ownerTagId) {
                    this.reforms.put(iter.entity(i), ownerTagId);
                    this.transferFunds(world.obtainEntityView(iter.entity(i)), OwnerUtils.ownerIndex(ownerTagId, this.ecsConstants));
                }
                countryOwnership.ownerTagId(ownerTagId);
            }
        }
        if (!this.reforms.isEmpty()) {
            this.buildingQuery.iter(this.buildingReformer);
            this.siteQuery.iter(this.siteReformer);
        }
    }

    private void transferFunds(EntityView country, int newOwner) {
        CountryInvestmentMutView investment = country.getMutView(CountryInvestment.class);
        CountryBankMutView bank = country.getMutView(CountryBank.class);
        CountryMarketMutView market = country.getMutView(CountryMarket.class);
        for (int o = 0; o < OWNER_COUNT; o++) {
            if (o == newOwner) {
                continue;
            }
            investment.committed(newOwner, investment.committed(newOwner) + investment.committed(o));
            investment.committed(o, 0.0);
            if (o == STATE_OWNER) {
                continue;
            }
            double loans = bank.loans(o);
            if (newOwner == STATE_OWNER) {
                double cancelled = Math.min(loans, bank.centralBankAdvances());
                market.treasury(market.treasury() + investment.funds(o));
                bank.centralBankAdvances(bank.centralBankAdvances() - cancelled);
                bank.losses(bank.losses() + loans - cancelled);
                bank.writtenOff(o, bank.writtenOff(o) + loans);
            } else {
                investment.funds(newOwner, investment.funds(newOwner) + investment.funds(o));
                bank.loans(newOwner, bank.loans(newOwner) + loans);
            }
            investment.funds(o, 0.0);
            bank.loans(o, 0.0);
            bank.debtServiceDue(o, 0.0);
            bank.ownerIncomeTrend(newOwner, bank.ownerIncomeTrend(newOwner) + bank.ownerIncomeTrend(o));
            bank.ownerIncomeTrend(o, 0.0);
        }
    }

    private void reformBuildings(Iter iter) {
        Field<Building> buildingField = iter.field(Building.class, 0);
        Field<EconomyBuilding> economyBuildingField = iter.field(EconomyBuilding.class, 1);
        for (int i = 0; i < iter.count(); i++) {
            BuildingView building = buildingField.getMutView(i);
            long ownerTagId = this.reforms.getOrDefault(building.countryId(), 0L);
            if (ownerTagId != 0) {
                EconomyBuildingMutView economyBuilding = economyBuildingField.getMutView(i);
                economyBuilding.ownerTagId(ownerTagId);
            }
        }
    }

    private void reformSites(Iter iter) {
        Field<ConstructionSite> siteField = iter.field(ConstructionSite.class, 0);
        for (int i = 0; i < iter.count(); i++) {
            ConstructionSiteMutView site = siteField.getMutView(i);
            long ownerTagId = this.reforms.getOrDefault(site.countryId(), 0L);
            if (ownerTagId != 0) {
                site.ownerTagId(ownerTagId);
            }
        }
    }
}
