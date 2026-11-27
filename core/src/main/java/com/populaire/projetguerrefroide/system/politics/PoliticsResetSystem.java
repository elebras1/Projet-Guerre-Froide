package com.populaire.projetguerrefroide.system.politics;

import com.populaire.projetguerrefroide.component.CountryPolitics;
import com.populaire.projetguerrefroide.component.CountryPoliticsMutView;
import com.populaire.projetguerrefroide.simulation.EcsConstants;
import io.github.elebras1.flecs.Field;
import io.github.elebras1.flecs.Iter;
import io.github.elebras1.flecs.World;

import static com.populaire.projetguerrefroide.simulation.Constants.IDEOLOGY_COUNT;

public class PoliticsResetSystem {
    private final EcsConstants ecsConstants;

    public PoliticsResetSystem(World ecsWorld, EcsConstants ecsConstants, long phaseId) {
        this.ecsConstants = ecsConstants;
        ecsWorld.system("PoliticsResetSystem")
            .kind(phaseId)
            .with(CountryPolitics.class)
            .iter(this::reset);
    }

    private void reset(Iter iter) {
        if (!PoliticsUtils.isPoliticsDay(iter.stage(), this.ecsConstants)) {
            return;
        }
        Field<CountryPolitics> politicsField = iter.field(CountryPolitics.class, 0);
        for (int i = 0; i < iter.count(); i++) {
            CountryPoliticsMutView politics = politicsField.getMutView(i);
            for (int k = 0; k < IDEOLOGY_COUNT; k++) {
                politics.popularity(k, 0f);
                politics.voteIntentions(k, 0f);
            }
            politics.militancy(0f);
            politics.consciousness(0f);
            politics.populationSum(0d);
            politics.politicalWeightSum(0d);
            politics.lawSupportSum(0d);
        }
    }
}
