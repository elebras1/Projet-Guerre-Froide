package com.populaire.projetguerrefroide.system.market;

import com.populaire.projetguerrefroide.component.*;
import com.populaire.projetguerrefroide.simulation.EcsConstants;
import io.github.elebras1.flecs.Field;
import io.github.elebras1.flecs.Iter;
import io.github.elebras1.flecs.World;

import static com.populaire.projetguerrefroide.simulation.Constants.*;

public class HouseholdPreferenceSystem {
    private final EcsConstants ecsConstants;

    public HouseholdPreferenceSystem(World ecsWorld, EcsConstants ecsConstants, long phaseId) {
        this.ecsConstants = ecsConstants;
        ecsWorld.system("HouseholdPreferenceSystem")
            .kind(phaseId)
            .with(CountryMarket.class)
            .with(CountryDevelopment.class)
            .multiThreaded()
            .iter(this::prefer);
    }

    private void prefer(Iter iter) {
        float[] costs = this.ecsConstants.goodCosts();
        float[] basketShares = this.ecsConstants.householdBasketShares();
        boolean[] networkGoods = this.ecsConstants.networkGoods();
        Field<CountryMarket> countryMarketField = iter.field(CountryMarket.class, 0);
        Field<CountryDevelopment> countryDevelopmentField = iter.field(CountryDevelopment.class, 1);
        for (int i = 0; i < iter.count(); i++) {
            CountryMarketMutView countryMarket = countryMarketField.getMutView(i);
            CountryDevelopmentView countryDevelopment = countryDevelopmentField.getMutView(i);
            float householdAccess = countryDevelopment.householdAccess();
            double priceLevel = 0.0;
            for (int g = 0; g < GOOD_COUNT; g++) {
                priceLevel += basketShares[g] * countryMarket.goodPrices(g) / costs[g];
            }
            for (int g = 0; g < GOOD_COUNT; g++) {
                float preference = priceLevel > 0.0 ? MarketUtils.preference(countryMarket.goodPrices(g) / costs[g] / priceLevel) : 1f;
                countryMarket.goodPreferences(g, preference * (networkGoods[g] ? householdAccess : 1f));
            }
        }
    }
}
