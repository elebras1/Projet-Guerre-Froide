package com.populaire.projetguerrefroide.system.war;

import com.populaire.projetguerrefroide.component.CountryCasualties;
import io.github.elebras1.flecs.Iter;
import io.github.elebras1.flecs.World;

public class CountryCasualtyResetSystem {

    public CountryCasualtyResetSystem(World ecsWorld, long phaseId) {
        ecsWorld.system("CountryCasualtyResetSystem")
            .kind(phaseId)
            .with(CountryCasualties.class)
            .iter(this::reset);
    }

    private void reset(Iter iter) {
        iter.table().resetColumn(CountryCasualties.class);
    }
}
