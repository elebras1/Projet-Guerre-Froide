package com.populaire.projetguerrefroide.system.market;

import io.github.elebras1.flecs.Field;
import io.github.elebras1.flecs.Iter;
import io.github.elebras1.flecs.Query;
import io.github.elebras1.flecs.callback.IterCallback;
import io.github.elebras1.flecs.World;
import com.populaire.projetguerrefroide.component.*;
import com.populaire.projetguerrefroide.simulation.EcsConstants;
import com.populaire.projetguerrefroide.system.plan.PlanUtils;
import static com.populaire.projetguerrefroide.simulation.Constants.*;

public class CountryLocalPriceSystem {
    private final EcsConstants ecsConstants;
    private final double[] weightedPrices = new double[GOOD_COUNT];
    private final double[] sales = new double[GOOD_COUNT];
    private final Query buildingQuery;
    private final IterCallback buildingReader = this::readBuildings;
    private World world;

    public CountryLocalPriceSystem(World ecsWorld, EcsConstants ecsConstants, long phaseId) {
        this.ecsConstants = ecsConstants;
        this.buildingQuery = ecsWorld.query().with(Building.class).with(EconomyBuilding.class).with(EconomyBuildingType.class).build();
        ecsWorld.system("CountryLocalPriceSystem")
            .kind(phaseId)
            .with(CountryMarket.class)
            .with(CountryProductionPolicy.class)
            .with(CountryCentralBank.class)
            .with(CountryDemographics.class)
            .run(this::price);
    }

    private void readBuildings(Iter buildingIter) {
        Field<Building> buildingField = buildingIter.field(Building.class, 0);
        Field<EconomyBuilding> economyBuildingField = buildingIter.field(EconomyBuilding.class, 1);
        int good = buildingIter.field(EconomyBuildingType.class, 2).<EconomyBuildingTypeView>getView(0).goodOutputIndex();
        long countryId = 0;
        CountryMarketMutView countryMarket = null;
        for (int i = 0; i < buildingIter.count(); i++) {
            BuildingView building = buildingField.getMutView(i);
            if (building.countryId() != countryId) {
                countryId = building.countryId();
                countryMarket = this.world.obtainEntityView(countryId).getMutView(CountryMarket.class);
            }
            EconomyBuildingView economyBuilding = economyBuildingField.getMutView(i);
            countryMarket.goodNormalCosts(good, countryMarket.goodNormalCosts(good) + economyBuilding.normalCost() * (1f + economyBuilding.markup()));
            countryMarket.goodFullOutputs(good, countryMarket.goodFullOutputs(good) + economyBuilding.fullOutput());
        }
    }

    private void price(Iter iter) {
        World world = iter.stage();
        this.world = world;
        this.buildingQuery.iter(this.buildingReader);
        float[] costs = this.ecsConstants.goodCosts();
        float[] stockDays = this.ecsConstants.goodStockDays();
        GlobalGoodView globalGood = world.obtainEntityView(this.ecsConstants.globalGood()).getView(GlobalGood.class);
        int serviceStart = globalGood.serviceGoodStartIndex();
        int serviceEnd = globalGood.serviceGoodEndIndex();
        GlobalMarketMutView globalMarket = world.obtainEntityView(this.ecsConstants.globalMarket()).getMutView(GlobalMarket.class);
        float priceLevel = globalMarket.priceLevel();
        double worldAdults = 0.0;
        double worldLevels = 0.0;
        double[] weightedPrices = this.weightedPrices;
        double[] sales = this.sales;
        java.util.Arrays.fill(weightedPrices, 0.0);
        java.util.Arrays.fill(sales, 0.0);
        while (iter.next()) {
            Field<CountryMarket> countryMarketField = iter.field(CountryMarket.class, 0);
            Field<CountryProductionPolicy> productionPolicyField = iter.field(CountryProductionPolicy.class, 1);
            Field<CountryCentralBank> countryCentralBankField = iter.field(CountryCentralBank.class, 2);
            Field<CountryDemographics> countryDemographicsField = iter.field(CountryDemographics.class, 3);
            for (int i = 0; i < iter.count(); i++) {
                CountryMarketMutView countryMarket = countryMarketField.getMutView(i);
                float rate = PlanUtils.priceRate(productionPolicyField.getMutView(i));
                CountryDemographicsView countryDemographics = countryDemographicsField.getMutView(i);
                double adults = countryDemographics.totalAdults();
                worldAdults += adults;
                worldLevels += adults * Math.log(MarketUtils.priceLevel(countryCentralBankField.getMutView(i)));
                for (int g = 0; g < GOOD_COUNT; g++) {
                    float demand = countryMarket.goodSalesAmounts(g);
                    float production = countryMarket.goodProducedAmounts(g);
                    float offer = production;
                    if (g < serviceStart || g >= serviceEnd) {
                        float inventory = countryMarket.goodStocks(g) - production;
                        offer += (inventory - stockDays[g] * demand) / STOCK_ADJUSTMENT_DAYS;
                    }
                    float scale = Math.max(demand, offer);
                    float excessDemand = scale > 0f ? Math.clamp((demand - offer) / scale, -1f, 1f) : 0f;
                    float producerPrice = countryMarket.goodProducerPrices(g);
                    float baseCost = costs[g] * priceLevel;
                    float floor = MINIMUM_PRICE_RATIO * baseCost;
                    float ceiling = MAXIMUM_PRICE_RATIO * baseCost;
                    float price;
                    if (countryMarket.goodFullOutputs(g) > 0.0) {
                        float target = (float) (countryMarket.goodNormalCosts(g) / countryMarket.goodFullOutputs(g)) * (1f + MARKUP_BAND * excessDemand);
                        price = producerPrice + (target - producerPrice) * rate;
                    } else {
                        price = production <= 0f && globalMarket.goodPrices(g) > 0f ? producerPrice + (globalMarket.goodPrices(g) - producerPrice) * rate
                            : MarketUtils.resourcePrice(producerPrice, baseCost, excessDemand, rate);
                        floor = RESOURCE_MINIMUM_PRICE_RATIO * baseCost;
                        ceiling = RESOURCE_MAXIMUM_PRICE_RATIO * baseCost;
                        if (countryMarket.goodRgoOutputs(g) > 0.0) {
                            floor = Math.max(floor, (float) (countryMarket.goodRgoCosts(g) / countryMarket.goodRgoOutputs(g)));
                        }
                    }
                    price = Math.clamp(price, floor, Math.max(floor, ceiling));
                    countryMarket.goodNormalCosts(g, 0.0);
                    countryMarket.goodFullOutputs(g, 0.0);
                    countryMarket.goodRgoCosts(g, 0.0);
                    countryMarket.goodRgoOutputs(g, 0.0);
                    countryMarket.goodProducerPrices(g, price);
                    weightedPrices[g] += (double) price * demand;
                    sales[g] += demand;
                }
            }
        }
        if (worldAdults > 0.0) {
            globalMarket.priceLevel((float) Math.exp(worldLevels / worldAdults));
        }
        for (int g = 0; g < GOOD_COUNT; g++) {
            if (sales[g] > 0.0) {
                globalMarket.goodPrices(g, (float) (weightedPrices[g] / sales[g]));
            }
        }
    }
}
