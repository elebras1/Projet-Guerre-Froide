package com.populaire.projetguerrefroide.system.state;

import com.populaire.projetguerrefroide.component.*;
import com.populaire.projetguerrefroide.simulation.EcsConstants;
import com.populaire.projetguerrefroide.system.technology.TechnologyEffectUtils;
import io.github.elebras1.flecs.EntityView;
import io.github.elebras1.flecs.World;

import static com.populaire.projetguerrefroide.simulation.Constants.*;

public final class LawEffectUtils {

    private LawEffectUtils() {
    }

    public static void applyLaw(World world, long lawId, CountryTaxPolicyMutView taxPolicy, CountryBudgetPolicyMutView budgetPolicy, CountryEducationPolicyMutView educationPolicy,
                                CountryTradePolicyMutView tradePolicy, CountryProductionPolicyMutView productionPolicy, CountryLaborPolicyMutView laborPolicy,
                                CountryPopulationPolicyMutView populationPolicy, CountryPoliticalPolicyMutView politicalPolicy, CountryCulturePolicyMutView culturePolicy,
                                CountryProfitDistributionPolicyMutView profitDistributionPolicy) {
        EntityView law = world.obtainEntityView(lawId);

        ModifiersView lawModifiers = law.getMutView(Modifiers.class);
        if (lawModifiers != null) {
            for (int m = 0; m < lawModifiers.tagIdsLength(); m++) {
                long modifierId = lawModifiers.tagIds(m);
                if (modifierId <= 0) {
                    break;
                }

                float modifierValue = lawModifiers.values(m);
                EntityView modifier = world.obtainEntityView(modifierId);
                String modifierName = modifier.name();

                switch (modifierName) {
                    case TAX_POOR -> taxPolicy.poorTaxRate(taxPolicy.poorTaxRate() + modifierValue);
                    case TAX_MIDDLE -> taxPolicy.middleTaxRate(taxPolicy.middleTaxRate() + modifierValue);
                    case TAX_RICH -> taxPolicy.richTaxRate(taxPolicy.richTaxRate() + modifierValue);
                    case RESOURCE_TAX -> taxPolicy.resourceTaxRate(taxPolicy.resourceTaxRate() + modifierValue);
                    case PROFIT_TAX -> taxPolicy.profitTaxRate(taxPolicy.profitTaxRate() + modifierValue);
                    case TARIFF_RATE -> tradePolicy.tariffRate(tradePolicy.tariffRate() + modifierValue);
                    case TARIFF_FLOOR -> tradePolicy.tariffFloor(tradePolicy.tariffFloor() + modifierValue);
                    case MILITARY_SPENDING -> budgetPolicy.militarySpendingRate(budgetPolicy.militarySpendingRate() + modifierValue);
                    case EDUCATION_SPENDING -> educationPolicy.educationSpendingRate(educationPolicy.educationSpendingRate() + modifierValue);
                    case PUBLIC_SCHOOLING -> educationPolicy.publicSchooling(educationPolicy.publicSchooling() + modifierValue);
                    case RELIGIOUS_SCHOOLING -> educationPolicy.religiousSchooling(educationPolicy.religiousSchooling() + modifierValue);
                    case ADMINISTRATION_SPENDING -> budgetPolicy.administrationSpendingRate(budgetPolicy.administrationSpendingRate() + modifierValue);
                    case SOCIAL_SPENDING -> budgetPolicy.socialSpendingRate(budgetPolicy.socialSpendingRate() + modifierValue);
                    case CAPITALIST_PROFIT_SHARE -> profitDistributionPolicy.capitalistProfitShareRate(profitDistributionPolicy.capitalistProfitShareRate() + modifierValue);
                    case WORKER_PROFIT_SHARE -> profitDistributionPolicy.workerProfitShareRate(profitDistributionPolicy.workerProfitShareRate() + modifierValue);
                    case ARISTOCRAT_PROFIT_SHARE -> profitDistributionPolicy.aristocratProfitShareRate(profitDistributionPolicy.aristocratProfitShareRate() + modifierValue);
                    case STATE_PROFIT_SHARE -> profitDistributionPolicy.stateProfitShareRate(profitDistributionPolicy.stateProfitShareRate() + modifierValue);
                    case MIN_WAGE_FACTOR -> laborPolicy.minWageFactor(laborPolicy.minWageFactor() + modifierValue);
                    case FACTORY_INPUT_MODIFIER -> productionPolicy.factoryInputModifier(productionPolicy.factoryInputModifier() + modifierValue);
                    case FACTORY_OUTPUT_MODIFIER -> productionPolicy.factoryOutputModifier(productionPolicy.factoryOutputModifier() + modifierValue);
                    case RGO_OUTPUT_MODIFIER -> productionPolicy.rgoOutputModifier(productionPolicy.rgoOutputModifier() + modifierValue);
                    case CONSTRUCTION_SPEED -> productionPolicy.constructionSpeed(productionPolicy.constructionSpeed() + modifierValue);
                    case STATE_CONSTRUCTION -> productionPolicy.stateConstruction(productionPolicy.stateConstruction() + modifierValue);
                    case POP_GROWTH_FACTOR -> populationPolicy.popGrowthFactor(populationPolicy.popGrowthFactor() + modifierValue);
                    case EDUCATION_EFFICIENCY -> educationPolicy.educationEfficiency(educationPolicy.educationEfficiency() + modifierValue);
                    case MIGRATION_PULL -> populationPolicy.migrationPull(populationPolicy.migrationPull() + modifierValue);
                    case POP_SPENDING -> budgetPolicy.popSpending(budgetPolicy.popSpending() + modifierValue);
                    case POLITICAL_CONSCIOUSNESS -> politicalPolicy.politicalConsciousness(politicalPolicy.politicalConsciousness() + modifierValue);
                    case POLITICAL_RADICALISM -> politicalPolicy.politicalRadicalism(politicalPolicy.politicalRadicalism() + modifierValue);
                    case SUPPRESSION -> politicalPolicy.suppression(politicalPolicy.suppression() + modifierValue);
                    case SOCIAL_MOBILITY -> politicalPolicy.socialMobility(politicalPolicy.socialMobility() + modifierValue);
                    case CLASS_RIGIDITY -> politicalPolicy.classRigidity(politicalPolicy.classRigidity() + modifierValue);
                    case ADMINISTRATIVE_EFFICIENCY -> politicalPolicy.administrativeEfficiency(politicalPolicy.administrativeEfficiency() + modifierValue);
                    case RELIGIOUS_CONVERSION_SPEED -> culturePolicy.religiousConversionSpeed(culturePolicy.religiousConversionSpeed() + modifierValue);
                    case SECULARISM -> culturePolicy.secularism(culturePolicy.secularism() + modifierValue);
                    case ASSIMILATION_RATE -> culturePolicy.assimilationRate(culturePolicy.assimilationRate() + modifierValue);
                    case MIGRATION_PUSH -> populationPolicy.migrationPush(populationPolicy.migrationPush() + modifierValue);
                    case RELIGIOUS_DONATIONS -> culturePolicy.religiousDonationRate(culturePolicy.religiousDonationRate() + modifierValue);
                    case CLERGY_STATE_FUNDING -> budgetPolicy.clergyFundingRate(budgetPolicy.clergyFundingRate() + modifierValue);
                    case WORKFORCE_SHARE -> populationPolicy.workforceShareModifier(populationPolicy.workforceShareModifier() + modifierValue);
                    case INDUSTRY_SUBSIDIES -> productionPolicy.industrySubsidyRate(productionPolicy.industrySubsidyRate() + modifierValue);
                    case PUBLIC_HEALTH -> budgetPolicy.publicHealthRate(budgetPolicy.publicHealthRate() + modifierValue);
                    case PUBLIC_WORKS -> productionPolicy.publicWorksModifier(productionPolicy.publicWorksModifier() + modifierValue);
                    case PENSION -> budgetPolicy.pensionRate(budgetPolicy.pensionRate() + modifierValue);
                    case BASIC_PENSION -> budgetPolicy.basicPensionRate(budgetPolicy.basicPensionRate() + modifierValue);
                    case CONSCRIPTION -> budgetPolicy.conscriptionRate(budgetPolicy.conscriptionRate() + modifierValue);
                    case VOLUNTEER_MOBILISATION -> budgetPolicy.volunteerMobilisation(budgetPolicy.volunteerMobilisation() + modifierValue);
                }
            }
        }

        OverridesView lawOverrides = law.getMutView(Overrides.class);
        if (lawOverrides != null) {
            for (int m = 0; m < lawOverrides.tagIdsLength(); m++) {
                long overrideId = lawOverrides.tagIds(m);
                if (overrideId <= 0) {
                    break;
                }

                float overrideValue = lawOverrides.values(m);
                EntityView override = world.obtainEntityView(overrideId);
                String overrideName = override.name();

                switch (overrideName) {
                    case TAX_POOR -> taxPolicy.poorTaxRate(overrideValue);
                    case TAX_MIDDLE -> taxPolicy.middleTaxRate(overrideValue);
                    case TAX_RICH -> taxPolicy.richTaxRate(overrideValue);
                    case RESOURCE_TAX -> taxPolicy.resourceTaxRate(overrideValue);
                    case PROFIT_TAX -> taxPolicy.profitTaxRate(overrideValue);
                    case TARIFF_RATE -> tradePolicy.tariffRate(overrideValue);
                    case TARIFF_FLOOR -> tradePolicy.tariffFloor(overrideValue);
                    case MILITARY_SPENDING -> budgetPolicy.militarySpendingRate(overrideValue);
                    case EDUCATION_SPENDING -> educationPolicy.educationSpendingRate(overrideValue);
                    case PUBLIC_SCHOOLING -> educationPolicy.publicSchooling(overrideValue);
                    case RELIGIOUS_SCHOOLING -> educationPolicy.religiousSchooling(overrideValue);
                    case ADMINISTRATION_SPENDING -> budgetPolicy.administrationSpendingRate(overrideValue);
                    case SOCIAL_SPENDING -> budgetPolicy.socialSpendingRate(overrideValue);
                    case CAPITALIST_PROFIT_SHARE -> profitDistributionPolicy.capitalistProfitShareRate(overrideValue);
                    case WORKER_PROFIT_SHARE -> profitDistributionPolicy.workerProfitShareRate(overrideValue);
                    case ARISTOCRAT_PROFIT_SHARE -> profitDistributionPolicy.aristocratProfitShareRate(overrideValue);
                    case STATE_PROFIT_SHARE -> profitDistributionPolicy.stateProfitShareRate(overrideValue);
                    case MIN_WAGE_FACTOR -> laborPolicy.minWageFactor(overrideValue);
                    case CENTRAL_PLANNING -> productionPolicy.centralPlanning(Math.clamp(overrideValue, 0f, 1f));
                    case FACTORY_INPUT_MODIFIER -> productionPolicy.factoryInputModifier(overrideValue);
                    case FACTORY_OUTPUT_MODIFIER -> productionPolicy.factoryOutputModifier(overrideValue);
                    case RGO_OUTPUT_MODIFIER -> productionPolicy.rgoOutputModifier(overrideValue);
                    case CONSTRUCTION_SPEED -> productionPolicy.constructionSpeed(overrideValue);
                    case STATE_CONSTRUCTION -> productionPolicy.stateConstruction(overrideValue);
                    case POP_GROWTH_FACTOR -> populationPolicy.popGrowthFactor(overrideValue);
                    case EDUCATION_EFFICIENCY -> educationPolicy.educationEfficiency(overrideValue);
                    case MIGRATION_PULL -> populationPolicy.migrationPull(overrideValue);
                    case POP_SPENDING -> budgetPolicy.popSpending(overrideValue);
                    case SLAVERY_ALLOWED -> laborPolicy.slaveryAllowed(overrideValue > 0);
                    case ADMINISTERED_WAGES -> laborPolicy.administeredWages(Math.max(0f, overrideValue));
                    case POLITICAL_CONSCIOUSNESS -> politicalPolicy.politicalConsciousness(overrideValue);
                    case POLITICAL_RADICALISM -> politicalPolicy.politicalRadicalism(overrideValue);
                    case SUPPRESSION -> politicalPolicy.suppression(overrideValue);
                    case SOCIAL_MOBILITY -> politicalPolicy.socialMobility(overrideValue);
                    case CLASS_RIGIDITY -> politicalPolicy.classRigidity(overrideValue);
                    case ADMINISTRATIVE_EFFICIENCY -> politicalPolicy.administrativeEfficiency(overrideValue);
                    case RELIGIOUS_CONVERSION_SPEED -> culturePolicy.religiousConversionSpeed(overrideValue);
                    case SECULARISM -> culturePolicy.secularism(overrideValue);
                    case ASSIMILATION_RATE -> culturePolicy.assimilationRate(overrideValue);
                    case MIGRATION_PUSH -> populationPolicy.migrationPush(overrideValue);
                    case RELIGIOUS_DONATIONS -> culturePolicy.religiousDonationRate(overrideValue);
                    case CLERGY_STATE_FUNDING -> budgetPolicy.clergyFundingRate(overrideValue);
                    case WORKFORCE_SHARE -> populationPolicy.workforceShareModifier(overrideValue);
                    case INDUSTRY_SUBSIDIES -> productionPolicy.industrySubsidyRate(overrideValue);
                    case PUBLIC_HEALTH -> budgetPolicy.publicHealthRate(overrideValue);
                    case PUBLIC_WORKS -> productionPolicy.publicWorksModifier(overrideValue);
                    case PENSION -> budgetPolicy.pensionRate(overrideValue);
                    case BASIC_PENSION -> budgetPolicy.basicPensionRate(overrideValue);
                    case CONSCRIPTION -> budgetPolicy.conscriptionRate(overrideValue);
                    case VOLUNTEER_MOBILISATION -> budgetPolicy.volunteerMobilisation(overrideValue);
                }
            }
        }
    }

