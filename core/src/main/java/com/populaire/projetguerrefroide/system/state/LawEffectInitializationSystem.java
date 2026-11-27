package com.populaire.projetguerrefroide.system.state;

import io.github.elebras1.flecs.Field;
import io.github.elebras1.flecs.Iter;
import io.github.elebras1.flecs.World;
import com.populaire.projetguerrefroide.component.*;

import static com.populaire.projetguerrefroide.simulation.Constants.*;

public class LawEffectInitializationSystem {

    public LawEffectInitializationSystem(World ecsWorld, long phaseId) {
        ecsWorld.system("LawEffectInitializationSystem")
            .kind(phaseId)
            .with(Country.class)
            .with(CountryTaxPolicy.class)
            .with(CountryBudgetPolicy.class)
            .with(CountryEducationPolicy.class)
            .with(CountryTradePolicy.class)
            .with(CountryProductionPolicy.class)
            .with(CountryLaborPolicy.class)
            .with(CountryPopulationPolicy.class)
            .with(CountryPoliticalPolicy.class)
            .with(CountryCulturePolicy.class)
            .with(CountryProfitDistributionPolicy.class)
            .multiThreaded()
            .iter(this::initialize);
    }

    private void initialize(Iter iter) {
        Field<Country> countryField = iter.field(Country.class, 0);
        Field<CountryTaxPolicy> taxPolicyField = iter.field(CountryTaxPolicy.class, 1);
        Field<CountryBudgetPolicy> budgetPolicyField = iter.field(CountryBudgetPolicy.class, 2);
        Field<CountryEducationPolicy> educationPolicyField = iter.field(CountryEducationPolicy.class, 3);
        Field<CountryTradePolicy> tradePolicyField = iter.field(CountryTradePolicy.class, 4);
        Field<CountryProductionPolicy> productionPolicyField = iter.field(CountryProductionPolicy.class, 5);
        Field<CountryLaborPolicy> laborPolicyField = iter.field(CountryLaborPolicy.class, 6);
        Field<CountryPopulationPolicy> populationPolicyField = iter.field(CountryPopulationPolicy.class, 7);
        Field<CountryPoliticalPolicy> politicalPolicyField = iter.field(CountryPoliticalPolicy.class, 8);
        Field<CountryCulturePolicy> culturePolicyField = iter.field(CountryCulturePolicy.class, 9);
        Field<CountryProfitDistributionPolicy> profitDistributionPolicyField = iter.field(CountryProfitDistributionPolicy.class, 10);

        for (int i = 0; i < iter.count(); i++) {
            CountryView country = countryField.getMutView(i);
            CountryTaxPolicyMutView taxPolicy = taxPolicyField.getMutView(i);
            CountryBudgetPolicyMutView budgetPolicy = budgetPolicyField.getMutView(i);
            CountryEducationPolicyMutView educationPolicy = educationPolicyField.getMutView(i);
            CountryTradePolicyMutView tradePolicy = tradePolicyField.getMutView(i);
            CountryProductionPolicyMutView productionPolicy = productionPolicyField.getMutView(i);
            CountryLaborPolicyMutView laborPolicy = laborPolicyField.getMutView(i);
            CountryPopulationPolicyMutView populationPolicy = populationPolicyField.getMutView(i);
            CountryPoliticalPolicyMutView politicalPolicy = politicalPolicyField.getMutView(i);
            CountryCulturePolicyMutView culturePolicy = culturePolicyField.getMutView(i);
            CountryProfitDistributionPolicyMutView profitDistributionPolicy = profitDistributionPolicyField.getMutView(i);

            for (int l = 0; l < country.activeLawIdsLength(); l++) {
                long lawId = country.activeLawIds(l);
                if (lawId != 0) {
                    LawEffectUtils.applyLaw(iter.stage(), lawId, taxPolicy, budgetPolicy, educationPolicy, tradePolicy, productionPolicy, laborPolicy, populationPolicy, politicalPolicy, culturePolicy, profitDistributionPolicy);
                }
            }
            LawEffectUtils.clampPolicies(taxPolicy, budgetPolicy, educationPolicy, tradePolicy, productionPolicy, laborPolicy, populationPolicy, politicalPolicy, culturePolicy, profitDistributionPolicy);
        }
    }
}
