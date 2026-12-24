package com.populaire.projetguerrefroide.system.market;

import com.populaire.projetguerrefroide.component.CountryCentralBankView;
import com.populaire.projetguerrefroide.component.CountryMarketView;
import com.populaire.projetguerrefroide.component.GlobalMarketMutView;
import com.populaire.projetguerrefroide.component.GlobalMarketView;

import static com.populaire.projetguerrefroide.simulation.Constants.*;
public class MarketUtils {

    public static float tariffRate(float floor, float legalRate, int category, float importShare) {
        if (category == TARIFF_RAW) {
            return floor;
        }
        return floor + Math.max(0f, legalRate - floor) * (1f - Math.clamp(importShare, 0f, 1f));
    }

    public static float exchangeFactor(float exchangeFactor, double balance, double income) {
        if (income <= 0.0) {
            return exchangeFactor;
        }
        double drift = EXCHANGE_ADJUSTMENT_RATE * Math.clamp(balance / income, -1.0, 1.0);
        return (float) Math.clamp(exchangeFactor * Math.exp(drift), MINIMUM_EXCHANGE_FACTOR, MAXIMUM_EXCHANGE_FACTOR);
    }

    public static double tradeWeight(float stock, float price, float cost) {
        if (stock <= 0f || price <= 0f) {
            return 0.0;
        }
        return stock * Math.pow((double) price / cost, -TRADE_ELASTICITY);
    }

    public static double exportableStock(float stock, double homeSales) {
        return Math.max(MINIMUM_EXPORTABLE_SHARE * stock, stock - Math.max(0.0, homeSales));
    }

    public static double orderScale(double[] weights, double[] supplies, int count, double foreignDemand) {
        if (foreignDemand <= 0.0) {
            return Double.MAX_VALUE;
        }
        double low = Double.MAX_VALUE;
        double high = 0.0;
        double supply = 0.0;
        for (int c = 0; c < count; c++) {
            if (weights[c] > 0.0 && supplies[c] > 0.0) {
                double scale = weights[c] / supplies[c];
                low = Math.min(low, scale);
                high = Math.max(high, scale);
                supply += supplies[c];
            }
        }
        if (supply <= foreignDemand) {
            return low;
        }
        if (cappedWeight(weights, supplies, count, high) >= high * foreignDemand) {
            return Double.MAX_VALUE;
        }
        for (int s = 0; s < ORDER_SCALE_STEPS; s++) {
            double middle = Math.sqrt(low * high);
            if (cappedWeight(weights, supplies, count, middle) >= middle * foreignDemand) {
                low = middle;
            } else {
                high = middle;
            }
        }
        return low;
    }

    private static double cappedWeight(double[] weights, double[] supplies, int count, double scale) {
        double total = 0.0;
        for (int c = 0; c < count; c++) {
            total += Math.min(weights[c], supplies[c] * scale);
        }
        return total;
    }

    public static float importShare(double ownWeight, double foreignWeight, float tariff) {
        if (foreignWeight <= 0.0) {
            return 0f;
        }
        double delivered = foreignWeight * Math.pow(TRADE_COST * (1.0 + tariff), -TRADE_ELASTICITY);
        return (float) (delivered / (ownWeight + delivered));
    }

    public static double foreignPrice(GlobalMarketView globalMarket, int goodIndex, double ownWeight, float price) {
        double foreignWeight = globalMarket.goodTradeWeights(goodIndex) - ownWeight;
        double foreignValue = globalMarket.goodTradeWeightedPrices(goodIndex) - ownWeight * price;
        if (foreignWeight <= 0.0 || foreignValue <= 0.0) {
            return price;
        }
        return foreignValue / foreignWeight;
    }

