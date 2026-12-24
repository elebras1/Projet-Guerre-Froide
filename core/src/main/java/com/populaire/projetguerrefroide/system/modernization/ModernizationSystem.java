package com.populaire.projetguerrefroide.system.modernization;

import com.populaire.projetguerrefroide.component.*;
import com.populaire.projetguerrefroide.simulation.EcsConstants;
import com.populaire.projetguerrefroide.system.plan.PlanUtils;
import io.github.elebras1.flecs.Field;
import io.github.elebras1.flecs.Iter;
import io.github.elebras1.flecs.World;

public class ModernizationSystem {
    private final EcsConstants ecsConstants;

    public ModernizationSystem(World ecsWorld, EcsConstants ecsConstants, long phaseId, boolean initialization) {
        this.ecsConstants = ecsConstants;
        ecsWorld.system(initialization ? "ModernizationInitializationSystem" : "ModernizationSystem")
            .kind(phaseId)
            .with(CountryModernization.class)
            .with(CountryMarket.class)
            .with(CountryProductionPolicy.class)
            .with(CountryTechnology.class)
            .with(CountryDevelopment.class)
            .iter(this::modernize);
    }

    private void modernize(Iter iter) {
        Field<CountryModernization> countryModernizationField = iter.field(CountryModernization.class, 0);
        Field<CountryMarket> countryMarketField = iter.field(CountryMarket.class, 1);
        Field<CountryProductionPolicy> countryProductionPolicyField = iter.field(CountryProductionPolicy.class, 2);
        Field<CountryTechnology> countryTechnologyField = iter.field(CountryTechnology.class, 3);
        Field<CountryDevelopment> countryDevelopmentField = iter.field(CountryDevelopment.class, 4);
        for (int i = 0; i < iter.count(); i++) {
            CountryModernizationMutView modernization = countryModernizationField.getMutView(i);
            CountryMarketMutView countryMarket = countryMarketField.getMutView(i);
            CountryProductionPolicyMutView productionPolicy = countryProductionPolicyField.getMutView(i);
            CountryDevelopmentView countryDevelopment = countryDevelopmentField.getMutView(i);
            double capital = modernization.capital();
            if (capital > 0.0) {
                float productivity = (float) (modernization.equipmentCapital() / capital);
                float efficiency = (float) (modernization.efficientCapital() / capital);
                if (modernization.startEfficiency() <= 0f) {
                    modernization.startEfficiency(efficiency);
                    modernization.startProductivity(productivity);
                }
                countryMarket.productivityIndex(productivity);
                countryMarket.wageIndex(productivity * efficiency / modernization.startEfficiency());
                productionPolicy.extractionProductivity(productivity / modernization.startProductivity());
            }
            modernization.technicalLevel(ModernizationUtils.usableLevel(modernization.startProductivity(), ModernizationUtils.technicalProgress(this.ecsConstants, countryTechnologyField.getMutView(i)),
                countryDevelopment.literacy()));
            modernization.utilization(capital > 0.0 ? (float) (modernization.usedCapital() / capital) : 1f);
            countryMarket.equipmentIndex((float) (modernization.technicalLevel() * PlanUtils.constructionCost(productionPolicy)));
            modernization.capital(0.0);
            modernization.equipmentCapital(0.0);
            modernization.efficientCapital(0.0);
            modernization.usedCapital(0.0);
        }
    }
}
