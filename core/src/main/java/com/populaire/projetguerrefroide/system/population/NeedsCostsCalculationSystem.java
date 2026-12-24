package com.populaire.projetguerrefroide.system.population;

import io.github.elebras1.flecs.EntityView;
import io.github.elebras1.flecs.Field;
import io.github.elebras1.flecs.Iter;
import io.github.elebras1.flecs.World;
import com.populaire.projetguerrefroide.component.*;

import static com.populaire.projetguerrefroide.simulation.Constants.WAGE_EVERYDAY_SHARE;
import static com.populaire.projetguerrefroide.simulation.Constants.WAGE_REVISION_DAYS;
import com.populaire.projetguerrefroide.simulation.EcsConstants;

public class NeedsCostsCalculationSystem {
    private final EcsConstants ecsConstants;

    public NeedsCostsCalculationSystem(World ecsWorld, EcsConstants ecsConstants, long phaseId) {
        this.ecsConstants = ecsConstants;
        ecsWorld.system("NeedsCostsCalculationSystem")
            .kind(phaseId)
            .with(CountryMarket.class)
            .multiThreaded()
            .iter(this::calculate);
    }

    private void calculate(Iter iter) {
        EntityView globalPopType = iter.stage().obtainEntityView(this.ecsConstants.globalPopulationType());
        GlobalPopulationTypeView globalPopTypeData = globalPopType.getMutView(GlobalPopulationType.class);
        EntityView globalMarket = iter.stage().obtainEntityView(this.ecsConstants.globalMarket());
        GlobalMarketView globalMarketData = globalMarket.getMutView(GlobalMarket.class);

        boolean revision = iter.stage().obtainEntityView(this.ecsConstants.economyCalendar()).<EconomyCalendarView>getView(EconomyCalendar.class).day() % WAGE_REVISION_DAYS == 0;
        Field<CountryMarket> countryMarketField = iter.field(CountryMarket.class, 0);
        boolean[] networkGoods = this.ecsConstants.networkGoods();
        for (int i = 0; i < iter.count(); i++) {
            CountryMarketMutView countryMarket = countryMarketField.getMutView(i);
            float wageGrowth = Math.max(1f, countryMarket.wageIndex() / countryMarket.revisedWageIndex());
            float householdAccess = iter.stage().obtainEntityView(iter.entity(i)).<CountryDevelopmentView>getView(CountryDevelopment.class).householdAccess();

            for (int ptIndex = 0; ptIndex < globalPopTypeData.popTypeIdsLength(); ptIndex++) {
                long typeId = globalPopTypeData.popTypeIds(ptIndex);

                EntityView popType = iter.stage().obtainEntityView(typeId);
                PopulationTypeView popTypeData = popType.getMutView(PopulationType.class);

                for (int j = 0; j < popTypeData.lifeNeedsGoodAmountsLength(); j++) {
                    int goodIndex = popTypeData.lifeNeedsGoodIndexes(j);
                    if(goodIndex < 0) {
                        break;
                    }
                    if(!globalMarketData.goodAvailabilities(goodIndex)) {
                        continue;
                    }
                    float amount = popTypeData.lifeNeedsGoodAmounts(j) * (networkGoods[goodIndex] ? householdAccess : 1f);
                    countryMarket.lifeCostsByPopType(ptIndex, countryMarket.lifeCostsByPopType(ptIndex) + amount * countryMarket.goodPrices(goodIndex));
                    countryMarket.lifeBudgetCostsByPopType(ptIndex, countryMarket.lifeBudgetCostsByPopType(ptIndex) + amount * countryMarket.goodBudgetPrices(goodIndex));
                }

                for (int j = 0; j < popTypeData.everydayNeedsGoodIdsLength(); j++) {
                    int goodIndex = popTypeData.everydayNeedsGoodIndexes(j);
                    if(goodIndex < 0) {
                        break;
                    }
                    if(!globalMarketData.goodAvailabilities(goodIndex)) {
                        continue;
                    }
                    float amount = popTypeData.everydayNeedsGoodAmounts(j) * countryMarket.goodPreferences(goodIndex);
                    countryMarket.everydayCostsByPopType(ptIndex, countryMarket.everydayCostsByPopType(ptIndex) + amount * countryMarket.goodPrices(goodIndex));
                    countryMarket.everydayBudgetCostsByPopType(ptIndex, countryMarket.everydayBudgetCostsByPopType(ptIndex) + amount * countryMarket.goodBudgetPrices(goodIndex));
                }

                for (int j = 0; j < popTypeData.luxuryNeedsGoodAmountsLength(); j++) {
                    int goodIndex = popTypeData.luxuryNeedsGoodIndexes(j);
                    if(goodIndex < 0) {
                        break;
                    }
                    if(!globalMarketData.goodAvailabilities(goodIndex)) {
                        continue;
                    }
                    float amount = popTypeData.luxuryNeedsGoodAmounts(j) * countryMarket.goodPreferences(goodIndex);
                    countryMarket.luxuryCostsByPopType(ptIndex, countryMarket.luxuryCostsByPopType(ptIndex) + amount * countryMarket.goodPrices(goodIndex));
                    countryMarket.luxuryBudgetCostsByPopType(ptIndex, countryMarket.luxuryBudgetCostsByPopType(ptIndex) + amount * countryMarket.goodBudgetPrices(goodIndex));
                }
                float livingCost = countryMarket.wageIndex() * (countryMarket.lifeCostsByPopType(ptIndex) + WAGE_EVERYDAY_SHARE * countryMarket.everydayCostsByPopType(ptIndex));
                if (revision) {
                    countryMarket.wageCostsByPopType(ptIndex, Math.max(livingCost, countryMarket.wageCostsByPopType(ptIndex) * wageGrowth));
                }
            }
            if (revision) {
                countryMarket.revisedWageIndex(countryMarket.wageIndex());
            }
        }
    }
}