    public static float deliveredShare(CountryMarketView countryMarket, int goodIndex, boolean deferrable) {
        float deferred = countryMarket.goodDeferrableDemandAmounts(goodIndex);
        float priority = countryMarket.goodDemandAmounts(goodIndex) - deferred;
        float consumed = countryMarket.goodConsumedAmounts(goodIndex);
        if (deferrable) {
            return deferred > 0f ? Math.clamp((consumed - Math.max(0f, priority)) / deferred, 0f, 1f) : 0f;
        }
        return priority > 0f ? Math.min(1f, consumed / priority) : 0f;
    }

    public static float countryClearingGap(CountryMarketView countryMarket, int goodIndex) {
        float production = countryMarket.goodProducedAmounts(goodIndex);
        float demand = countryMarket.goodSalesAmounts(goodIndex);
        return production > 0f ? demand / production - 1f : (demand > 0f ? 1f : 0f);
    }

    public static float priceLevel(CountryCentralBankView countryCentralBank) {
        return countryCentralBank.priceIndex() > 0f ? countryCentralBank.priceIndex() : 1f;
    }

    public static float resourcePrice(float price, float baseCost, float excessDemand, float rate) {
        double scarcity = Math.log(Math.max(1e-6, price) / baseCost);
        return (float) (price * Math.exp(rate * (excessDemand - RESOURCE_PRICE_REVERSION / PRICE_ADJUSTMENT_RATE * scarcity)));
    }

    public static float stockedClearingGap(CountryMarketView countryMarket, int goodIndex, float stockDays) {
        float production = countryMarket.goodProducedAmounts(goodIndex);
        float demand = countryMarket.goodSalesAmounts(goodIndex);
        float inventory = countryMarket.goodStocks(goodIndex) - production;
        float wanted = Math.max(0f, demand + (stockDays * demand - inventory) / RESOURCE_STOCK_CORRECTION_DAYS);
        float scale = Math.max(wanted, production);
        return scale > 0f ? (wanted - production) / scale : 0f;
    }

    public static float preference(double relativePrice) {
        return (float) Math.clamp(Math.pow(relativePrice, -HOUSEHOLD_SUBSTITUTION_ELASTICITY), MINIMUM_PREFERENCE, MAXIMUM_PREFERENCE);
    }

    public static float clearingGap(GlobalMarketView globalMarket, int goodIndex, float stockDecay, float stockDays) {
        float worldProduction = globalMarket.goodProductionAmounts(goodIndex);
        float clearingProduction = clearingProduction(globalMarket, goodIndex, stockDecay, stockDays);
        return worldProduction > 0f ? clearingProduction / worldProduction - 1f : (clearingProduction > 0f ? 1f : 0f);
    }

    public static float clearingProduction(GlobalMarketView globalMarket, int goodIndex, float stockDecay, float stockDays) {
        float worldProduction = globalMarket.goodProductionAmounts(goodIndex);
        float worldDemand = globalMarket.goodDemandAmounts(goodIndex);
        float inventory = globalMarket.goodStockAmounts(goodIndex) - worldProduction;
        float target = stockDays * worldDemand;
        return Math.max(0f, worldDemand + stockDecay * target - (inventory - target) / RGO_STOCK_ADJUSTMENT_DAYS);
    }

    public static float trendClearingProduction(GlobalMarketView globalMarket, int goodIndex, float stockDecay, float stockDays) {
        float worldProduction = globalMarket.goodProductionAmounts(goodIndex);
        float worldDemand = globalMarket.goodTrendDemands(goodIndex);
        float inventory = globalMarket.goodStockAmounts(goodIndex) - worldProduction;
        float target = stockDays * worldDemand;
        return Math.max(0f, worldDemand + stockDecay * target - (inventory - target) / RGO_STOCK_ADJUSTMENT_DAYS);
    }

    public static void updateTrendDemands(GlobalMarketMutView globalMarket) {
        for (int g = 0; g < globalMarket.goodDemandAmountsLength(); g++) {
            float demand = globalMarket.goodDemandAmounts(g);
            float trend = globalMarket.goodTrendDemands(g);
            globalMarket.goodTrendDemands(g, trend <= 0f ? demand : trend + (demand - trend) / 365f);
        }
    }
}
