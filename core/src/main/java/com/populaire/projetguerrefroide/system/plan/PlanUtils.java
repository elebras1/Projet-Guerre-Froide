package com.populaire.projetguerrefroide.system.plan;

import com.populaire.projetguerrefroide.component.CountryPlanView;
import com.populaire.projetguerrefroide.component.CountryProductionPolicyView;
import static com.populaire.projetguerrefroide.simulation.Constants.*;

public final class PlanUtils {
    public static final int HEAVY_SECTOR = 0;
    public static final int CONSUMER_SECTOR = 1;
    public static final int AGRICULTURE_SECTOR = 2;
    public static final int DEFENCE_SECTOR = 3;
    public static final int PLAN_FIRST = 0;
    public static final int PLAN_FULFILLED = 1;
    public static final int PLAN_MISSED = 2;
    private PlanUtils() {
    }

    public static boolean planned(CountryProductionPolicyView productionPolicy) {
        return productionPolicy.centralPlanning() > 0f;
    }

    public static float priceRate(CountryProductionPolicyView productionPolicy) {
        return PRICE_ADJUSTMENT_RATE * (1f - PLANNED_PRICE_RIGIDITY * Math.clamp(productionPolicy.centralPlanning(), 0f, 1f));
    }

    public static double constructionCost(CountryProductionPolicyView productionPolicy) {
        return 1.0 + PLANNED_CONSTRUCTION_OVERRUN * productionPolicy.centralPlanning();
    }

    public static float score(PlanPriority priority, int sector, double need, double demand) {
        return demand > 0.0 ? (float) (priority.weight(sector) * Math.clamp(need / demand, 0.0, 1.0)) : 0f;
    }

    public static float advance(PlanPriority priority, int sector) {
        return PLANNED_CAPACITY_ADVANCE * priority.weight(sector);
    }

    public static float fulfilment(double startOutput, double output, int days) {
        if (startOutput <= 0.0) {
            return 1f;
        }
        double target = startOutput * Math.pow(1.0 + PLAN_GROWTH_TARGET, days / DAYS_PER_YEAR);
        return (float) (output / target);
    }

    public static int outcome(CountryPlanView countryPlan) {
        if (countryPlan.number() == 1) {
            return PLAN_FIRST;
        }
        return countryPlan.lastFulfilment() >= 1f ? PLAN_FULFILLED : PLAN_MISSED;
    }

    public static PlanPriority choose(float utilization, float livingStandard, float foodPriceLevel, float militancy) {
        if (foodPriceLevel > PLAN_FOOD_ALERT_PRICE) {
            return PlanPriority.AGRICULTURE;
        }
        if (militancy > PLAN_MILITANCY_ALERT) {
            return PlanPriority.CONSUMER_GOODS;
        }
        if (utilization > FULL_UTILIZATION) {
            return PlanPriority.HEAVY_INDUSTRY;
        }
        return livingStandard < PLAN_LIVING_STANDARD_GOAL ? PlanPriority.CONSUMER_GOODS : PlanPriority.BALANCED;
    }
}