    public static void clampPolicies(CountryTaxPolicyMutView taxPolicy, CountryBudgetPolicyMutView budgetPolicy, CountryEducationPolicyMutView educationPolicy,
                                CountryTradePolicyMutView tradePolicy, CountryProductionPolicyMutView productionPolicy, CountryLaborPolicyMutView laborPolicy,
                                CountryPopulationPolicyMutView populationPolicy, CountryPoliticalPolicyMutView politicalPolicy, CountryCulturePolicyMutView culturePolicy,
                                CountryProfitDistributionPolicyMutView profitDistributionPolicy) {
        taxPolicy.poorTaxRate(Math.max(0f, taxPolicy.poorTaxRate()));
        taxPolicy.middleTaxRate(Math.max(0f, taxPolicy.middleTaxRate()));
        taxPolicy.richTaxRate(Math.max(0f, taxPolicy.richTaxRate()));
        taxPolicy.resourceTaxRate(Math.clamp(taxPolicy.resourceTaxRate(), 0f, 1f));
        taxPolicy.profitTaxRate(Math.clamp(taxPolicy.profitTaxRate(), 0f, 1f));
        tradePolicy.tariffFloor(Math.max(0f, tradePolicy.tariffFloor()));
        profitDistributionPolicy.capitalistProfitShareRate(Math.max(0f, profitDistributionPolicy.capitalistProfitShareRate()));
        profitDistributionPolicy.workerProfitShareRate(Math.max(0f, profitDistributionPolicy.workerProfitShareRate()));
        profitDistributionPolicy.aristocratProfitShareRate(Math.max(0f, profitDistributionPolicy.aristocratProfitShareRate()));
        profitDistributionPolicy.stateProfitShareRate(Math.max(0f, profitDistributionPolicy.stateProfitShareRate()));
        culturePolicy.religiousDonationRate(Math.max(0f, culturePolicy.religiousDonationRate()));
        budgetPolicy.clergyFundingRate(Math.max(0f, budgetPolicy.clergyFundingRate()));
        populationPolicy.workforceShareModifier(Math.max(-1f, populationPolicy.workforceShareModifier()));
        productionPolicy.industrySubsidyRate(Math.clamp(productionPolicy.industrySubsidyRate(), 0f, 1f));
        budgetPolicy.publicHealthRate(Math.clamp(budgetPolicy.publicHealthRate(), 0f, 1f));
        productionPolicy.publicWorksModifier(Math.max(-1f, productionPolicy.publicWorksModifier()));
        budgetPolicy.pensionRate(Math.max(0f, budgetPolicy.pensionRate()));
        budgetPolicy.basicPensionRate(Math.max(0f, budgetPolicy.basicPensionRate()));
        budgetPolicy.conscriptionRate(Math.clamp(budgetPolicy.conscriptionRate(), 0f, 1f));
        budgetPolicy.volunteerMobilisation(Math.clamp(budgetPolicy.volunteerMobilisation(), 0f, 1f));
    }

