package com.populaire.projetguerrefroide.system.war;

import com.populaire.projetguerrefroide.component.AllyCall;
import com.populaire.projetguerrefroide.component.AllyCallMutView;
import com.populaire.projetguerrefroide.component.PeaceTreaty;
import io.github.elebras1.flecs.Field;
import io.github.elebras1.flecs.Iter;
import io.github.elebras1.flecs.World;

public class AllyCallExpirySystem {

    public AllyCallExpirySystem(World ecsWorld, long phaseId) {
        ecsWorld.system("AllyCallExpirySystem")
            .kind(phaseId)
            .with(AllyCall.class)
            .iter(this::expire);
    }

    private void expire(Iter iter) {
        World world = iter.stage();
        Field<AllyCall> callField = iter.field(AllyCall.class, 0);
        for (int i = 0; i < iter.count(); i++) {
            long warId = callField.<AllyCallMutView>getMutView(i).warId();
            if (!world.isAlive(warId) || world.obtainEntityView(warId).has(PeaceTreaty.class)) {
                world.obtainEntityView(iter.entity(i)).destruct();
            }
        }
    }
}
