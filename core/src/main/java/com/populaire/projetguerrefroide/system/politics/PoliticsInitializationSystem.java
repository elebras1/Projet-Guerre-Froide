package com.populaire.projetguerrefroide.system.politics;

import com.populaire.projetguerrefroide.component.*;
import com.populaire.projetguerrefroide.simulation.EcsConstants;
import io.github.elebras1.flecs.Field;
import io.github.elebras1.flecs.Iter;
import io.github.elebras1.flecs.World;

import static com.populaire.projetguerrefroide.simulation.Constants.IDEOLOGY_COUNT;

public class PoliticsInitializationSystem {
    private final EcsConstants ecsConstants;

    public PoliticsInitializationSystem(World ecsWorld, EcsConstants ecsConstants, long phaseId) {
        this.ecsConstants = ecsConstants;
        ecsWorld.system("CountryPoliticsInitializationSystem")
            .kind(phaseId)
            .with(Country.class)
            .with(CountryPolitics.class)
            .iter(this::initializeCountries);
        ecsWorld.system("PopulationIdeologyInitializationSystem")
            .kind(phaseId)
            .with(Population.class)
            .with(PopulationIdeology.class)
            .iter(this::initializePopulations);
    }

    private void initializeCountries(Iter iter) {
        Field<Country> countryField = iter.field(Country.class, 0);
        Field<CountryPolitics> politicsField = iter.field(CountryPolitics.class, 1);
        for (int i = 0; i < iter.count(); i++) {
            CountryPoliticsMutView politics = politicsField.getMutView(i);
            CountryView country = countryField.getMutView(i);
            politics.politicalPowerLawId(PoliticsUtils.politicalPowerLaw(iter.stage(), country));
        }
    }

    private void initializePopulations(Iter iter) {
        World world = iter.stage();
        Field<Population> populationField = iter.field(Population.class, 0);
        Field<PopulationIdeology> ideologyField = iter.field(PopulationIdeology.class, 1);
        long countryId = 0;
        CountryPoliticsView politics = null;
        int rulingIndex = -1;
        float startTotal = 0f;
        for (int i = 0; i < iter.count(); i++) {
            PopulationView population = populationField.getMutView(i);
            if (population.countryId() == 0) {
                continue;
            }
            if (population.countryId() != countryId) {
                countryId = population.countryId();
                politics = world.obtainEntityView(countryId).getView(CountryPolitics.class);
                rulingIndex = this.ecsConstants.ideologyIndex(world.obtainEntityView(countryId).<CountryView>getView(Country.class).ideologyId());
                startTotal = 0f;
                for (int k = 0; k < IDEOLOGY_COUNT; k++) {
                    startTotal += politics.startPopularity(k);
                }
            }
            PopulationIdeologyMutView ideology = ideologyField.getMutView(i);
            for (int k = 0; k < IDEOLOGY_COUNT; k++) {
                ideology.shares(k, startTotal > 0f ? politics.startPopularity(k) : (k == rulingIndex ? 1f : 0f));
            }
        }
    }
}
