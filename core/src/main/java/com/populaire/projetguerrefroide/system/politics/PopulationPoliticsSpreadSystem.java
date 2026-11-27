package com.populaire.projetguerrefroide.system.politics;

import com.populaire.projetguerrefroide.component.*;
import com.populaire.projetguerrefroide.simulation.EcsConstants;
import io.github.elebras1.flecs.EntityView;
import io.github.elebras1.flecs.Field;
import io.github.elebras1.flecs.Iter;
import io.github.elebras1.flecs.World;

import static com.populaire.projetguerrefroide.simulation.Constants.IDEOLOGY_COUNT;

public class PopulationPoliticsSpreadSystem {
    private final EcsConstants ecsConstants;
    private final float[] lawPositions = new float[IDEOLOGY_COUNT];

    public PopulationPoliticsSpreadSystem(World ecsWorld, EcsConstants ecsConstants, long phaseId) {
        this.ecsConstants = ecsConstants;
        ecsWorld.system("PopulationPoliticsSpreadSystem")
            .kind(phaseId)
            .with(Population.class)
            .with(PopulationType.class)
            .with(PopulationIdeology.class)
            .iter(this::spread);
    }

    private void spread(Iter iter) {
        World world = iter.stage();
        if (!PoliticsUtils.isPoliticsDay(world, this.ecsConstants)) {
            return;
        }
        PopulationTypeView populationType = iter.field(PopulationType.class, 1).getView(0);
        int typeIndex = populationType.index();
        Field<Population> populationField = iter.field(Population.class, 0);
        Field<PopulationIdeology> ideologyField = iter.field(PopulationIdeology.class, 2);
        long countryId = 0;
        CountryPoliticsMutView politics = null;
        int rulingIndex = -1;
        float typeWeight = 0f;
        boolean partyMembers = false;
        boolean enacting = false;
        for (int i = 0; i < iter.count(); i++) {
            PopulationView population = populationField.getMutView(i);
            if (population.countryId() == 0 || population.amount() <= 0) {
                continue;
            }
            if (population.countryId() != countryId) {
                countryId = population.countryId();
                EntityView country = world.obtainEntityView(countryId);
                politics = country.getMutView(CountryPolitics.class);
                rulingIndex = this.ecsConstants.ideologyIndex(country.<CountryView>getView(Country.class).ideologyId());
                typeWeight = 0f;
                partyMembers = false;
                if (politics.politicalPowerLawId() != 0) {
                    LawView powerLaw = world.obtainEntityView(politics.politicalPowerLawId()).getView(Law.class);
                    typeWeight = powerLaw.politicalWeights(typeIndex);
                    partyMembers = powerLaw.partyMembers();
                }
                enacting = politics.enactingLawId() != 0;
                if (enacting) {
                    LawView law = world.obtainEntityView(politics.enactingLawId()).getView(Law.class);
                    for (int k = 0; k < IDEOLOGY_COUNT; k++) {
                        this.lawPositions[k] = law.ideologyPositions(k);
                    }
                }
            }
            PopulationIdeologyView ideology = ideologyField.getMutView(i);
            double amount = population.amount();
            float weight = typeWeight;
            if (partyMembers) {
                weight *= rulingIndex >= 0 ? ideology.shares(rulingIndex) : 0f;
            }
            double politicalAmount = amount * weight;
            float support = 0f;
            for (int k = 0; k < IDEOLOGY_COUNT; k++) {
                float share = ideology.shares(k);
                politics.popularity(k, politics.popularity(k) + (float) (amount * share));
                politics.voteIntentions(k, politics.voteIntentions(k) + (float) (politicalAmount * share));
                if (enacting) {
                    support += share * this.lawPositions[k];
                }
            }
            politics.populationSum(politics.populationSum() + amount);
            politics.politicalWeightSum(politics.politicalWeightSum() + politicalAmount);
            politics.lawSupportSum(politics.lawSupportSum() + politicalAmount * support);
            politics.militancy(politics.militancy() + (float) (amount * population.militancy()));
            politics.consciousness(politics.consciousness() + (float) (amount * population.consciousness()));
        }
    }
}
