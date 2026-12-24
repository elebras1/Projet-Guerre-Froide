package com.populaire.projetguerrefroide.system.state;

import com.populaire.projetguerrefroide.component.*;
import com.populaire.projetguerrefroide.simulation.EcsConstants;
import io.github.elebras1.flecs.Field;
import io.github.elebras1.flecs.Iter;
import io.github.elebras1.flecs.World;

import static com.populaire.projetguerrefroide.simulation.Constants.*;

public class DemandSupportSystem {
    private final EcsConstants ecsConstants;

    public DemandSupportSystem(World ecsWorld, EcsConstants ecsConstants, long phaseId) {
        this.ecsConstants = ecsConstants;
        ecsWorld.system("DemandSupportSystem")
            .kind(phaseId)
            .with(CountryTaxPolicy.class)
            .with(CountryCentralBank.class)
            .with(CountryBank.class)
            .with(CountryBudget.class)
            .with(CountryModernization.class)
            .with(CountryMarket.class)
            .with(CountryDemographics.class)
            .with(CountryPopulationPolicy.class)
            .iter(this::support);
    }

    private void support(Iter iter) {
        float[] baseWorkforceShares = this.ecsConstants.baseWorkforceShares();
        Field<CountryTaxPolicy> countryTaxPolicyField = iter.field(CountryTaxPolicy.class, 0);
        Field<CountryCentralBank> countryCentralBankField = iter.field(CountryCentralBank.class, 1);
        Field<CountryBank> countryBankField = iter.field(CountryBank.class, 2);
        Field<CountryBudget> countryBudgetField = iter.field(CountryBudget.class, 3);
        Field<CountryModernization> countryModernizationField = iter.field(CountryModernization.class, 4);
        Field<CountryMarket> countryMarketField = iter.field(CountryMarket.class, 5);
        Field<CountryDemographics> countryDemographicsField = iter.field(CountryDemographics.class, 6);
        Field<CountryPopulationPolicy> countryPopulationPolicyField = iter.field(CountryPopulationPolicy.class, 7);
        for (int i = 0; i < iter.count(); i++) {
            CountryTaxPolicyMutView countryTaxPolicy = countryTaxPolicyField.getMutView(i);
            CountryCentralBankView countryCentralBank = countryCentralBankField.getMutView(i);
            CountryBankView countryBank = countryBankField.getMutView(i);
            CountryBudgetView countryBudget = countryBudgetField.getMutView(i);
            CountryModernizationView countryModernization = countryModernizationField.getMutView(i);
            CountryDemographicsView countryDemographics = countryDemographicsField.getMutView(i);
            CountryPopulationPolicyView countryPopulationPolicy = countryPopulationPolicyField.getMutView(i);
            double unemployment = StateBudgetUtils.unemployment(countryDemographics, baseWorkforceShares, countryPopulationPolicy.workforceShareModifier());
            double shortfall = StateBudgetUtils.demandShortfall(countryCentralBank.inflation(), countryModernization.utilization(), unemployment, countryBank.loans(STATE_OWNER), countryBank.creditLimit());
            float relief = StateBudgetUtils.taxRelief(shortfall, countryBank.stateDeposit(), countryBudget.reservedNeeds());
            double householdLifeCost = StateBudgetUtils.householdLifeCost(countryMarketField.getMutView(i), countryDemographics);
            float transfer = StateBudgetUtils.householdTransfer(shortfall, countryBank.stateDeposit(), householdLifeCost);
            countryTaxPolicy.transferRate(countryTaxPolicy.transferRate() + (transfer - countryTaxPolicy.transferRate()) / TAX_RELIEF_ADJUSTMENT_DAYS);
            countryTaxPolicy.relief(countryTaxPolicy.relief() + (relief - countryTaxPolicy.relief()) / TAX_RELIEF_ADJUSTMENT_DAYS);
        }
    }
}
