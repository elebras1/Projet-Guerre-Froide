package com.populaire.projetguerrefroide.system.war;

import com.populaire.projetguerrefroide.component.FormationStrength;
import io.github.elebras1.flecs.Iter;
import io.github.elebras1.flecs.World;

public class FormationStrengthResetSystem {

    public FormationStrengthResetSystem(World ecsWorld, long phaseId, boolean initial) {
        ecsWorld.system(initial ? "FormationStrengthResetInitializationSystem" : "FormationStrengthResetSystem")
            .kind(phaseId)
            .with(FormationStrength.class)
            .iter(this::reset);
    }

    private void reset(Iter iter) {
        iter.table().resetColumn(FormationStrength.class);
    }
}
