package com.populaire.projetguerrefroide.system.territory;

import com.github.tommyettinger.ds.LongList;
import com.populaire.projetguerrefroide.component.Province;
import com.populaire.projetguerrefroide.component.ProvinceInfrastructure;
import com.populaire.projetguerrefroide.component.ProvinceInfrastructureView;
import com.populaire.projetguerrefroide.component.ProvinceMutView;
import com.populaire.projetguerrefroide.component.ProvinceTransfer;
import com.populaire.projetguerrefroide.component.ProvinceTransferMutView;
import com.populaire.projetguerrefroide.component.RegionInstance;
import com.populaire.projetguerrefroide.component.RegionInstanceMutView;
import com.populaire.projetguerrefroide.component.RegionTransfer;
import com.populaire.projetguerrefroide.simulation.EcsConstants;
import com.populaire.projetguerrefroide.system.diplomacy.DiplomacyUtils;
import com.populaire.projetguerrefroide.system.war.WarUtils;
import io.github.elebras1.flecs.EntityView;
import io.github.elebras1.flecs.Iter;
import io.github.elebras1.flecs.World;

public class ProvinceTransferSystem {
    private final EcsConstants ecsConstants;
    private final LongList provinces = new LongList();

    public ProvinceTransferSystem(World ecsWorld, EcsConstants ecsConstants, long phaseId) {
        this.ecsConstants = ecsConstants;
        ecsWorld.system("ProvinceTransferSystem")
            .kind(phaseId)
            .immediate()
            .with(Province.class)
            .with(ProvinceTransfer.class)
            .run(this::transfer);
    }

    private void transfer(Iter iter) {
        World world = iter.world();
        this.provinces.clear();
        while (iter.next()) {
            for (int i = 0; i < iter.count(); i++) {
                this.provinces.add(iter.entity(i));
            }
        }
        for (int p = 0; p < this.provinces.size(); p++) {
            this.transfer(world, this.provinces.get(p));
        }
    }

    private void transfer(World world, long provinceId) {
        EntityView provinceEntity = world.obtainEntityView(provinceId);
        ProvinceMutView province = provinceEntity.getMutView(Province.class);
        long ownerId = provinceEntity.<ProvinceTransferMutView>getMutView(ProvinceTransfer.class).ownerId();
        long previousOwnerId = province.ownerId();
        if (previousOwnerId == ownerId) {
            world.obtainEntity(provinceId).remove(ProvinceTransfer.class);
            return;
        }
        long regionId = province.regionId();
        long controllerId = province.controllerId();
        long previousRegionInstanceId = province.regionInstanceId();
        long regionInstanceId = TerritoryUtils.regionInstance(world, regionId, ownerId);
        if (world.obtainEntityView(regionInstanceId).has(RegionTransfer.class)) {
            world.obtainEntity(regionInstanceId).remove(RegionTransfer.class);
        }
        float infrastructure = world.obtainEntityView(provinceId).<ProvinceInfrastructureView>getView(ProvinceInfrastructure.class).productionBonus();
        RegionInstanceMutView previousRegion = world.obtainEntityView(previousRegionInstanceId).getMutView(RegionInstance.class);
        RegionInstanceMutView region = world.obtainEntityView(regionInstanceId).getMutView(RegionInstance.class);
        if (region.provinceCount() == 0) {
            region.taxCollectionShare(previousRegion.taxCollectionShare());
            for (int p = 0; p < region.wagePremiumByPopTypeLength(); p++) {
                region.wagePremiumByPopType(p, previousRegion.wagePremiumByPopType(p));
            }
        }
        previousRegion.provinceCount(previousRegion.provinceCount() - 1);
        previousRegion.infrastructureBonusSum(previousRegion.infrastructureBonusSum() - infrastructure);
        region.provinceCount(region.provinceCount() + 1);
        region.infrastructureBonusSum(region.infrastructureBonusSum() + infrastructure);
        if (previousRegion.provinceCount() == 0) {
            world.obtainEntityView(previousRegionInstanceId).set(new RegionTransfer(regionInstanceId, ownerId));
        }
        ProvinceTransferMutView transfer = world.obtainEntityView(provinceId).getMutView(ProvinceTransfer.class);
        transfer.previousOwnerId(previousOwnerId);
        transfer.previousRegionInstanceId(previousRegionInstanceId);
        boolean occupied = controllerId != previousOwnerId && WarUtils.atWar(world, this.ecsConstants, ownerId, controllerId);
        ProvinceMutView transferred = world.obtainEntityView(provinceId).getMutView(Province.class);
        transferred.ownerId(ownerId);
        transferred.regionInstanceId(regionInstanceId);
        if (!occupied) {
            transferred.controllerId(ownerId);
            world.obtainEntity(provinceId).remove(this.ecsConstants.occupiedByWar());
        }
        DiplomacyUtils.ownershipChanged(world, this.ecsConstants);
    }
}
