package com.populaire.projetguerrefroide.system.war;

import com.populaire.projetguerrefroide.component.CountryMilitary;
import com.populaire.projetguerrefroide.component.CountryMilitaryMutView;
import com.populaire.projetguerrefroide.component.WarFleets;
import com.populaire.projetguerrefroide.component.WarFleetsMutView;
import com.populaire.projetguerrefroide.simulation.EcsConstants;
import io.github.elebras1.flecs.Field;
import io.github.elebras1.flecs.Iter;
import io.github.elebras1.flecs.World;

public class WarFleetSystem {
    private final EcsConstants ecsConstants;

    public WarFleetSystem(World ecsWorld, EcsConstants ecsConstants, long phaseId) {
        this.ecsConstants = ecsConstants;
        ecsWorld.system("WarFleetSystem")
            .kind(phaseId)
            .with(CountryMilitary.class)
            .write(WarFleets.class)
            .iter(this::spread);
    }

    private void spread(Iter iter) {
        World world = iter.stage();
        Field<CountryMilitary> militaryField = iter.field(CountryMilitary.class, 0);
        for (int i = 0; i < iter.count(); i++) {
            if (militaryField.<CountryMilitaryMutView>getMutView(i).navalLoad() <= 0f) {
                continue;
            }
            long countryId = iter.entity(i);
            for (int w = 0; ; w++) {
                long warId = WarUtils.war(world, this.ecsConstants, countryId, w);
                if (warId == 0) {
                    break;
                }
                int side = WarUtils.side(world, this.ecsConstants, countryId, warId);
                WarFleetsMutView fleets = world.obtainEntityView(warId).getMutView(WarFleets.class);
                if (side == WarUtils.ATTACKER) {
                    fleets.attacker(true);
                } else {
                    fleets.defender(true);
                }
            }
        }
    }
}
