package com.populaire.projetguerrefroide.system.war;

import com.populaire.projetguerrefroide.component.CountryRebellion;
import com.populaire.projetguerrefroide.simulation.EcsConstants;
import com.populaire.projetguerrefroide.system.politics.PoliticsUtils;
import io.github.elebras1.flecs.Iter;
import io.github.elebras1.flecs.World;

import static com.populaire.projetguerrefroide.simulation.Constants.MILITARY_AI_DAYS;

public class CountryRebellionResetSystem {
    private final EcsConstants ecsConstants;

    public CountryRebellionResetSystem(World ecsWorld, EcsConstants ecsConstants, long phaseId) {
        this.ecsConstants = ecsConstants;
        ecsWorld.system("CountryRebellionResetSystem")
            .kind(phaseId)
            .with(CountryRebellion.class)
            .iter(this::reset);
    }

    private void reset(Iter iter) {
        if (PoliticsUtils.today(iter.stage(), this.ecsConstants) % MILITARY_AI_DAYS == 0) {
            iter.table().resetColumn(CountryRebellion.class);
        }
    }
}
