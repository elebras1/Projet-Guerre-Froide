package com.populaire.projetguerrefroide.system.war;

import com.populaire.projetguerrefroide.component.CountryCasualties;
import com.populaire.projetguerrefroide.component.CountryCasualtiesMutView;
import com.populaire.projetguerrefroide.component.CountryDemographics;
import com.populaire.projetguerrefroide.component.CountryDemographicsView;
import com.populaire.projetguerrefroide.component.CountryExhaustion;
import com.populaire.projetguerrefroide.component.CountryExhaustionMutView;
import com.populaire.projetguerrefroide.simulation.EcsConstants;
import io.github.elebras1.flecs.Field;
import io.github.elebras1.flecs.Iter;
import io.github.elebras1.flecs.World;

import static com.populaire.projetguerrefroide.simulation.Constants.DAYS_PER_YEAR;
import static com.populaire.projetguerrefroide.simulation.Constants.EXHAUSTION_PEACE_DECAY;
import static com.populaire.projetguerrefroide.simulation.Constants.EXHAUSTION_PER_DEATH_PERCENT;
import static com.populaire.projetguerrefroide.simulation.Constants.EXHAUSTION_PER_OCCUPATION_YEAR;
import static com.populaire.projetguerrefroide.simulation.Constants.EXHAUSTION_PER_WAR_YEAR;
import static com.populaire.projetguerrefroide.simulation.Constants.MAX_WAR_EXHAUSTION;

public class CountryExhaustionSystem {
    private final EcsConstants ecsConstants;

    public CountryExhaustionSystem(World ecsWorld, EcsConstants ecsConstants, long phaseId) {
        this.ecsConstants = ecsConstants;
        ecsWorld.system("CountryExhaustionSystem")
            .kind(phaseId)
            .with(CountryExhaustion.class)
            .with(CountryCasualties.class)
            .with(CountryDemographics.class)
            .iter(this::update);
    }

    private void update(Iter iter) {
        World world = iter.stage();
        Field<CountryExhaustion> exhaustionField = iter.field(CountryExhaustion.class, 0);
        Field<CountryCasualties> casualtiesField = iter.field(CountryCasualties.class, 1);
        Field<CountryDemographics> demographicsField = iter.field(CountryDemographics.class, 2);
        for (int i = 0; i < iter.count(); i++) {
            CountryExhaustionMutView exhaustion = exhaustionField.getMutView(i);
            float value = exhaustion.value();
            if (!WarUtils.atWar(world, this.ecsConstants, iter.entity(i))) {
                exhaustion.value(value * (1f - EXHAUSTION_PEACE_DECAY / DAYS_PER_YEAR));
                continue;
            }
            float occupied = exhaustion.ownedValue() > 0f ? exhaustion.occupiedValue() / exhaustion.ownedValue() : 0f;
            value += (EXHAUSTION_PER_WAR_YEAR + EXHAUSTION_PER_OCCUPATION_YEAR * occupied) / DAYS_PER_YEAR;
            value += EXHAUSTION_PER_DEATH_PERCENT * deathPercent(casualtiesField.getMutView(i), demographicsField.getMutView(i));
            exhaustion.value(Math.min(MAX_WAR_EXHAUSTION, value));
            exhaustion.ownedValue(0f);
            exhaustion.occupiedValue(0f);
        }
    }

    private static float deathPercent(CountryCasualtiesMutView casualties, CountryDemographicsView demographics) {
        float deaths = 0f;
        for (int p = 0; p < casualties.deathsLength(); p++) {
            deaths += casualties.deaths(p);
        }
        float population = (float) demographics.totalChildren() + demographics.totalAdults() + demographics.totalSeniors();
        return population > 0f ? 100f * deaths / population : 0f;
    }
}
