package com.populaire.projetguerrefroide.system.war;

import com.populaire.projetguerrefroide.component.AirWing;
import com.populaire.projetguerrefroide.component.UnitInstance;
import com.populaire.projetguerrefroide.component.UnitInstanceMutView;
import com.populaire.projetguerrefroide.simulation.EcsConstants;
import com.populaire.projetguerrefroide.system.military.MilitaryUtils;
import io.github.elebras1.flecs.Field;
import io.github.elebras1.flecs.Iter;
import io.github.elebras1.flecs.World;

import static com.populaire.projetguerrefroide.simulation.Constants.DAYS_PER_YEAR;
import static com.populaire.projetguerrefroide.simulation.Constants.EXPERIENCE_PEACE_DECAY;

public class UnitExperienceSystem {
    private final EcsConstants ecsConstants;

    public UnitExperienceSystem(World ecsWorld, EcsConstants ecsConstants, long phaseId) {
        this.ecsConstants = ecsConstants;
        ecsWorld.system("UnitExperienceSystem")
            .kind(phaseId)
            .with(UnitInstance.class)
            .with(AirWing.class).optional()
            .iter(this::fade);
    }

    private void fade(Iter iter) {
        World world = iter.stage();
        boolean airWings = iter.isSet(1);
        Field<UnitInstance> unitField = iter.field(UnitInstance.class, 0);
        Field<AirWing> airWingField = airWings ? iter.field(AirWing.class, 1) : null;
        long countryId = 0;
        boolean peace = false;
        for (int i = 0; i < iter.count(); i++) {
            UnitInstanceMutView unit = unitField.getMutView(i);
            long unitCountryId = MilitaryUtils.countryId(world, unit, airWings ? airWingField.getMutView(i) : null);
            if (unitCountryId != countryId) {
                countryId = unitCountryId;
                peace = !WarUtils.atWar(world, this.ecsConstants, countryId);
            }
            if (peace) {
                unit.experience(unit.experience() * (1f - EXPERIENCE_PEACE_DECAY / DAYS_PER_YEAR));
            }
        }
    }
}
