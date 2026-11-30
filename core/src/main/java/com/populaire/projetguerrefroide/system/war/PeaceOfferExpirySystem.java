package com.populaire.projetguerrefroide.system.war;

import com.populaire.projetguerrefroide.component.PeaceOffer;
import com.populaire.projetguerrefroide.component.PeaceOfferMutView;
import com.populaire.projetguerrefroide.component.PeaceTreaty;
import io.github.elebras1.flecs.Field;
import io.github.elebras1.flecs.Iter;
import io.github.elebras1.flecs.World;

public class PeaceOfferExpirySystem {

    public PeaceOfferExpirySystem(World ecsWorld, long phaseId) {
        ecsWorld.system("PeaceOfferExpirySystem")
            .kind(phaseId)
            .with(PeaceOffer.class)
            .iter(this::expire);
    }

    private void expire(Iter iter) {
        World world = iter.stage();
        Field<PeaceOffer> offerField = iter.field(PeaceOffer.class, 0);
        for (int i = 0; i < iter.count(); i++) {
            long warId = offerField.<PeaceOfferMutView>getMutView(i).warId();
            if (!world.isAlive(warId) || world.obtainEntityView(warId).has(PeaceTreaty.class)) {
                world.obtainEntityView(iter.entity(i)).destruct();
            }
        }
    }
}
