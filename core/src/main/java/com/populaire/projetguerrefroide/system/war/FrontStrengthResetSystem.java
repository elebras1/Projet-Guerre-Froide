package com.populaire.projetguerrefroide.system.war;

import com.populaire.projetguerrefroide.component.Front;
import com.populaire.projetguerrefroide.component.FrontMutView;
import io.github.elebras1.flecs.Field;
import io.github.elebras1.flecs.Iter;
import io.github.elebras1.flecs.World;

public class FrontStrengthResetSystem {

    public FrontStrengthResetSystem(World ecsWorld, long phaseId) {
        ecsWorld.system("FrontStrengthResetSystem")
            .kind(phaseId)
            .with(Front.class)
            .iter(this::reset);
    }

    private void reset(Iter iter) {
        Field<Front> frontField = iter.field(Front.class, 0);
        for (int i = 0; i < iter.count(); i++) {
            FrontMutView front = frontField.getMutView(i);
            front.attackerStrength(0f);
            front.defenderStrength(0f);
            front.attackerAdvancing(0f);
            front.defenderAdvancing(0f);
            front.attackerAdvancingUnits(0);
            front.defenderAdvancingUnits(0);
        }
    }
}
