package com.populaire.projetguerrefroide.system.military;

import io.github.elebras1.flecs.Field;
import io.github.elebras1.flecs.Iter;
import io.github.elebras1.flecs.World;
import com.populaire.projetguerrefroide.component.*;
import com.populaire.projetguerrefroide.system.market.MarketUtils;

public class MilitarySupplyPurchaseSystem {

    public MilitarySupplyPurchaseSystem(World ecsWorld, long phaseId) {
        ecsWorld.system("MilitarySupplyPurchaseSystem")
            .kind(phaseId)
            .with(CountryMarket.class)
            .with(CountryMilitary.class)
            .iter(this::purchase);
    }

    private void purchase(Iter iter) {
        Field<CountryMarket> countryMarketField = iter.field(CountryMarket.class, 0);
        Field<CountryMilitary> countryMilitaryField = iter.field(CountryMilitary.class, 1);
        for (int i = 0; i < iter.count(); i++) {
            CountryMarketMutView countryMarket = countryMarketField.getMutView(i);
            CountryMilitaryMutView countryMilitary = countryMilitaryField.getMutView(i);

            double paid = 0.0;
            double neededValue = 0.0;
            for (int g = 0; g < countryMilitary.demandedAmountsLength(); g++) {
                neededValue += (double) countryMilitary.supplyNeeds(g) * countryMarket.goodPrices(g);
                float demanded = countryMilitary.demandedAmounts(g);
                float demand = countryMarket.goodDemandAmounts(g);
                if (demanded <= 0f || demand <= 0f) {
                    continue;
                }
                float delivered = demanded * MarketUtils.deliveredShare(countryMarket, g, false);
                double cost = (double) delivered * countryMarket.goodPrices(g);
                countryMarket.goodRevenues(g, countryMarket.goodRevenues(g) + cost);
                paid += cost;
            }
            countryMarket.treasury(countryMarket.treasury() - paid);
            countryMilitary.spentToday(paid);
            countryMilitary.supplySatisfaction(neededValue > 0.0 ? (float) (paid / neededValue) : 1f);
        }
    }
}
