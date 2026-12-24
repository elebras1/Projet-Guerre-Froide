package com.populaire.projetguerrefroide.system.building;

import io.github.elebras1.flecs.Field;
import io.github.elebras1.flecs.Iter;
import io.github.elebras1.flecs.World;
import com.populaire.projetguerrefroide.component.*;
import com.populaire.projetguerrefroide.simulation.EcsConstants;
import com.populaire.projetguerrefroide.system.modernization.ModernizationUtils;

public class EconomyBuildingEquipmentInitializationSystem {
    private final EcsConstants ecsConstants;

    public EconomyBuildingEquipmentInitializationSystem(World ecsWorld, EcsConstants ecsConstants, long phaseId) {
        this.ecsConstants = ecsConstants;
        ecsWorld.system("EconomyBuildingEquipmentInitializationSystem")
            .kind(phaseId)
            .with(Building.class)
            .with(EconomyBuilding.class)
            .iter(this::initialize);
    }

    private void initialize(Iter iter) {
        long countryId = 0;
        float startProductivity = 0f;
        float machineYear = ModernizationUtils.startMachineYear(iter.stage().obtainEntityView(this.ecsConstants.economyCalendar()).<EconomyCalendarView>getView(EconomyCalendar.class).startYear());
        Field<Building> buildingField = iter.field(Building.class, 0);
        Field<EconomyBuilding> economyBuildingField = iter.field(EconomyBuilding.class, 1);
        for (int i = 0; i < iter.count(); i++) {
            BuildingView building = buildingField.getMutView(i);
            if (building.countryId() != countryId) {
                countryId = building.countryId();
                startProductivity = iter.stage().obtainEntityView(countryId).<CountryModernizationView>getView(CountryModernization.class).startProductivity();
            }
            EconomyBuildingMutView economyBuilding = economyBuildingField.getMutView(i);
            economyBuilding.equipment(startProductivity);
            economyBuilding.machineYear(machineYear);
        }
    }
}
