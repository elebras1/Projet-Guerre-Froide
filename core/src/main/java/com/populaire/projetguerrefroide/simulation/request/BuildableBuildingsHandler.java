package com.populaire.projetguerrefroide.simulation.request;

import com.populaire.projetguerrefroide.component.*;
import com.populaire.projetguerrefroide.protocol.SimulationHeader;
import com.populaire.projetguerrefroide.protocol.catalog.Catalog;
import com.populaire.projetguerrefroide.protocol.request.RequestParams;
import com.populaire.projetguerrefroide.protocol.response.BuildableBuildings;
import com.populaire.projetguerrefroide.simulation.SimulationContext;
import com.populaire.projetguerrefroide.simulation.SimulationState;
import com.populaire.projetguerrefroide.system.construction.ConstructionUtils;
import com.populaire.projetguerrefroide.system.technology.TechnologyEffectUtils;
import io.github.elebras1.flecs.EntityView;
import io.github.elebras1.flecs.Field;
import io.github.elebras1.flecs.Flecs;
import io.github.elebras1.flecs.FlecsSystem;
import io.github.elebras1.flecs.Iter;

import java.util.Arrays;

public final class BuildableBuildingsHandler extends RequestHandler<BuildableBuildings> {
    private final FlecsSystem regionInstancesSystem;
    private final FlecsSystem buildingsSystem;
    private final FlecsSystem sitesSystem;
    private boolean[] presentTypes = new boolean[0];
    private long countryId;
    private long regionId;
    private long regionInstanceId;

    public BuildableBuildingsHandler(SimulationContext simulationContext, SimulationState state, SimulationHeader header) {
        super(simulationContext, state, header);
        this.regionInstancesSystem = this.ecsWorld.system("BuildableBuildingsRegionInstancesRequest")
            .kind(0)
            .with(RegionInstance.class)
            .iter(this::findRegionInstance);
        this.buildingsSystem = this.ecsWorld.system("BuildableBuildingsBuildingsRequest")
            .kind(0)
            .with(Building.class)
            .with(EconomyBuilding.class)
            .iter(this::markBuildings);
        this.sitesSystem = this.ecsWorld.system("BuildableBuildingsSitesRequest")
            .kind(0)
            .with(ConstructionSite.class)
            .iter(this::markSites);
    }

    @Override
    public void setCatalog(Catalog catalog) {
        super.setCatalog(catalog);
        this.presentTypes = new boolean[catalog.buildingTypes().size()];
    }

    @Override
    protected boolean fill(RequestParams params, BuildableBuildings response) {
        int regionIndex = params.index();
        response.clear(regionIndex);
        this.countryId = this.state.playerCountryId();
        if (this.countryId == 0 || regionIndex < 0 || regionIndex >= this.catalog.regions().size()) {
            return false;
        }
        this.regionId = this.catalog.regions().entityId(regionIndex);
        this.regionInstanceId = 0;
        this.regionInstancesSystem.run();
        if (this.regionInstanceId == 0) {
            return false;
        }
        Arrays.fill(this.presentTypes, false);
        this.buildingsSystem.run();
        this.sitesSystem.run();

        EntityView country = this.ecsWorld.obtainEntityView(this.countryId);
        CountryProductionPolicyView productionPolicy = country.getView(CountryProductionPolicy.class);
        CountryMarketView market = country.getView(CountryMarket.class);
        CountryProductionTechnologyView production = country.getView(CountryProductionTechnology.class);
        response.allowed(productionPolicy.stateConstruction() > 0f);
        for (int type = 0; type < this.presentTypes.length; type++) {
            if (this.presentTypes[type] || this.catalog.buildingTypeKind(type) != Catalog.ECONOMY_BUILDING) {
                continue;
            }
            long typeId = this.catalog.buildingTypes().entityId(type);
            EconomyBuildingTypeView buildingType = this.ecsWorld.obtainEntityView(typeId).getView(EconomyBuildingType.class);
            if (!TechnologyEffectUtils.unlocked(this.ecsConstants, production, buildingType.typeIndex())) {
                continue;
            }
            long outputGoodId = buildingType.goodOutputId();
            response.addBuilding(type, outputGoodId == 0 ? -1 : this.catalog.goods().indexOf(outputGoodId), buildingType.workforce(),
                (float) ConstructionUtils.levelCost(this.ecsWorld, typeId, market), ConstructionUtils.duration(buildingType.time(), productionPolicy));
            for (int i = 0; i < buildingType.goodInputIdsLength(); i++) {
                long goodId = buildingType.goodInputIds(i);
                if (goodId != 0) {
                    response.addInputGood(this.catalog.goods().indexOf(goodId));
                }
            }
        }
        return true;
    }

    private void findRegionInstance(Iter iter) {
        Field<RegionInstance> regionInstanceField = iter.field(RegionInstance.class, 0);
        for (int i = 0; i < iter.count(); i++) {
            RegionInstanceView regionInstance = regionInstanceField.getMutView(i);
            if (regionInstance.regionId() == this.regionId && regionInstance.ownerId() == this.countryId) {
                this.regionInstanceId = iter.entity(i);
            }
        }
    }

    private void markBuildings(Iter iter) {
        Field<Building> buildingField = iter.field(Building.class, 0);
        for (int i = 0; i < iter.count(); i++) {
            BuildingView building = buildingField.getMutView(i);
            if (building.parentId() != 0 && this.inRegion(building.parentId())) {
                this.markType(this.ecsWorld.obtainEntityView(iter.entity(i)).target(Flecs.IsA, 0));
            }
        }
    }

    private void markSites(Iter iter) {
        Field<ConstructionSite> siteField = iter.field(ConstructionSite.class, 0);
        for (int i = 0; i < iter.count(); i++) {
            ConstructionSiteView site = siteField.getMutView(i);
            if (site.buildingId() == 0 && this.inRegion(site.regionInstanceId())) {
                this.markType(site.buildingTypeId());
            }
        }
    }

    private boolean inRegion(long regionInstanceId) {
        EntityView regionInstance = this.ecsWorld.obtainEntityView(regionInstanceId);
        return regionInstance.has(RegionInstance.class) && regionInstance.<RegionInstanceView>getView(RegionInstance.class).regionId() == this.regionId;
    }

    private void markType(long buildingTypeId) {
        int type = this.catalog.buildingTypes().indexOf(buildingTypeId);
        if (type >= 0) {
            this.presentTypes[type] = true;
        }
    }
}
