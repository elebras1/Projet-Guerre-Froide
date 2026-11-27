package com.populaire.projetguerrefroide.simulation;

import com.populaire.projetguerrefroide.TestGdxFiles;
import com.populaire.projetguerrefroide.component.*;
import com.populaire.projetguerrefroide.dao.impl.WorldDaoImpl;
import com.populaire.projetguerrefroide.loader.WorldLoader;
import com.populaire.projetguerrefroide.system.EconomyPipelines;
import com.populaire.projetguerrefroide.system.politics.PoliticsUtils;
import com.populaire.projetguerrefroide.system.state.LawEffectUtils;
import io.github.elebras1.flecs.EntityView;
import io.github.elebras1.flecs.Query;
import io.github.elebras1.flecs.World;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static com.populaire.projetguerrefroide.simulation.Constants.IDEOLOGY_COUNT;
import static com.populaire.projetguerrefroide.simulation.Constants.LAW_GROUP_COUNT;
import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;

public class PoliticsTest {

    @Test
    public void lawEffectsRecomputeLikeTheStartAndRevertAfterAnEnactment() {
        TestGdxFiles.install();
        World ecsWorld = new World();
        ComponentRegistry.register(ecsWorld);
        SimulationContext simulationContext = new SimulationContext(ecsWorld);
        EconomyPipelines economyPipelines = new EconomyPipelines(simulationContext);
        new WorldLoader(new WorldDaoImpl()).createWorld(simulationContext);
        economyPipelines.initialize();
        EcsConstants ecsConstants = simulationContext.getEcsConstants();

        List<Long> countries = new ArrayList<>();
        Query countryQuery = ecsWorld.query().with(Country.class).with(CountryPolitics.class).build();
        countryQuery.each((long id) -> countries.add(id));
        for (long countryId : countries) {
            float[] start = policies(ecsWorld.obtainEntityView(countryId));
            LawEffectUtils.recompute(ecsWorld, ecsConstants, countryId);
            assertArrayEquals(start, policies(ecsWorld.obtainEntityView(countryId)), ecsWorld.obtainEntity(countryId).name());
        }

        long usa = ecsWorld.lookup("USA");
        assertEquals(ecsWorld.lookup("social_liberal_idolg"), ecsWorld.obtainEntityView(usa).<CountryView>getView(Country.class).ideologyId());
        float[] start = policies(ecsWorld.obtainEntityView(usa));
        long[] lawIds = new long[LAW_GROUP_COUNT];
        PoliticsUtils.enact(ecsWorld, ecsConstants, usa, ecsWorld.lookup("free_trade"), lawIds);
        CountryTradePolicyView trade = ecsWorld.obtainEntityView(usa).getView(CountryTradePolicy.class);
        assertEquals(0.05f, trade.tariffRate(), 1e-6f);
        assertNotEquals(start[19], trade.tariffRate());
        PoliticsUtils.enact(ecsWorld, ecsConstants, usa, ecsWorld.lookup("protectionism"), lawIds);
        assertArrayEquals(start, policies(ecsWorld.obtainEntityView(usa)));

        long sov = ecsWorld.lookup("SOV");
        PoliticsUtils.enact(ecsWorld, ecsConstants, sov, ecsWorld.lookup("interventionism"), lawIds);
        CountryView soviet = ecsWorld.obtainEntityView(sov).getView(Country.class);
        assertNotEquals(ecsWorld.lookup("proletarian_dictatorship_gov"), soviet.governmentId());
        CountryProfitDistributionPolicyView shares = ecsWorld.obtainEntityView(sov).getView(CountryProfitDistributionPolicy.class);
        assertNotEquals(0f, shares.capitalistProfitShareRate());

        economyPipelines.advanceDay();
        for (int day = 1; day < 30; day++) {
            economyPipelines.advanceDay();
        }
        CountryPoliticsView usaPolitics = ecsWorld.obtainEntityView(usa).getView(CountryPolitics.class);
        float total = 0f;
        for (int k = 0; k < IDEOLOGY_COUNT; k++) {
            assertEquals(usaPolitics.startPopularity(k), usaPolitics.popularity(k), 0.01f);
            total += usaPolitics.popularity(k);
        }
        assertEquals(1f, total, 1e-3f);
    }

    private static float[] policies(EntityView country) {
        CountryTaxPolicyView tax = country.getView(CountryTaxPolicy.class);
        CountryBudgetPolicyView budget = country.getView(CountryBudgetPolicy.class);
        CountryEducationPolicyView education = country.getView(CountryEducationPolicy.class);
        CountryTradePolicyView trade = country.getView(CountryTradePolicy.class);
        CountryProductionPolicyView production = country.getView(CountryProductionPolicy.class);
        CountryLaborPolicyView labor = country.getView(CountryLaborPolicy.class);
        CountryPopulationPolicyView population = country.getView(CountryPopulationPolicy.class);
        CountryPoliticalPolicyView political = country.getView(CountryPoliticalPolicy.class);
        CountryCulturePolicyView culture = country.getView(CountryCulturePolicy.class);
        CountryProfitDistributionPolicyView profit = country.getView(CountryProfitDistributionPolicy.class);
        return new float[] {
            tax.poorTaxRate(), tax.middleTaxRate(), tax.richTaxRate(), tax.resourceTaxRate(), tax.profitTaxRate(),
            budget.socialSpendingRate(), budget.militarySpendingRate(), budget.administrationSpendingRate(), budget.popSpending(), budget.clergyFundingRate(),
            budget.publicHealthRate(), budget.pensionRate(), budget.basicPensionRate(), budget.conscriptionRate(),
            education.educationSpendingRate(), education.educationEfficiency(), education.researchEfficiency(), education.publicSchooling(), education.religiousSchooling(),
            trade.tariffRate(), trade.tariffFloor(),
            production.factoryOutputModifier(), production.factoryInputModifier(), production.rgoOutputModifier(), production.constructionSpeed(),
            production.maximumEconomyScaleFactor(), production.stateConstruction(), production.industrySubsidyRate(), production.publicWorksModifier(),
            labor.minWageFactor(), labor.slaveryAllowed() ? 1f : 0f, labor.administeredWages(),
            population.popGrowthFactor(), population.migrationPull(), population.migrationPush(), population.workforceShareModifier(),
            political.politicalConsciousness(), political.politicalRadicalism(), political.suppression(), political.socialMobility(), political.classRigidity(),
            political.administrativeEfficiency(),
            culture.religiousConversionSpeed(), culture.secularism(), culture.assimilationRate(), culture.religiousDonationRate(),
            profit.capitalistProfitShareRate(), profit.workerProfitShareRate(), profit.aristocratProfitShareRate(), profit.stateProfitShareRate()
        };
    }
}
