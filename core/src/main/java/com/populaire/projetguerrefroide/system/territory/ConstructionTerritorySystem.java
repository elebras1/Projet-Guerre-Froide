package com.populaire.projetguerrefroide.system.territory;

import com.populaire.projetguerrefroide.component.Building;
import com.populaire.projetguerrefroide.component.BuildingView;
import com.populaire.projetguerrefroide.component.ConstructionSite;
import com.populaire.projetguerrefroide.component.ConstructionSiteView;
import com.populaire.projetguerrefroide.component.CountryInvestment;
import com.populaire.projetguerrefroide.component.CountryInvestmentMutView;
import com.populaire.projetguerrefroide.component.ProvinceTransfer;
import com.populaire.projetguerrefroide.component.RegionTransfer;
import com.populaire.projetguerrefroide.simulation.EcsConstants;
import com.populaire.projetguerrefroide.system.building.OwnerUtils;
import io.github.elebras1.flecs.EntityView;
import io.github.elebras1.flecs.Field;
import io.github.elebras1.flecs.Iter;
import io.github.elebras1.flecs.World;

public class ConstructionTerritorySystem {
    private final EcsConstants ecsConstants;

    public ConstructionTerritorySystem(World ecsWorld, EcsConstants ecsConstants, long phaseId) {
        this.ecsConstants = ecsConstants;
        ecsWorld.system("ConstructionTerritorySystem")
            .kind(phaseId)
            .with(ConstructionSite.class)
            .iter(this::cancel);
    }

    private void cancel(Iter iter) {
        World world = iter.stage();
        if (world.count(ProvinceTransfer.class) == 0) {
            return;
        }
        Field<ConstructionSite> siteField = iter.field(ConstructionSite.class, 0);
        for (int i = 0; i < iter.count(); i++) {
            ConstructionSiteView site = siteField.getMutView(i);
            if (!world.obtainEntityView(site.regionInstanceId()).has(RegionTransfer.class) && !this.transferred(world, site.buildingId())) {
                continue;
            }
            CountryInvestmentMutView investment = world.obtainEntityView(site.countryId()).getMutView(CountryInvestment.class);
            int owner = OwnerUtils.ownerIndex(site.ownerTagId(), this.ecsConstants);
            investment.committed(owner, Math.max(0.0, investment.committed(owner) - site.committedCost()));
            investment.sitesInProgress(investment.sitesInProgress() - 1);
            world.obtainEntityView(iter.entity(i)).destruct();
        }
    }

    private boolean transferred(World world, long buildingId) {
        if (buildingId == 0) {
            return false;
        }
        EntityView building = world.obtainEntityView(buildingId);
        if (!building.has(Building.class)) {
            return building.has(ProvinceTransfer.class);
        }
        return world.obtainEntityView(building.<BuildingView>getView(Building.class).parentId()).has(ProvinceTransfer.class);
    }
}