    public static void recompute(World world, EcsConstants ecsConstants, long countryId) {
        EntityView country = world.obtainEntityView(countryId);
        CountryTaxPolicyMutView taxPolicy = country.getMutView(CountryTaxPolicy.class);
        CountryBudgetPolicyMutView budgetPolicy = country.getMutView(CountryBudgetPolicy.class);
        CountryEducationPolicyMutView educationPolicy = country.getMutView(CountryEducationPolicy.class);
        CountryTradePolicyMutView tradePolicy = country.getMutView(CountryTradePolicy.class);
        CountryProductionPolicyMutView productionPolicy = country.getMutView(CountryProductionPolicy.class);
        CountryLaborPolicyMutView laborPolicy = country.getMutView(CountryLaborPolicy.class);
        CountryPopulationPolicyMutView populationPolicy = country.getMutView(CountryPopulationPolicy.class);
        CountryPoliticalPolicyMutView politicalPolicy = country.getMutView(CountryPoliticalPolicy.class);
        CountryCulturePolicyMutView culturePolicy = country.getMutView(CountryCulturePolicy.class);
        CountryProfitDistributionPolicyMutView profitDistributionPolicy = country.getMutView(CountryProfitDistributionPolicy.class);

        taxPolicy.poorTaxRate(0f);
        taxPolicy.middleTaxRate(0f);
        taxPolicy.richTaxRate(0f);
        taxPolicy.resourceTaxRate(0f);
        taxPolicy.profitTaxRate(0f);
        budgetPolicy.socialSpendingRate(0f);
        budgetPolicy.militarySpendingRate(0f);
        budgetPolicy.administrationSpendingRate(0f);
        budgetPolicy.popSpending(0f);
        budgetPolicy.clergyFundingRate(0f);
        budgetPolicy.publicHealthRate(0f);
        budgetPolicy.pensionRate(0f);
        budgetPolicy.basicPensionRate(0f);
        budgetPolicy.conscriptionRate(0f);
        budgetPolicy.volunteerMobilisation(0f);
        educationPolicy.educationSpendingRate(0f);
        educationPolicy.educationEfficiency(0f);
        educationPolicy.researchEfficiency(0f);
        educationPolicy.publicSchooling(0f);
        educationPolicy.religiousSchooling(0f);
        tradePolicy.tariffRate(0f);
        tradePolicy.tariffFloor(0f);
        productionPolicy.factoryOutputModifier(0f);
        productionPolicy.factoryInputModifier(0f);
        productionPolicy.rgoOutputModifier(0f);
        productionPolicy.constructionSpeed(0f);
        productionPolicy.centralPlanning(0f);
        productionPolicy.stateConstruction(0f);
        productionPolicy.industrySubsidyRate(0f);
        productionPolicy.publicWorksModifier(0f);
        laborPolicy.minWageFactor(0f);
        laborPolicy.slaveryAllowed(false);
        laborPolicy.administeredWages(0f);
        populationPolicy.popGrowthFactor(0f);
        populationPolicy.migrationPull(0f);
        populationPolicy.migrationPush(0f);
        populationPolicy.workforceShareModifier(populationPolicy.baseWorkforceShare());
        politicalPolicy.politicalConsciousness(0f);
        politicalPolicy.politicalRadicalism(0f);
        politicalPolicy.suppression(0f);
        politicalPolicy.socialMobility(0f);
        politicalPolicy.classRigidity(0f);
        politicalPolicy.administrativeEfficiency(0f);
        culturePolicy.religiousConversionSpeed(0f);
        culturePolicy.secularism(0f);
        culturePolicy.assimilationRate(0f);
        culturePolicy.religiousDonationRate(0f);
        profitDistributionPolicy.capitalistProfitShareRate(BASE_CAPITALIST_PROFIT_SHARE);
        profitDistributionPolicy.workerProfitShareRate(BASE_WORKER_PROFIT_SHARE);
        profitDistributionPolicy.aristocratProfitShareRate(BASE_ARISTOCRAT_PROFIT_SHARE);
        profitDistributionPolicy.stateProfitShareRate(BASE_STATE_PROFIT_SHARE);

        CountryView countryData = country.getMutView(Country.class);
        for (int l = 0; l < countryData.activeLawIdsLength(); l++) {
            long lawId = countryData.activeLawIds(l);
            if (lawId != 0) {
                applyLaw(world, lawId, taxPolicy, budgetPolicy, educationPolicy, tradePolicy, productionPolicy, laborPolicy, populationPolicy, politicalPolicy, culturePolicy, profitDistributionPolicy);
            }
        }
        clampPolicies(taxPolicy, budgetPolicy, educationPolicy, tradePolicy, productionPolicy, laborPolicy, populationPolicy, politicalPolicy, culturePolicy, profitDistributionPolicy);
        TechnologyEffectUtils.applyAcquiredPolicies(ecsConstants, world.obtainEntityView(countryId));
    }
}
