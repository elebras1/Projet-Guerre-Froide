package com.populaire.projetguerrefroide.system.politics;

import com.populaire.projetguerrefroide.component.*;
import com.populaire.projetguerrefroide.simulation.EcsConstants;
import io.github.elebras1.flecs.EntityView;
import io.github.elebras1.flecs.Field;
import io.github.elebras1.flecs.Iter;
import io.github.elebras1.flecs.World;

import static com.populaire.projetguerrefroide.simulation.Constants.*;

public class PopulationIdeologySystem {
    private final EcsConstants ecsConstants;
    private final float[] weights = new float[IDEOLOGY_COUNT];

    public PopulationIdeologySystem(World ecsWorld, EcsConstants ecsConstants, long phaseId) {
        this.ecsConstants = ecsConstants;
        ecsWorld.system("PopulationIdeologySystem")
            .kind(phaseId)
            .with(Population.class)
            .with(PopulationType.class)
            .with(PopulationIdeology.class)
            .iter(this::update);
    }

    private void update(Iter iter) {
        World world = iter.stage();
        if (!PoliticsUtils.isPoliticsDay(world, this.ecsConstants)) {
            return;
        }
        PopulationTypeView populationType = iter.field(PopulationType.class, 1).getView(0);
        int typeIndex = populationType.index();
        boolean[] natural = this.ecsConstants.naturalIdeologies()[typeIndex];
        boolean[] radical = this.ecsConstants.radicalIdeologies();
        float monthlyCostOfRuling = COST_OF_RULING_PER_YEAR / MONTHS_PER_YEAR;
        Field<Population> populationField = iter.field(Population.class, 0);
        Field<PopulationIdeology> ideologyField = iter.field(PopulationIdeology.class, 2);
        long countryId = 0;
        int rulingIndex = -1;
        boolean elected = false;
        for (int i = 0; i < iter.count(); i++) {
            PopulationView population = populationField.getMutView(i);
            if (population.countryId() == 0 || population.amount() <= 0) {
                continue;
            }
            if (population.countryId() != countryId) {
                countryId = population.countryId();
                CountryView country = world.obtainEntityView(countryId).getView(Country.class);
                rulingIndex = this.ecsConstants.ideologyIndex(country.ideologyId());
                elected = world.obtainEntityView(country.governmentId()).has(ElectoralMechanism.class);
            }
            if (rulingIndex < 0) {
                continue;
            }
            PopulationIdeologyMutView ideology = ideologyField.getMutView(i);
            float ruling = ideology.shares(rulingIndex);
            float militancy = population.militancy();
            float discontent = ruling * IDEOLOGY_CHANGE_RATE * (militancy / MAX_MILITANCY) * (1f + population.consciousness() / MAX_CONSCIOUSNESS);
            this.moveToOpposition(ideology, rulingIndex, discontent, natural, radical, militancy >= MIL_RADICAL);
            if (elected) {
                float cost = Math.min(ideology.shares(rulingIndex), monthlyCostOfRuling);
                this.moveToOpposition(ideology, rulingIndex, cost, null, radical, false);
            }
        }
    }

    private void moveToOpposition(PopulationIdeologyMutView ideology, int rulingIndex, float amount, boolean[] natural, boolean[] radical, boolean radicalized) {
        if (amount <= 0f) {
            return;
        }
        float opposition = 1f - ideology.shares(rulingIndex);
        int naturalCount = 0;
        if (natural != null) {
            for (int k = 0; k < IDEOLOGY_COUNT; k++) {
                if (k != rulingIndex && natural[k]) {
                    naturalCount++;
                }
            }
        }
        float total = 0f;
        for (int k = 0; k < IDEOLOGY_COUNT; k++) {
            float weight = 0f;
            if (k != rulingIndex) {
                float existing = opposition > 0f ? ideology.shares(k) / opposition : 0f;
                if (natural == null) {
                    weight = existing;
                } else {
                    weight = (1f - NATURAL_ELECTORATE_SHARE) * existing + (naturalCount > 0 && natural[k] ? NATURAL_ELECTORATE_SHARE / naturalCount : 0f);
                }
                if (radicalized && radical[k]) {
                    weight *= RADICAL_ATTRACTION;
                }
            }
            this.weights[k] = weight;
            total += weight;
        }
        if (total <= 0f) {
            return;
        }
        ideology.shares(rulingIndex, ideology.shares(rulingIndex) - amount);
        for (int k = 0; k < IDEOLOGY_COUNT; k++) {
            if (this.weights[k] > 0f) {
                ideology.shares(k, ideology.shares(k) + amount * this.weights[k] / total);
            }
        }
    }
}
