package com.populaire.projetguerrefroide.system.war;

import com.populaire.projetguerrefroide.component.Formation;
import com.populaire.projetguerrefroide.component.FormationStrength;
import com.populaire.projetguerrefroide.component.FormationStrengthMutView;
import io.github.elebras1.flecs.Field;
import io.github.elebras1.flecs.Iter;
import io.github.elebras1.flecs.World;

public class FormationDisbandSystem {

    public FormationDisbandSystem(World ecsWorld, long phaseId) {
        ecsWorld.system("FormationDisbandSystem")
            .kind(phaseId)
            .with(Formation.class)
            .with(FormationStrength.class)
            .iter(this::disband);
    }

    private void disband(Iter iter) {
        World world = iter.stage();
        Field<FormationStrength> strengthField = iter.field(FormationStrength.class, 1);
        for (int i = 0; i < iter.count(); i++) {
            if (strengthField.<FormationStrengthMutView>getMutView(i).units() == 0) {
                world.obtainEntityView(iter.entity(i)).destruct();
            }
        }
    }
}
