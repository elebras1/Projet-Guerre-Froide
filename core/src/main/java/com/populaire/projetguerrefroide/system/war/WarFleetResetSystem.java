package com.populaire.projetguerrefroide.system.war;

import com.populaire.projetguerrefroide.component.WarFleets;
import com.populaire.projetguerrefroide.component.WarFleetsMutView;
import io.github.elebras1.flecs.Field;
import io.github.elebras1.flecs.Iter;
import io.github.elebras1.flecs.World;

public class WarFleetResetSystem {

    public WarFleetResetSystem(World ecsWorld, long phaseId) {
        ecsWorld.system("WarFleetResetSystem")
            .kind(phaseId)
            .with(WarFleets.class)
            .iter(this::reset);
    }

    private void reset(Iter iter) {
        Field<WarFleets> fleetsField = iter.field(WarFleets.class, 0);
        for (int i = 0; i < iter.count(); i++) {
            WarFleetsMutView fleets = fleetsField.getMutView(i);
            fleets.attacker(false);
            fleets.defender(false);
        }
    }
}
