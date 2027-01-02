package com.populaire.projetguerrefroide.system.war;

import com.populaire.projetguerrefroide.component.SeaTheatre;
import com.populaire.projetguerrefroide.component.SeaTheatreMutView;
import io.github.elebras1.flecs.Field;
import io.github.elebras1.flecs.Iter;
import io.github.elebras1.flecs.World;

public class SeaTheatreResetSystem {

    public SeaTheatreResetSystem(World ecsWorld, long phaseId) {
        ecsWorld.system("SeaTheatreResetSystem")
            .kind(phaseId)
            .with(SeaTheatre.class)
            .iter(this::reset);
    }

    private void reset(Iter iter) {
        Field<SeaTheatre> theatreField = iter.field(SeaTheatre.class, 0);
        for (int i = 0; i < iter.count(); i++) {
            SeaTheatreMutView theatre = theatreField.getMutView(i);
            theatre.attackerFleets(0);
            theatre.defenderFleets(0);
            theatre.attackerForce(0f);
            theatre.defenderForce(0f);
            theatre.attackerSweep(0f);
            theatre.defenderSweep(0f);
        }
    }
}
