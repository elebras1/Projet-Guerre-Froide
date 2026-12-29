package com.populaire.projetguerrefroide.system.military;

import io.github.elebras1.flecs.EntityView;
import io.github.elebras1.flecs.Field;
import io.github.elebras1.flecs.Iter;
import io.github.elebras1.flecs.World;
import com.populaire.projetguerrefroide.component.*;
import com.populaire.projetguerrefroide.system.market.MarketUtils;

import static com.populaire.projetguerrefroide.simulation.Constants.STATE_OWNER;

public class UnitConstructionPurchaseSystem {

    public UnitConstructionPurchaseSystem(World ecsWorld, long phaseId) {
        ecsWorld.system("UnitConstructionPurchaseSystem")
            .kind(phaseId)
            .with(UnitConstruction.class)
            .iter(this::purchase);
    }

    private void purchase(Iter iter) {
        long countryId = 0;
        CountryMarketMutView countryMarket = null;
        CountryInvestmentMutView countryInvestment = null;

        Field<UnitConstruction> constructionField = iter.field(UnitConstruction.class, 0);
        for (int i = 0; i < iter.count(); i++) {
            UnitConstructionMutView construction = constructionField.getMutView(i);

            if (construction.countryId() != countryId) {
                countryId = construction.countryId();
                EntityView country = iter.stage().obtainEntityView(countryId);
                countryMarket = country.getMutView(CountryMarket.class);
                countryInvestment = country.getMutView(CountryInvestment.class);
            }

            double paid = 0.0;
            for (int k = 0; k < construction.goodIndexesLength(); k++) {
                int goodIndex = construction.goodIndexes(k);
                if (goodIndex < 0) {
                    break;
                }
                float demanded = construction.demandedGoods(k);
                float demand = countryMarket.goodDemandAmounts(goodIndex);
                if (demanded <= 0f || demand <= 0f) {
                    continue;
                }
                float delivered = demanded * MarketUtils.deliveredShare(countryMarket, goodIndex, true);
                double cost = (double) delivered * countryMarket.goodPrices(goodIndex);
                countryMarket.goodRevenues(goodIndex, countryMarket.goodRevenues(goodIndex) + cost);
                construction.goodsLeft(k, Math.max(0f, construction.goodsLeft(k) - delivered));
                paid += cost;
            }

            if (construction.daysLeft() > 0) {
                construction.daysLeft(construction.daysLeft() - 1);
            }

            countryMarket.treasury(countryMarket.treasury() - paid);
            double released = Math.min(paid, construction.committedCost());
            construction.committedCost(construction.committedCost() - released);
            countryInvestment.committed(STATE_OWNER, Math.max(0.0, countryInvestment.committed(STATE_OWNER) - released));
            countryInvestment.spentToday(STATE_OWNER, countryInvestment.spentToday(STATE_OWNER) + paid);
        }
    }
}
