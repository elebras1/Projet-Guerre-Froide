package com.populaire.projetguerrefroide.system.market;

import com.populaire.projetguerrefroide.component.*;
import io.github.elebras1.flecs.Field;
import io.github.elebras1.flecs.Iter;
import io.github.elebras1.flecs.World;

import static com.populaire.projetguerrefroide.simulation.Constants.*;

public class LivingStandardSystem {

    public LivingStandardSystem(World ecsWorld, long phaseId) {
        ecsWorld.system("LivingStandardSystem")
            .kind(phaseId)
            .with(CountryMarket.class)
            .with(CountryDemographics.class)
            .multiThreaded()
            .iter(this::measure);
    }

    private void measure(Iter iter) {
        Field<CountryMarket> countryMarketField = iter.field(CountryMarket.class, 0);
        Field<CountryDemographics> countryDemographicsField = iter.field(CountryDemographics.class, 1);
        for (int i = 0; i < iter.count(); i++) {
            CountryMarketMutView countryMarket = countryMarketField.getMutView(i);
            CountryDemographicsView countryDemographics = countryDemographicsField.getMutView(i);
            double baskets = 0.0;
            long households = 0L;
            for (int p = 0; p < POP_TYPE_COUNT; p++) {
                baskets += countryMarket.everydayDemandUnitsByPopType(p);
                households += countryDemographics.totalByPopType(p);
            }
            if (households <= 0L) {
                continue;
            }
            float standard = (float) (baskets * NEEDS_SCALING_FACTOR / households);
            float trend = countryMarket.livingStandard();
            countryMarket.livingStandard(trend > 0f ? trend + (standard - trend) / LIVING_STANDARD_TREND_DAYS : standard);
        }
    }
}
