package com.populaire.projetguerrefroide.simulation.request;

import com.populaire.projetguerrefroide.component.CountryCentralBank;
import com.populaire.projetguerrefroide.component.CountryCentralBankView;
import com.populaire.projetguerrefroide.component.CountryMarket;
import com.populaire.projetguerrefroide.component.CountryMarketView;
import com.populaire.projetguerrefroide.component.GlobalGood;
import com.populaire.projetguerrefroide.component.GlobalGoodView;
import com.populaire.projetguerrefroide.protocol.SimulationHeader;
import com.populaire.projetguerrefroide.protocol.request.RequestParams;
import com.populaire.projetguerrefroide.protocol.response.NationalMarket;
import com.populaire.projetguerrefroide.simulation.SimulationContext;
import com.populaire.projetguerrefroide.simulation.SimulationState;
import io.github.elebras1.flecs.EntityView;

import static com.populaire.projetguerrefroide.simulation.Constants.GOOD_COUNT;

public final class NationalMarketHandler extends RequestHandler<NationalMarket> {

    public NationalMarketHandler(SimulationContext simulationContext, SimulationState state, SimulationHeader header) {
        super(simulationContext, state, header);
    }

    @Override
    protected boolean fill(RequestParams params, NationalMarket response) {
        response.clear();
        long countryId = this.state.playerCountryId();
        if (countryId == 0) {
            return false;
        }
        EntityView country = this.ecsWorld.obtainEntityView(countryId);
        CountryMarketView market = country.getView(CountryMarket.class);
        CountryCentralBankView centralBank = country.getView(CountryCentralBank.class);
        GlobalGoodView globalGood = this.ecsWorld.obtainEntityView(this.ecsConstants.globalGood()).getView(GlobalGood.class);
        for (int g = 0; g < GOOD_COUNT; g++) {
            long goodId = globalGood.goodIds(g);
            response.addGood(this.catalog.goods().indexOf(goodId), this.group(goodId), market.goodProducedAmounts(g), market.goodDemandAmounts(g),
                market.goodPrices(g), centralBank.basePrices(g), market.goodStocks(g), market.goodImportedAmounts(g), market.goodExportedAmounts(g));
        }
        return true;
    }

    private int group(long goodId) {
        EntityView good = this.ecsWorld.obtainEntityView(goodId);
        if (good.has(this.ecsConstants.ressourceGoodTag())) {
            return NationalMarket.RESOURCE_GOODS;
        }
        if (good.has(this.ecsConstants.advancedGoodTag())) {
            return NationalMarket.ADVANCED_GOODS;
        }
        if (good.has(this.ecsConstants.serviceGoodTag())) {
            return NationalMarket.SERVICE_GOODS;
        }
        return NationalMarket.MILITARY_GOODS;
    }
}
