package com.populaire.projetguerrefroide.system.territory;

import com.github.tommyettinger.ds.LongList;
import com.github.tommyettinger.ds.LongLongMap;
import com.github.tommyettinger.ds.LongObjectMap;
import com.populaire.projetguerrefroide.component.Building;
import com.populaire.projetguerrefroide.component.BuildingMutView;
import com.populaire.projetguerrefroide.component.BuildingView;
import com.populaire.projetguerrefroide.component.CountryMarket;
import com.populaire.projetguerrefroide.component.CountryMarketMutView;
import com.populaire.projetguerrefroide.component.CountryProfitDistributionPolicy;
import com.populaire.projetguerrefroide.component.CountryProfitDistributionPolicyView;
import com.populaire.projetguerrefroide.component.EconomyBuilding;
import com.populaire.projetguerrefroide.component.EconomyBuildingMutView;
import com.populaire.projetguerrefroide.component.ProvinceTransfer;
import com.populaire.projetguerrefroide.component.Province;
import com.populaire.projetguerrefroide.component.ProvinceView;
import com.populaire.projetguerrefroide.component.RegionInstance;
import com.populaire.projetguerrefroide.component.RegionTransfer;
import com.populaire.projetguerrefroide.component.RegionTransferView;
import com.populaire.projetguerrefroide.simulation.EcsConstants;
import com.populaire.projetguerrefroide.system.building.OwnerUtils;
import io.github.elebras1.flecs.EntityView;
import io.github.elebras1.flecs.Field;
import io.github.elebras1.flecs.Flecs;
import io.github.elebras1.flecs.Iter;
import io.github.elebras1.flecs.World;

public class BuildingTerritorySystem {
    private final EcsConstants ecsConstants;
    private final LongList moving = new LongList();
    private final LongList staying = new LongList();
    private final LongObjectMap<LongLongMap> buildingsByRegion = new LongObjectMap<>();

    public BuildingTerritorySystem(World ecsWorld, EcsConstants ecsConstants, long phaseId) {
        this.ecsConstants = ecsConstants;
        ecsWorld.system("BuildingTerritorySystem")
            .kind(phaseId)
            .with(Building.class)
            .run(this::move);
    }

    private void move(Iter iter) {
        World world = iter.stage();
        boolean active = world.count(ProvinceTransfer.class) > 0;
        this.moving.clear();
        this.staying.clear();
        this.buildingsByRegion.clear();
        while (iter.next()) {
            if (!active) {
                continue;
            }
            Field<Building> buildingField = iter.field(Building.class, 0);
            for (int i = 0; i < iter.count(); i++) {
                BuildingMutView building = buildingField.getMutView(i);
                EntityView parent = world.obtainEntityView(building.parentId());
                if (parent.has(ProvinceTransfer.class)) {
                    building.countryId(parent.<ProvinceView>getView(Province.class).ownerId());
                } else if (parent.has(RegionTransfer.class)) {
                    this.moving.add(iter.entity(i));
                } else if (parent.has(RegionInstance.class)) {
                    this.staying.add(iter.entity(i));
                }
            }
        }
        for (int m = 0; m < this.moving.size(); m++) {
            long regionInstanceId = this.parentTransfer(world, this.moving.get(m)).regionInstanceId();
            this.buildingsByRegion.putIfAbsent(regionInstanceId, new LongLongMap());
        }
        for (int s = 0; s < this.staying.size() && !this.moving.isEmpty(); s++) {
            EntityView building = world.obtainEntityView(this.staying.get(s));
            LongLongMap buildings = this.buildingsByRegion.get(building.<BuildingView>getView(Building.class).parentId());
            if (buildings != null) {
                buildings.put(building.target(Flecs.IsA), this.staying.get(s));
            }
        }
        for (int m = 0; m < this.moving.size(); m++) {
            this.move(world, this.moving.get(m));
        }
    }

    private RegionTransferView parentTransfer(World world, long buildingId) {
        return world.obtainEntityView(world.obtainEntityView(buildingId).<BuildingView>getView(Building.class).parentId()).getView(RegionTransfer.class);
    }

    private void move(World world, long buildingId) {
        EntityView building = world.obtainEntityView(buildingId);
        long typeId = building.target(Flecs.IsA);
        RegionTransferView transfer = this.parentTransfer(world, buildingId);
        long regionInstanceId = transfer.regionInstanceId();
        long ownerId = transfer.ownerId();
        LongLongMap buildings = this.buildingsByRegion.get(regionInstanceId);
        long existingId = buildings.getOrDefault(typeId, 0L);
        if (existingId != 0) {
            this.merge(world, buildingId, existingId, ownerId);
            return;
        }
        BuildingMutView data = building.getMutView(Building.class);
        data.parentId(regionInstanceId);
        data.countryId(ownerId);
        buildings.put(typeId, buildingId);
        if (building.has(EconomyBuilding.class)) {
            CountryProfitDistributionPolicyView policy = world.obtainEntityView(ownerId).getView(CountryProfitDistributionPolicy.class);
            building.<EconomyBuildingMutView>getMutView(EconomyBuilding.class).ownerTagId(
                OwnerUtils.ownerTag(policy.capitalistProfitShareRate(), policy.workerProfitShareRate(), policy.stateProfitShareRate(), this.ecsConstants));
        }
    }

    private void merge(World world, long buildingId, long targetId, long ownerId) {
        EntityView building = world.obtainEntityView(buildingId);
        EntityView target = world.obtainEntityView(targetId);
        int size = building.<BuildingView>getView(Building.class).size();
        BuildingMutView targetData = target.getMutView(Building.class);
        targetData.size(targetData.size() + size);
        if (building.has(EconomyBuilding.class)) {
            EconomyBuildingMutView source = building.getMutView(EconomyBuilding.class);
            EconomyBuildingMutView destination = target.getMutView(EconomyBuilding.class);
            destination.treasury(destination.treasury() + source.treasury());
            destination.production(destination.production() + source.production());
            CountryMarketMutView market = world.obtainEntityView(ownerId).getMutView(CountryMarket.class);
            for (int slot = 0; slot < source.activeInputGoodIndexesLength(); slot++) {
                int goodIndex = source.activeInputGoodIndexes(slot);
                if (goodIndex < 0) {
                    break;
                }
                if (destination.activeInputGoodIndexes(slot) == goodIndex) {
                    destination.inputStocks(slot, destination.inputStocks(slot) + source.inputStocks(slot));
                } else {
                    market.goodStocks(goodIndex, market.goodStocks(goodIndex) + source.inputStocks(slot));
                }
            }
        }
        building.destruct();
    }
}
