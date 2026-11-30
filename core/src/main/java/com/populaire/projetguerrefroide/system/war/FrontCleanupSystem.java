package com.populaire.projetguerrefroide.system.war;

import com.populaire.projetguerrefroide.component.Front;
import com.populaire.projetguerrefroide.component.FrontMutView;
import io.github.elebras1.flecs.Field;
import io.github.elebras1.flecs.Iter;
import io.github.elebras1.flecs.World;

public class FrontCleanupSystem {

    public FrontCleanupSystem(World ecsWorld, long phaseId) {
        ecsWorld.system("FrontCleanupSystem")
            .kind(phaseId)
            .with(Front.class)
            .iter(this::clean);
    }

    private void clean(Iter iter) {
        World world = iter.stage();
        Field<Front> frontField = iter.field(Front.class, 0);
        for (int i = 0; i < iter.count(); i++) {
            FrontMutView front = frontField.getMutView(i);
            if (front.attackerProvinces() + front.defenderProvinces() == 0 || !world.isAlive(front.warId())) {
                world.obtainEntityView(iter.entity(i)).destruct();
            }
        }
    }
}
