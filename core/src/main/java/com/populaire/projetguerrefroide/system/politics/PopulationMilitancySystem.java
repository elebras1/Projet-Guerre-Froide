package com.populaire.projetguerrefroide.system.politics;

import com.populaire.projetguerrefroide.component.*;
import com.populaire.projetguerrefroide.simulation.EcsConstants;
import io.github.elebras1.flecs.EntityView;
import io.github.elebras1.flecs.Field;
import io.github.elebras1.flecs.Iter;
import io.github.elebras1.flecs.World;

import static com.populaire.projetguerrefroide.simulation.Constants.*;

public class PopulationMilitancySystem {
    private final EcsConstants ecsConstants;
    private final float[] oppositionPositions = new float[IDEOLOGY_COUNT];

    public PopulationMilitancySystem(World ecsWorld, EcsConstants ecsConstants, long phaseId) {
        this.ecsConstants = ecsConstants;
        ecsWorld.system("PopulationMilitancySystem")
            .kind(phaseId)
            .with(Population.class)
            .with(PopulationIdeology.class)
            .iter(this::update);
    }

    private void update(Iter iter) {
        World world = iter.stage();
        if (!PoliticsUtils.isPoliticsDay(world, this.ecsConstants)) {
            return;
        }
        boolean equilibrium = PoliticsUtils.isFirstPoliticsDay(world, this.ecsConstants);
        Field<Population> populationField = iter.field(Population.class, 0);
        Field<PopulationIdeology> ideologyField = iter.field(PopulationIdeology.class, 1);
        long countryId = 0;
        int rulingIndex = -1;
        float pressure = 1f;
        float exhaustion = 0f;
        boolean reform = false;
        for (int i = 0; i < iter.count(); i++) {
            PopulationMutView population = populationField.getMutView(i);
            if (population.countryId() == 0 || population.amount() <= 0) {
                continue;
            }
            if (population.countryId() != countryId) {
                countryId = population.countryId();
                EntityView country = world.obtainEntityView(countryId);
                rulingIndex = this.ecsConstants.ideologyIndex(country.<CountryView>getView(Country.class).ideologyId());
                CountryPoliticalPolicyView policy = country.getView(CountryPoliticalPolicy.class);
                pressure = Math.max(0f, 1f + policy.politicalRadicalism() - policy.suppression());
                exhaustion = MIL_WAR_EXHAUSTION * pressure * country.<CountryExhaustionView>getView(CountryExhaustion.class).value()
                    * Math.max(0f, 1f + country.<CountryModifierEffectsView>getView(CountryModifierEffects.class).exhaustionMilitancy());
                long oppositionLawId = country.<CountryPoliticsView>getView(CountryPolitics.class).pendingOppositionLawId();
                reform = oppositionLawId != 0;
                if (reform) {
                    LawView law = world.obtainEntityView(oppositionLawId).getView(Law.class);
                    for (int k = 0; k < IDEOLOGY_COUNT; k++) {
                        this.oppositionPositions[k] = Math.max(0f, -law.ideologyPositions(k));
                    }
                }
            }
            PopulationIdeologyView ideology = ideologyField.getMutView(i);
            float rulingShare = rulingIndex >= 0 ? ideology.shares(rulingIndex) : 0f;
            float everyday = population.everydayNeedsSatisfaction();
            float rising = MIL_NO_LIFE_NEED * Math.max(0f, NEEDS_REFERENCE - population.lifeNeedsSatisfaction())
                + MIL_LACK_EVERYDAY_NEED * Math.max(0f, NEEDS_REFERENCE - everyday);
            float easing = MIL_HAS_EVERYDAY_NEED * Math.max(0f, everyday - NEEDS_REFERENCE)
                + MIL_HAS_LUXURY_NEED * Math.max(0f, population.luxuryNeedsSatisfaction() - NEEDS_REFERENCE)
                + MIL_RULING_PARTY * rulingShare;
            float input = rising * pressure - easing;
            float militancy = equilibrium ? input / (1f - POLITICAL_PERSISTENCE) : POLITICAL_PERSISTENCE * population.militancy() + input;
            militancy += exhaustion;
            if (reform) {
                float opposition = 0f;
                for (int k = 0; k < IDEOLOGY_COUNT; k++) {
                    opposition += ideology.shares(k) * this.oppositionPositions[k];
                }
                militancy += MIL_REFORM_IMPACT * opposition;
            }
            population.militancy(Math.clamp(militancy, 0f, MAX_MILITANCY));
        }
    }
}
