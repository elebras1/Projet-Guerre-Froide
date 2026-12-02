package com.populaire.projetguerrefroide.system.territory;

import com.populaire.projetguerrefroide.component.ProvinceTransfer;
import io.github.elebras1.flecs.Iter;
import io.github.elebras1.flecs.World;

public class ProvinceTransferEndSystem {

    public ProvinceTransferEndSystem(World ecsWorld, long phaseId) {
        ecsWorld.system("ProvinceTransferEndSystem")
            .kind(phaseId)
            .with(ProvinceTransfer.class)
            .iter(this::end);
    }

    private void end(Iter iter) {
        World world = iter.stage();
        for (int i = 0; i < iter.count(); i++) {
            world.obtainEntity(iter.entity(i)).remove(ProvinceTransfer.class);
        }
    }
}
