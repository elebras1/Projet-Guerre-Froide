package com.populaire.projetguerrefroide.system.war;

import com.github.tommyettinger.ds.LongList;
import com.populaire.projetguerrefroide.component.Truce;
import com.populaire.projetguerrefroide.component.TruceView;
import com.populaire.projetguerrefroide.simulation.EcsConstants;
import com.populaire.projetguerrefroide.system.politics.PoliticsUtils;
import io.github.elebras1.flecs.Field;
import io.github.elebras1.flecs.Flecs;
import io.github.elebras1.flecs.Iter;
import io.github.elebras1.flecs.World;

public class TruceExpirySystem {
    private final EcsConstants ecsConstants;
    private final LongList expiredTruces = new LongList();

    public TruceExpirySystem(World ecsWorld, EcsConstants ecsConstants, long phaseId) {
        this.ecsConstants = ecsConstants;
        ecsWorld.system("TruceExpirySystem")
            .kind(phaseId)
            .with(Truce.class, Flecs.Wildcard)
            .run(this::expire);
    }

    private void expire(Iter iter) {
        World world = iter.stage();
        int today = PoliticsUtils.today(world, this.ecsConstants);
        this.expiredTruces.clear();
        while (iter.next()) {
            Field<Truce> truceField = iter.field(Truce.class, 0);
            for (int i = 0; i < iter.count(); i++) {
                TruceView truce = truceField.getMutView(i);
                if (truce.endDay() > today) {
                    continue;
                }
                this.expiredTruces.add(iter.entity(i));
                this.expiredTruces.add(iter.pair(0) & 0xFFFFFFFFL);
            }
        }
        for (int i = 0; i < this.expiredTruces.size(); i += 2) {
            world.obtainEntity(this.expiredTruces.get(i)).remove(Truce.class, this.expiredTruces.get(i + 1));
        }
    }
}
