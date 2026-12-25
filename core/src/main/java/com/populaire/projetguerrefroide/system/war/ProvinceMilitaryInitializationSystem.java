package com.populaire.projetguerrefroide.system.war;

import com.populaire.projetguerrefroide.component.Building;
import com.populaire.projetguerrefroide.component.BuildingView;
import com.populaire.projetguerrefroide.component.DevelopmentBuildingType;
import com.populaire.projetguerrefroide.component.ProvinceMilitary;
import com.populaire.projetguerrefroide.component.ProvinceMilitaryMutView;
import com.populaire.projetguerrefroide.system.building.ModifierUtils;
import io.github.elebras1.flecs.EntityView;
import io.github.elebras1.flecs.Field;
import io.github.elebras1.flecs.Iter;
import io.github.elebras1.flecs.World;

import static com.populaire.projetguerrefroide.simulation.Constants.FORT_LEVEL;
import static com.populaire.projetguerrefroide.simulation.Constants.INFRASTRUCTURE;
import static com.populaire.projetguerrefroide.simulation.Constants.NAVAL_CAPACITY;

public class ProvinceMilitaryInitializationSystem {

    public ProvinceMilitaryInitializationSystem(World ecsWorld, long phaseId) {
        ecsWorld.system("ProvinceMilitaryInitializationSystem")
            .kind(phaseId)
            .with(Building.class)
            .with(DevelopmentBuildingType.class)
            .iter(this::initialize);
    }

    private void initialize(Iter iter) {
        World world = iter.stage();
        EntityView type = world.obtainEntityView(iter.src(1));
        float infrastructure = ModifierUtils.value(type, world.lookup(INFRASTRUCTURE));
        float fort = ModifierUtils.value(type, world.lookup(FORT_LEVEL));
        float port = ModifierUtils.value(type, world.lookup(NAVAL_CAPACITY));
        if (infrastructure == 0f && fort == 0f && port == 0f) {
            return;
        }
        Field<Building> buildingField = iter.field(Building.class, 0);
        for (int i = 0; i < iter.count(); i++) {
            BuildingView building = buildingField.getMutView(i);
            int size = building.size();
            ProvinceMilitaryMutView military = world.obtainEntityView(building.parentId()).getMutView(ProvinceMilitary.class);
            military.infrastructure(military.infrastructure() + size * infrastructure);
            military.fortLevel(military.fortLevel() + (int) (size * fort));
            if (port > 0f) {
                military.portLevel(military.portLevel() + size);
            }
        }
    }
}
