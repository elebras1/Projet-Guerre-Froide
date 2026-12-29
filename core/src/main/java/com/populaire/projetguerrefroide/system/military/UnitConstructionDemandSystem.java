package com.populaire.projetguerrefroide.system.military;

import io.github.elebras1.flecs.EntityView;
import io.github.elebras1.flecs.Field;
import io.github.elebras1.flecs.Iter;
import io.github.elebras1.flecs.World;
import com.populaire.projetguerrefroide.component.*;

import static com.populaire.projetguerrefroide.simulation.Constants.STATE_OWNER;

public class UnitConstructionDemandSystem {

    public UnitConstructionDemandSystem(World ecsWorld, long phaseId) {
        ecsWorld.system("UnitConstructionDemandSystem")
            .kind(phaseId)
            .with(UnitConstruction.class)
            .iter(this::demand);
    }

    private void demand(Iter iter) {
        long countryId = 0;
        CountryMarketMutView countryMarket = null;
        CountryInvestmentMutView countryInvestment = null;
        CountryBudgetView countryBudget = null;

        Field<UnitConstruction> constructionField = iter.field(UnitConstruction.class, 0);
        for (int i = 0; i < iter.count(); i++) {
            UnitConstructionMutView construction = constructionField.getMutView(i);

            if (construction.countryId() != countryId) {
                countryId = construction.countryId();
                EntityView country = iter.stage().obtainEntityView(countryId);
                countryMarket = country.getMutView(CountryMarket.class);
                countryInvestment = country.getMutView(CountryInvestment.class);
                countryBudget = country.getMutView(CountryBudget.class);
            }

            double cost = 0.0;
            for (int k = 0; k < construction.goodIndexesLength(); k++) {
                int goodIndex = construction.goodIndexes(k);
                if (goodIndex < 0) {
                    break;
                }
                cost += (double) Math.min(construction.goodsLeft(k), construction.dailyGoods(k)) * countryMarket.goodBudgetPrices(goodIndex);
            }

            double available = Math.max(0.0, countryMarket.treasury() - countryBudget.reservedNeeds() - countryInvestment.plannedToday(STATE_OWNER));
            float ratio = cost > available ? (float) (available / cost) : 1f;
            countryInvestment.plannedToday(STATE_OWNER, countryInvestment.plannedToday(STATE_OWNER) + cost * ratio);

            for (int k = 0; k < construction.goodIndexesLength(); k++) {
                int goodIndex = construction.goodIndexes(k);
                if (goodIndex < 0) {
                    break;
                }
                float demanded = Math.min(construction.goodsLeft(k), construction.dailyGoods(k)) * ratio;
                construction.demandedGoods(k, demanded);
                countryMarket.goodDemandAmounts(goodIndex, countryMarket.goodDemandAmounts(goodIndex) + demanded);
                countryMarket.goodDeferrableDemandAmounts(goodIndex, countryMarket.goodDeferrableDemandAmounts(goodIndex) + demanded);
            }
        }
    }
}
