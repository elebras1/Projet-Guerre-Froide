package com.populaire.projetguerrefroide.system.war;

import com.populaire.projetguerrefroide.component.Country;
import com.populaire.projetguerrefroide.component.CountryCasualties;
import com.populaire.projetguerrefroide.component.CountryCasualtiesMutView;
import com.populaire.projetguerrefroide.component.CountryDemographics;
import com.populaire.projetguerrefroide.component.CountryDemographicsMutView;
import com.populaire.projetguerrefroide.component.CountryExhaustion;
import com.populaire.projetguerrefroide.component.CountryExhaustionMutView;
import com.populaire.projetguerrefroide.component.CountryMutView;
import com.populaire.projetguerrefroide.component.CountryWarSupport;
import com.populaire.projetguerrefroide.component.CountryWarSupportMutView;
import com.populaire.projetguerrefroide.component.Province;
import com.populaire.projetguerrefroide.component.ProvinceView;
import com.populaire.projetguerrefroide.simulation.EcsConstants;
import com.populaire.projetguerrefroide.system.politics.PoliticsUtils;
import io.github.elebras1.flecs.Field;
import io.github.elebras1.flecs.Iter;
import io.github.elebras1.flecs.World;

import static com.populaire.projetguerrefroide.simulation.Constants.CAPITULATION_WAR_SUPPORT;
import static com.populaire.projetguerrefroide.simulation.Constants.MAX_WAR_SUPPORT;
import static com.populaire.projetguerrefroide.simulation.Constants.WAR_SUPPORT_CAPITAL_LOSS;
import static com.populaire.projetguerrefroide.simulation.Constants.WAR_SUPPORT_DAYS;
import static com.populaire.projetguerrefroide.simulation.Constants.WAR_SUPPORT_PER_EXHAUSTION;
import static com.populaire.projetguerrefroide.simulation.Constants.WAR_SUPPORT_PER_LOSS_PERCENT;
import static com.populaire.projetguerrefroide.simulation.Constants.WAR_SUPPORT_PER_OCCUPIED_PERCENT;
import static com.populaire.projetguerrefroide.simulation.Constants.WAR_SUPPORT_WEEKLY_LOSS;

public class CountryWarSupportSystem {
    private final EcsConstants ecsConstants;

    public CountryWarSupportSystem(World ecsWorld, EcsConstants ecsConstants, long phaseId) {
        this.ecsConstants = ecsConstants;
        ecsWorld.system("CountryWarSupportSystem")
            .kind(phaseId)
            .with(Country.class)
            .with(CountryWarSupport.class)
            .with(CountryExhaustion.class)
            .with(CountryCasualties.class)
            .with(CountryDemographics.class)
            .iter(this::update);
    }

    private void update(Iter iter) {
        World world = iter.stage();
        boolean weekly = PoliticsUtils.today(world, this.ecsConstants) % WAR_SUPPORT_DAYS == 0;
        boolean[] conscriptTypes = this.ecsConstants.conscriptPopTypes();
        Field<Country> countryField = iter.field(Country.class, 0);
        Field<CountryWarSupport> supportField = iter.field(CountryWarSupport.class, 1);
        Field<CountryExhaustion> exhaustionField = iter.field(CountryExhaustion.class, 2);
        Field<CountryCasualties> casualtiesField = iter.field(CountryCasualties.class, 3);
        Field<CountryDemographics> demographicsField = iter.field(CountryDemographics.class, 4);
        for (int i = 0; i < iter.count(); i++) {
            long countryId = iter.entity(i);
            CountryWarSupportMutView support = supportField.getMutView(i);
            if (!WarUtils.atWar(world, this.ecsConstants, countryId)) {
                support.value(MAX_WAR_SUPPORT);
                support.weekDeaths(0f);
                support.capitalLost(false);
                continue;
            }
            CountryCasualtiesMutView casualties = casualtiesField.getMutView(i);
            float deaths = 0f;
            for (int p = 0; p < casualties.deathsLength(); p++) {
                deaths += casualties.deaths(p);
            }
            support.weekDeaths(support.weekDeaths() + deaths);
            float value = support.value();
            long capitalId = countryField.<CountryMutView>getMutView(i).capitalId();
            long capitalControllerId = world.obtainEntityView(capitalId).<ProvinceView>getView(Province.class).controllerId();
            boolean capitalOccupied = capitalControllerId != countryId && WarUtils.atWar(world, this.ecsConstants, countryId, capitalControllerId);
            if (capitalOccupied && !support.capitalLost()) {
                value -= WAR_SUPPORT_CAPITAL_LOSS;
            }
            support.capitalLost(capitalOccupied);
            if (weekly) {
                long inPlay = support.inPlayPopulation();
                float occupiedPercent = inPlay > 0 ? 100f * support.occupiedPopulation() / inPlay : 0f;
                CountryDemographicsMutView demographics = demographicsField.getMutView(i);
                long mobilisable = 0;
                for (int p = 0; p < conscriptTypes.length; p++) {
                    if (conscriptTypes[p]) {
                        mobilisable += demographics.totalByPopType(p);
                    }
                }
                float lossPercent = mobilisable > 0 ? 100f * support.weekDeaths() / mobilisable : 0f;
                float exhaustion = exhaustionField.<CountryExhaustionMutView>getMutView(i).value();
                value -= WAR_SUPPORT_WEEKLY_LOSS + WAR_SUPPORT_PER_OCCUPIED_PERCENT * occupiedPercent + WAR_SUPPORT_PER_LOSS_PERCENT * lossPercent + WAR_SUPPORT_PER_EXHAUSTION * exhaustion;
                support.weekDeaths(0f);
                support.inPlayPopulation(0L);
                support.occupiedPopulation(0L);
            }
            support.value(Math.max(CAPITULATION_WAR_SUPPORT, value));
        }
    }
}
