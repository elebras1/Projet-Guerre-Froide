package com.populaire.projetguerrefroide.system.plan;

import com.populaire.projetguerrefroide.component.*;
import com.populaire.projetguerrefroide.simulation.EcsConstants;
import com.populaire.projetguerrefroide.system.market.MarketUtils;
import com.populaire.projetguerrefroide.system.population.PopulationMobilityUtils;
import io.github.elebras1.flecs.EntityView;
import io.github.elebras1.flecs.Field;
import io.github.elebras1.flecs.Iter;
import io.github.elebras1.flecs.World;

import static com.populaire.projetguerrefroide.simulation.Constants.*;

public class PlanSystem {
    private final EcsConstants ecsConstants;

    public PlanSystem(World ecsWorld, EcsConstants ecsConstants, long phaseId) {
        this.ecsConstants = ecsConstants;
        ecsWorld.system("PlanSystem")
            .kind(phaseId)
            .with(CountryPlan.class)
            .with(CountryProductionPolicy.class)
            .with(CountryLaborPolicy.class)
            .with(CountryMarket.class)
            .iter(this::plan);
    }

    private void plan(Iter iter) {
        World world = iter.stage();
        int day = world.obtainEntityView(this.ecsConstants.economyCalendar()).<EconomyCalendarView>getView(EconomyCalendar.class).day();
        boolean month = PopulationMobilityUtils.isMobilityDay(world, this.ecsConstants);
        Field<CountryPlan> countryPlanField = iter.field(CountryPlan.class, 0);
        Field<CountryProductionPolicy> countryProductionPolicyField = iter.field(CountryProductionPolicy.class, 1);
        Field<CountryLaborPolicy> countryLaborPolicyField = iter.field(CountryLaborPolicy.class, 2);
        Field<CountryMarket> countryMarketField = iter.field(CountryMarket.class, 3);
        for (int i = 0; i < iter.count(); i++) {
            CountryPlanMutView countryPlan = countryPlanField.getMutView(i);
            CountryProductionPolicyView productionPolicy = countryProductionPolicyField.getMutView(i);
            CountryLaborPolicyMutView laborPolicy = countryLaborPolicyField.getMutView(i);
            if (!PlanUtils.planned(productionPolicy)) {
                countryPlan.number(0);
                countryPlan.modernization(0f);
                laborPolicy.planWageFactor(1f);
                continue;
            }
            EntityView country = world.obtainEntityView(iter.entity(i));
            CountryMarketView countryMarket = countryMarketField.getMutView(i);
            boolean player = country.has(this.ecsConstants.player());
            if (countryPlan.number() == 0) {
                this.start(country, countryPlan, countryMarket, day, player);
            } else if (month) {
                countryPlan.output(countryPlan.output() + (this.output(countryMarket) - countryPlan.output()) * PLAN_OUTPUT_TREND);
                countryPlan.fulfilment(PlanUtils.fulfilment(countryPlan.startOutput(), countryPlan.output(), day - countryPlan.startDay()));
                if (day - countryPlan.startDay() >= PLAN_DAYS) {
                    this.conclude(country, countryPlan);
                    this.start(country, countryPlan, countryMarket, day, player);
                }
            }
            laborPolicy.planWageFactor(PlanPriority.of(countryPlan.priority()).wageFactor());
        }
    }

    private void start(EntityView country, CountryPlanMutView countryPlan, CountryMarketView countryMarket, int day, boolean player) {
        if (countryPlan.number() == 0) {
            countryPlan.output(this.output(countryMarket));
        }
        countryPlan.number(countryPlan.number() + 1);
        countryPlan.startDay(day);
        countryPlan.startOutput(countryPlan.output());
        countryPlan.fulfilment(1f);
        if (!player) {
            countryPlan.priority(this.choose(country, countryMarket).ordinal());
        }
    }

    private void conclude(EntityView country, CountryPlanMutView countryPlan) {
        countryPlan.lastFulfilment(countryPlan.fulfilment());
        CountryPoliticsMutView politics = country.getMutView(CountryPolitics.class);
        float unity = Math.clamp((countryPlan.fulfilment() - 1f) * PLAN_UNITY_EFFECT, -PLAN_MAXIMUM_UNITY_CHANGE, PLAN_MAXIMUM_UNITY_CHANGE);
        politics.nationalUnity(Math.clamp(politics.nationalUnity() + unity, 0f, MAX_NATIONAL_UNITY));
    }

    private PlanPriority choose(EntityView country, CountryMarketView countryMarket) {
        float[] costs = this.ecsConstants.goodCosts();
        boolean[] householdFoods = this.ecsConstants.householdFoods();
        float priceLevel = MarketUtils.priceLevel(country.getView(CountryCentralBank.class));
        float foodPrice = 0f;
        int foods = 0;
        for (int g = 0; g < GOOD_COUNT; g++) {
            if (householdFoods[g]) {
                foodPrice += countryMarket.goodPrices(g) / (costs[g] * priceLevel);
                foods++;
            }
        }
        return PlanUtils.choose(country.<CountryModernizationView>getView(CountryModernization.class).utilization(), countryMarket.livingStandard(), foods > 0 ? foodPrice / foods : 1f, country.<CountryPoliticsView>getView(CountryPolitics.class).militancy());
    }

    private double output(CountryMarketView countryMarket) {
        float[] costs = this.ecsConstants.goodCosts();
        double output = 0.0;
        for (int g = 0; g < GOOD_COUNT; g++) {
            output += (double) countryMarket.goodProducedAmounts(g) * costs[g];
        }
        return output;
    }
}
