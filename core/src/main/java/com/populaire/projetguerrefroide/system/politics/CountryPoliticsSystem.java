package com.populaire.projetguerrefroide.system.politics;

import com.populaire.projetguerrefroide.component.CountryPolitics;
import com.populaire.projetguerrefroide.component.CountryPoliticsMutView;
import com.populaire.projetguerrefroide.simulation.EcsConstants;
import io.github.elebras1.flecs.Field;
import io.github.elebras1.flecs.Iter;
import io.github.elebras1.flecs.World;

import static com.populaire.projetguerrefroide.simulation.Constants.*;

public class CountryPoliticsSystem {
    private final EcsConstants ecsConstants;

    public CountryPoliticsSystem(World ecsWorld, EcsConstants ecsConstants, long phaseId) {
        this.ecsConstants = ecsConstants;
        ecsWorld.system("CountryPoliticsSystem")
            .kind(phaseId)
            .with(CountryPolitics.class)
            .iter(this::update);
    }

    private void update(Iter iter) {
        if (!PoliticsUtils.isPoliticsDay(iter.stage(), this.ecsConstants)) {
            return;
        }
        Field<CountryPolitics> politicsField = iter.field(CountryPolitics.class, 0);
        for (int i = 0; i < iter.count(); i++) {
            CountryPoliticsMutView politics = politicsField.getMutView(i);
            double population = politics.populationSum();
            double politicalWeight = politics.politicalWeightSum();
            for (int k = 0; k < IDEOLOGY_COUNT; k++) {
                politics.popularity(k, population > 0d ? (float) (politics.popularity(k) / population) : 0f);
                politics.voteIntentions(k, politicalWeight > 0d ? (float) (politics.voteIntentions(k) / politicalWeight) : 0f);
            }
            politics.lawSupport(politicalWeight > 0d ? (float) (politics.lawSupportSum() / politicalWeight) : 0f);
            float militancy = population > 0d ? (float) (politics.militancy() / population) : 0f;
            politics.militancy(militancy);
            politics.consciousness(population > 0d ? (float) (politics.consciousness() / population) : 0f);
            float target = MAX_NATIONAL_UNITY * (1f - militancy / MAX_MILITANCY);
            politics.nationalUnity(politics.nationalUnity() + (1f - POLITICAL_PERSISTENCE) * (target - politics.nationalUnity()));
        }
    }
}
