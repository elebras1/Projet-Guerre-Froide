package com.populaire.projetguerrefroide.system.politics;

import com.populaire.projetguerrefroide.component.*;
import com.populaire.projetguerrefroide.simulation.EcsConstants;
import com.populaire.projetguerrefroide.system.population.StrataUtils;
import io.github.elebras1.flecs.Field;
import io.github.elebras1.flecs.Iter;
import io.github.elebras1.flecs.World;

import static com.populaire.projetguerrefroide.simulation.Constants.*;

public class PopulationConsciousnessSystem {
    private final EcsConstants ecsConstants;

    public PopulationConsciousnessSystem(World ecsWorld, EcsConstants ecsConstants, long phaseId) {
        this.ecsConstants = ecsConstants;
        ecsWorld.system("PopulationConsciousnessSystem")
            .kind(phaseId)
            .with(Population.class)
            .with(PopulationType.class)
            .iter(this::update);
    }

    private void update(Iter iter) {
        World world = iter.stage();
        if (!PoliticsUtils.isPoliticsDay(world, this.ecsConstants)) {
            return;
        }
        boolean equilibrium = PoliticsUtils.isFirstPoliticsDay(world, this.ecsConstants);
        PopulationTypeView populationType = iter.field(PopulationType.class, 1).getView(0);
        int typeIndex = populationType.index();
        float clergyFactor = this.ecsConstants.popTypeStrata()[typeIndex] == StrataUtils.POOR_STRATA ? CON_POOR_CLERGY : CON_MIDRICH_CLERGY;
        boolean[] religious = this.ecsConstants.religiousPopTypes();
        Field<Population> populationField = iter.field(Population.class, 0);
        long countryId = 0;
        long provinceId = 0;
        float lawConsciousness = 0f;
        float clergyShare = 0f;
        for (int i = 0; i < iter.count(); i++) {
            PopulationMutView population = populationField.getMutView(i);
            if (population.countryId() == 0 || population.amount() <= 0) {
                continue;
            }
            if (population.countryId() != countryId) {
                countryId = population.countryId();
                lawConsciousness = world.obtainEntityView(countryId).<CountryPoliticalPolicyView>getView(CountryPoliticalPolicy.class).politicalConsciousness();
            }
            if (population.provinceId() != provinceId) {
                provinceId = population.provinceId();
                DemographicsView demographics = world.obtainEntityView(provinceId).getView(Demographics.class);
                float clergy = 0f;
                for (int p = 0; p < POP_TYPE_COUNT; p++) {
                    if (religious[p]) {
                        clergy += demographics.totalByPopType(p);
                    }
                }
                clergyShare = demographics.totalPopulation() > 0 ? clergy / demographics.totalPopulation() : 0f;
            }
            float input = CON_LUXURY_GOODS * population.luxuryNeedsSatisfaction()
                + CON_LITERACY * population.literacy() * Math.max(0f, 1f + lawConsciousness)
                - clergyShare * clergyFactor;
            float consciousness = equilibrium ? input / (1f - POLITICAL_PERSISTENCE) : POLITICAL_PERSISTENCE * population.consciousness() + input;
            population.consciousness(Math.clamp(consciousness, 0f, MAX_CONSCIOUSNESS));
        }
    }
}
