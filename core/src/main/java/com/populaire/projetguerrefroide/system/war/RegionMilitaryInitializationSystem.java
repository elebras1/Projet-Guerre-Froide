package com.populaire.projetguerrefroide.system.war;

import com.populaire.projetguerrefroide.component.Building;
import com.populaire.projetguerrefroide.component.BuildingMutView;
import com.populaire.projetguerrefroide.component.EconomyBuilding;
import com.populaire.projetguerrefroide.component.RegionMilitary;
import com.populaire.projetguerrefroide.component.RegionMilitaryMutView;
import io.github.elebras1.flecs.Field;
import io.github.elebras1.flecs.Iter;
import io.github.elebras1.flecs.World;

public class RegionMilitaryInitializationSystem {

    public RegionMilitaryInitializationSystem(World ecsWorld, long phaseId) {
        ecsWorld.system("RegionMilitaryInitializationSystem")
            .kind(phaseId)
            .with(Building.class)
            .with(EconomyBuilding.class)
            .iter(this::count);
    }

    private void count(Iter iter) {
        World world = iter.stage();
        Field<Building> buildingField = iter.field(Building.class, 0);
        for (int i = 0; i < iter.count(); i++) {
            RegionMilitaryMutView region = world.obtainEntityView(buildingField.<BuildingMutView>getMutView(i).parentId()).getMutView(RegionMilitary.class);
            region.factories(region.factories() + 1);
        }
    }
}
