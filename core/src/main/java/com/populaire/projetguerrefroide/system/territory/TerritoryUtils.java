package com.populaire.projetguerrefroide.system.territory;

import com.populaire.projetguerrefroide.component.ProvinceTransfer;
import com.populaire.projetguerrefroide.component.RegionArtisans;
import com.populaire.projetguerrefroide.component.RegionDemographics;
import com.populaire.projetguerrefroide.component.RegionInstance;
import com.populaire.projetguerrefroide.component.RegionVolunteers;
import com.populaire.projetguerrefroide.component.RegionInstanceIncome;
import com.populaire.projetguerrefroide.component.RegionMilitary;
import com.populaire.projetguerrefroide.component.RegionSpecialBuildings;
import io.github.elebras1.flecs.EntityView;
import io.github.elebras1.flecs.World;

import static com.populaire.projetguerrefroide.simulation.Constants.GOOD_COUNT;
import static com.populaire.projetguerrefroide.simulation.Constants.MAX_ARTISAN_CRAFTS;
import static com.populaire.projetguerrefroide.simulation.Constants.POP_TYPE_COUNT;

public final class TerritoryUtils {

    private TerritoryUtils() {
    }

    public static void transfer(World world, long provinceId, long ownerId) {
        world.obtainEntityView(provinceId).set(new ProvinceTransfer(ownerId, 0L, 0L, 0d));
    }

    public static long regionInstance(World world, long regionId, long ownerId) {
        long regionInstanceId = world.entity("region_instance_" + world.obtainEntityView(regionId).name() + "_" + ownerId);
        EntityView regionInstance = world.obtainEntityView(regionInstanceId);
        if (!regionInstance.has(RegionInstance.class)) {
            regionInstance.set(new RegionInstance(regionId, ownerId, new float[POP_TYPE_COUNT], new float[POP_TYPE_COUNT], new float[POP_TYPE_COUNT], new float[POP_TYPE_COUNT], new float[POP_TYPE_COUNT], 1f, 0f, 0f, 0));
            regionInstance.set(new RegionVolunteers(0f, 0L));
            regionInstance.set(new RegionInstanceIncome(new float[POP_TYPE_COUNT], new int[POP_TYPE_COUNT], new int[POP_TYPE_COUNT], new int[POP_TYPE_COUNT], new float[POP_TYPE_COUNT], new float[POP_TYPE_COUNT], 0f, 0f, 0f, 0f, 0f, 0f, 0, new float[POP_TYPE_COUNT], 0f, 0f));
            regionInstance.set(new RegionSpecialBuildings(0f, 0f));
            regionInstance.set(new RegionMilitary(0));
            regionInstance.set(new RegionArtisans(new float[MAX_ARTISAN_CRAFTS], new float[MAX_ARTISAN_CRAFTS], new float[MAX_ARTISAN_CRAFTS], new float[GOOD_COUNT], new float[GOOD_COUNT], 0f, 0f, 0d, 0d, 0d, 0d, 0d));
            regionInstance.set(new RegionDemographics(0, 0, 0, 0f, 0f, 0f, 0f, 0f, 0f, new int[POP_TYPE_COUNT], new int[POP_TYPE_COUNT], new float[POP_TYPE_COUNT], new float[POP_TYPE_COUNT], new float[POP_TYPE_COUNT], new float[POP_TYPE_COUNT], new float[POP_TYPE_COUNT], new float[POP_TYPE_COUNT], new float[POP_TYPE_COUNT], 0, 0, 0, new float[POP_TYPE_COUNT]));
        }
        return regionInstanceId;
    }
}
