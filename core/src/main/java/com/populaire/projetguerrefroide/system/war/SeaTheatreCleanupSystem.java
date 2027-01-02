package com.populaire.projetguerrefroide.system.war;

import com.populaire.projetguerrefroide.component.SeaTheatre;
import com.populaire.projetguerrefroide.component.SeaTheatreMutView;
import io.github.elebras1.flecs.Field;
import io.github.elebras1.flecs.Iter;
import io.github.elebras1.flecs.World;

public class SeaTheatreCleanupSystem {

    public SeaTheatreCleanupSystem(World ecsWorld, long phaseId) {
        ecsWorld.system("SeaTheatreCleanupSystem")
            .kind(phaseId)
            .with(SeaTheatre.class)
            .iter(this::clean);
    }

    private void clean(Iter iter) {
        World world = iter.stage();
        Field<SeaTheatre> theatreField = iter.field(SeaTheatre.class, 0);
        for (int i = 0; i < iter.count(); i++) {
            SeaTheatreMutView theatre = theatreField.getMutView(i);
            if (theatre.attackerFleets() + theatre.defenderFleets() == 0 || !world.isAlive(theatre.warId())) {
                world.obtainEntityView(iter.entity(i)).destruct();
            }
        }
    }
}
