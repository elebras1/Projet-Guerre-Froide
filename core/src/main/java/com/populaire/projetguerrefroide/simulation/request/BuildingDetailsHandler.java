package com.populaire.projetguerrefroide.simulation.request;

import com.populaire.projetguerrefroide.component.*;
import com.populaire.projetguerrefroide.protocol.SimulationHeader;
import com.populaire.projetguerrefroide.protocol.request.RequestParams;
import com.populaire.projetguerrefroide.protocol.response.BuildingDetails;
import com.populaire.projetguerrefroide.protocol.response.BuildingOwner;
import com.populaire.projetguerrefroide.simulation.SimulationContext;
import com.populaire.projetguerrefroide.simulation.SimulationState;
import com.populaire.projetguerrefroide.system.building.OwnerUtils;
import com.populaire.projetguerrefroide.system.market.MarketUtils;
import io.github.elebras1.flecs.EntityView;
import io.github.elebras1.flecs.Field;
import io.github.elebras1.flecs.Flecs;
import io.github.elebras1.flecs.FlecsSystem;
import io.github.elebras1.flecs.Iter;

import static com.populaire.projetguerrefroide.simulation.Constants.CAPITALIST_OWNER;
import static com.populaire.projetguerrefroide.simulation.Constants.WORKERS_OWNER;

public final class BuildingDetailsHandler extends RequestHandler<BuildingDetails> {
    private final IndustryGauge gauge = new IndustryGauge();
    private final FlecsSystem sitesSystem;
    private long buildingId;
    private int levelsQueued;

    public BuildingDetailsHandler(SimulationContext simulationContext, SimulationState state, SimulationHeader header) {
        super(simulationContext, state, header);
        this.sitesSystem = this.ecsWorld.system("BuildingDetailsSitesRequest")
            .kind(0)
            .with(ConstructionSite.class)
            .iter(this::countSites);
    }

    @Override
    protected boolean fill(RequestParams params, BuildingDetails response) {
        long buildingId = params.id();
        response.clear(buildingId);
        if (buildingId == 0 || !this.ecsWorld.isAlive(buildingId)) {
            return false;
        }
        EntityView building = this.ecsWorld.obtainEntityView(buildingId);
        if (!building.has(EconomyBuilding.class) || !building.has(Building.class)) {
            return false;
        }
        BuildingView buildingData = building.getMutView(Building.class);
        int size = buildingData.size();
        long parentId = buildingData.parentId();
        EconomyBuildingView economyBuilding = building.getMutView(EconomyBuilding.class);
        int workers = economyBuilding.primaryWorkerAmount() + economyBuilding.secondaryWorkerAmount();
        boolean stateControlled = economyBuilding.ownerTagId() == this.ecsConstants.countryTag();
        boolean suspended = building.has(this.ecsConstants.suspended()) || economyBuilding.suspended();
        long typeId = building.target(Flecs.IsA, 0);
        int typeIndex = this.catalog.buildingTypes().indexOf(typeId);

        int regionIndex = -1;
        if (parentId != 0) {
            EntityView parent = this.ecsWorld.obtainEntityView(parentId);
            if (parent.has(RegionInstance.class)) {
                regionIndex = this.catalog.regions().indexOf(parent.<RegionInstanceMutView>getMutView(RegionInstance.class).regionId());
            }
        }

        EconomyBuildingTypeView buildingType = this.ecsWorld.obtainEntityView(typeId).getView(EconomyBuildingType.class);
        CountryMarketView countryMarket = this.ecsWorld.obtainEntityView(buildingData.countryId()).getView(CountryMarket.class);
        GlobalGoodView globalGood = this.ecsWorld.obtainEntityView(this.ecsConstants.globalGood()).getView(GlobalGood.class);
        for (int slot = 0; slot < economyBuilding.activeInputGoodIndexesLength(); slot++) {
            int goodIndex = economyBuilding.activeInputGoodIndexes(slot);
            if (goodIndex < 0) {
                break;
            }
            float demand = countryMarket.goodDemandAmounts(goodIndex) - countryMarket.goodDeferrableDemandAmounts(goodIndex);
            float supply = demand > 0f ? MarketUtils.deliveredShare(countryMarket, goodIndex, false) : -1f;
            response.addInputGood(this.catalog.goods().indexOf(globalGood.goodIds(goodIndex)), supply);
        }
        long outputGoodId = buildingType.goodOutputId();
        int outputGoodIndex = outputGoodId == 0 ? -1 : this.catalog.goods().indexOf(outputGoodId);
        response.set(typeIndex, regionIndex, buildingType.maxLevel(), outputGoodIndex, buildingType.goodOutputAmount(), workers, size * buildingType.workforce(), suspended, stateControlled);
        float technicalLevel = this.ecsWorld.obtainEntityView(buildingData.countryId()).<CountryModernizationView>getView(CountryModernization.class).technicalLevel();
        this.gauge.clear();
        this.gauge.add(economyBuilding, buildingType, size, technicalLevel, suspended, 1.0);
        response.setEquipment(this.gauge.machineYear(), this.gauge.equipmentShare(technicalLevel), this.gauge.share(), this.gauge.limit());
        float production = economyBuilding.production();
        float profit = economyBuilding.profit();
        BuildingOwner owner = switch (OwnerUtils.ownerIndex(economyBuilding.ownerTagId(), this.ecsConstants)) {
            case CAPITALIST_OWNER -> BuildingOwner.CAPITALISTS;
            case WORKERS_OWNER -> BuildingOwner.WORKERS;
            default -> BuildingOwner.STATE;
        };
        this.buildingId = buildingId;
        this.levelsQueued = 0;
        this.sitesSystem.run();
        response.setResult(owner, size, this.levelsQueued, production, profit);
        return true;
    }

    private void countSites(Iter iter) {
        Field<ConstructionSite> siteField = iter.field(ConstructionSite.class, 0);
        for (int i = 0; i < iter.count(); i++) {
            if (siteField.<ConstructionSiteMutView>getMutView(i).buildingId() == this.buildingId) {
                this.levelsQueued++;
            }
        }
    }
}
