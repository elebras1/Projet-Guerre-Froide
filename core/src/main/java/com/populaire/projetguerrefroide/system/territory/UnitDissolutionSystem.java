package com.populaire.projetguerrefroide.system.territory;

import com.populaire.projetguerrefroide.component.AirWing;
import com.populaire.projetguerrefroide.component.CountryDissolution;
import com.populaire.projetguerrefroide.component.UnitInstance;
import com.populaire.projetguerrefroide.system.military.MilitaryUtils;
import io.github.elebras1.flecs.Field;
import io.github.elebras1.flecs.Iter;
import io.github.elebras1.flecs.World;

public class UnitDissolutionSystem {

    public UnitDissolutionSystem(World ecsWorld, long phaseId) {
        ecsWorld.system("UnitDissolutionSystem")
            .kind(phaseId)
            .with(UnitInstance.class)
            .with(AirWing.class).optional()
            .read(CountryDissolution.class)
            .iter(this::dissolve);
    }

    private void dissolve(Iter iter) {
        World world = iter.stage();
        if (world.count(CountryDissolution.class) == 0) {
            return;
        }
        boolean airWings = iter.isSet(1);
        Field<UnitInstance> unitField = iter.field(UnitInstance.class, 0);
        Field<AirWing> airWingField = airWings ? iter.field(AirWing.class, 1) : null;
        for (int i = 0; i < iter.count(); i++) {
            long countryId = MilitaryUtils.countryId(world, unitField.getMutView(i), airWings ? airWingField.getMutView(i) : null);
            if (world.obtainEntityView(countryId).has(CountryDissolution.class)) {
                world.obtainEntityView(iter.entity(i)).destruct();
            }
        }
    }
}
