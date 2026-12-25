package com.populaire.projetguerrefroide.system.building;

import io.github.elebras1.flecs.EntityView;
import io.github.elebras1.flecs.World;
import com.populaire.projetguerrefroide.component.*;
import com.populaire.projetguerrefroide.simulation.EcsConstants;

import static com.populaire.projetguerrefroide.simulation.Constants.FORT_LEVEL;
import static com.populaire.projetguerrefroide.simulation.Constants.INFRASTRUCTURE;
import static com.populaire.projetguerrefroide.simulation.Constants.NAVAL_CAPACITY;
import static com.populaire.projetguerrefroide.simulation.Constants.PRODUCTION_MODIFIER;

public class InfrastructureUtils {

    public static float productionModifier(World world, long buildingTypeId) {
        return ModifierUtils.value(world.obtainEntityView(buildingTypeId), world.lookup(PRODUCTION_MODIFIER));
    }

    public static void levelUp(World world, EcsConstants ecsConstants, long buildingId, long buildingTypeId) {
        EntityView building = world.obtainEntityView(buildingId);
        BuildingMutView buildingData = building.getMutView(Building.class);
        buildingData.size(buildingData.size() + 1);
        building.add(ecsConstants.leveledUp());
        float productionModifier = productionModifier(world, buildingTypeId);
        EntityView province = world.obtainEntityView(buildingData.parentId());
        military(world, province, buildingTypeId, 1);
        if (productionModifier <= 0f || !province.has(ProvinceInfrastructure.class)) {
            return;
        }
        ProvinceInfrastructureMutView provinceInfrastructure = province.getMutView(ProvinceInfrastructure.class);
        provinceInfrastructure.productionBonus(provinceInfrastructure.productionBonus() + productionModifier);
        ProvinceView provinceData = province.getView(Province.class);
        if (provinceData.regionInstanceId() != 0) {
            RegionInstanceMutView regionInstance = world.obtainEntityView(provinceData.regionInstanceId()).getMutView(RegionInstance.class);
            regionInstance.infrastructureBonusSum(regionInstance.infrastructureBonusSum() + productionModifier);
        }
    }

    public static void levelDown(World world, long buildingId, long buildingTypeId) {
        EntityView building = world.obtainEntityView(buildingId);
        BuildingMutView buildingData = building.getMutView(Building.class);
        if (buildingData.size() <= 0) {
            return;
        }
        buildingData.size(buildingData.size() - 1);
        float productionModifier = productionModifier(world, buildingTypeId);
        EntityView province = world.obtainEntityView(buildingData.parentId());
        military(world, province, buildingTypeId, -1);
        if (productionModifier <= 0f || !province.has(ProvinceInfrastructure.class)) {
            return;
        }
        ProvinceInfrastructureMutView provinceInfrastructure = province.getMutView(ProvinceInfrastructure.class);
        provinceInfrastructure.productionBonus(provinceInfrastructure.productionBonus() - productionModifier);
        ProvinceView provinceData = province.getView(Province.class);
        if (provinceData.regionInstanceId() != 0) {
            RegionInstanceMutView regionInstance = world.obtainEntityView(provinceData.regionInstanceId()).getMutView(RegionInstance.class);
            regionInstance.infrastructureBonusSum(regionInstance.infrastructureBonusSum() - productionModifier);
        }
    }

    private static void military(World world, EntityView province, long buildingTypeId, int levels) {
        if (!province.has(ProvinceMilitary.class)) {
            return;
        }
        EntityView type = world.obtainEntityView(buildingTypeId);
        float infrastructure = ModifierUtils.value(type, world.lookup(INFRASTRUCTURE));
        int fort = (int) ModifierUtils.value(type, world.lookup(FORT_LEVEL));
        boolean port = ModifierUtils.value(type, world.lookup(NAVAL_CAPACITY)) > 0f;
        if (infrastructure == 0f && fort == 0 && !port) {
            return;
        }
        ProvinceMilitaryMutView military = province.getMutView(ProvinceMilitary.class);
        military.infrastructure(military.infrastructure() + levels * infrastructure);
        military.fortLevel(military.fortLevel() + levels * fort);
        if (port) {
            military.portLevel(military.portLevel() + levels);
        }
    }
}
