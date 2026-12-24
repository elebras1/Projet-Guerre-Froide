package com.populaire.projetguerrefroide.system.market;

import com.github.tommyettinger.ds.LongList;
import io.github.elebras1.flecs.Field;
import io.github.elebras1.flecs.Iter;
import io.github.elebras1.flecs.World;
import com.populaire.projetguerrefroide.component.*;
import com.populaire.projetguerrefroide.simulation.EcsConstants;

import java.util.Arrays;

import static com.populaire.projetguerrefroide.simulation.Constants.GOOD_COUNT;

public class TradeWeightSystem {
    private final EcsConstants ecsConstants;
    private final LongList countries = new LongList();
    private final double[][] weights = new double[GOOD_COUNT][64];
    private final double[][] supplies = new double[GOOD_COUNT][64];
    private final double[] orderRates = new double[GOOD_COUNT];
    private final double[] foreignDemands = new double[GOOD_COUNT];
    private final double[] scales = new double[GOOD_COUNT];

    public TradeWeightSystem(World ecsWorld, EcsConstants ecsConstants, long phaseId) {
        this.ecsConstants = ecsConstants;
        ecsWorld.system("TradeWeightSystem")
            .kind(phaseId)
            .with(CountryMarket.class)
            .with(CountryTradePolicy.class)
            .run(this::weigh);
    }

    private void weigh(Iter iter) {
        World world = iter.stage();
        boolean[] localGoods = this.ecsConstants.localGoods();
        float[] costs = this.ecsConstants.goodCosts();
        LongList countries = this.countries;
        countries.clear();
        GlobalMarketMutView globalMarket = world.obtainEntityView(this.ecsConstants.globalMarket()).getMutView(GlobalMarket.class);
        for (int g = 0; g < GOOD_COUNT; g++) {
            this.orderRates[g] = globalMarket.goodForeignDemands(g);
            this.foreignDemands[g] = globalMarket.goodForeignDemands(g) * globalMarket.goodTradeWeights(g);
            globalMarket.goodTradeWeights(g, 0.0);
            globalMarket.goodTradeWeightedPrices(g, 0.0);
        }
        while (iter.next()) {
            Field<CountryMarket> countryMarketField = iter.field(CountryMarket.class, 0);
            Field<CountryTradePolicy> countryTradePolicyField = iter.field(CountryTradePolicy.class, 1);
            this.ensureCapacity(countries.size() + iter.count());
            for (int i = 0; i < iter.count(); i++) {
                CountryMarketView countryMarket = countryMarketField.getMutView(i);
                CountryTradePolicyView countryTradePolicy = countryTradePolicyField.getMutView(i);
                float exchangeFactor = countryTradePolicy.exchangeFactor();
                int country = countries.size();
                countries.add(iter.entity(i));
                for (int g = 0; g < GOOD_COUNT; g++) {
                    float stock = countryMarket.goodStocks(g);
                    this.weights[g][country] = localGoods[g] ? 0.0 : MarketUtils.tradeWeight(stock, countryMarket.goodProducerPrices(g) * exchangeFactor, costs[g]);
                    this.supplies[g][country] = MarketUtils.exportableStock(stock, countryMarket.goodSalesAmounts(g) - countryMarket.goodTradeWeights(g) * this.orderRates[g]);
                }
            }
        }
        for (int g = 0; g < GOOD_COUNT; g++) {
            this.scales[g] = MarketUtils.orderScale(this.weights[g], this.supplies[g], countries.size(), this.foreignDemands[g]);
        }
        for (int c = 0; c < countries.size(); c++) {
            CountryMarketMutView countryMarket = world.obtainEntityView(countries.get(c)).getMutView(CountryMarket.class);
            for (int g = 0; g < GOOD_COUNT; g++) {
                double weight = Math.min(this.weights[g][c], this.supplies[g][c] * this.scales[g]);
                countryMarket.goodTradeWeights(g, weight);
                if (weight > 0.0) {
                    globalMarket.goodTradeWeights(g, globalMarket.goodTradeWeights(g) + weight);
                    globalMarket.goodTradeWeightedPrices(g, globalMarket.goodTradeWeightedPrices(g) + weight * countryMarket.goodProducerPrices(g));
                }
            }
        }
    }

    private void ensureCapacity(int size) {
        if (size <= this.weights[0].length) {
            return;
        }
        for (int g = 0; g < GOOD_COUNT; g++) {
            this.weights[g] = Arrays.copyOf(this.weights[g], size * 2);
            this.supplies[g] = Arrays.copyOf(this.supplies[g], size * 2);
        }
    }
}
