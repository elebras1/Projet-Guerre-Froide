package com.populaire.projetguerrefroide.system.war;

import com.populaire.projetguerrefroide.component.CountryCasualties;
import com.populaire.projetguerrefroide.component.CountryCasualtiesView;
import com.populaire.projetguerrefroide.component.CountryDemographics;
import com.populaire.projetguerrefroide.component.CountryDemographicsView;
import com.populaire.projetguerrefroide.component.Population;
import com.populaire.projetguerrefroide.component.PopulationMutView;
import com.populaire.projetguerrefroide.component.PopulationType;
import com.populaire.projetguerrefroide.component.PopulationTypeView;
import com.populaire.projetguerrefroide.component.WarLedger;
import com.populaire.projetguerrefroide.component.WarLedgerView;
import com.populaire.projetguerrefroide.simulation.EcsConstants;
import com.populaire.projetguerrefroide.system.politics.PoliticsUtils;
import io.github.elebras1.flecs.EntityView;
import io.github.elebras1.flecs.Field;
import io.github.elebras1.flecs.Iter;
import io.github.elebras1.flecs.World;

public class WarCasualtySystem {
    private final EcsConstants ecsConstants;

    public WarCasualtySystem(World ecsWorld, EcsConstants ecsConstants, long phaseId) {
        this.ecsConstants = ecsConstants;
        ecsWorld.system("WarCasualtySystem")
            .kind(phaseId)
            .with(Population.class)
            .with(PopulationType.class)
            .iter(this::kill);
    }

    private void kill(Iter iter) {
        World world = iter.stage();
        if (world.obtainEntityView(this.ecsConstants.warLedger()).<WarLedgerView>getView(WarLedger.class).casualtyDay() != PoliticsUtils.today(world, this.ecsConstants)) {
            return;
        }
        int popTypeIndex = iter.field(PopulationType.class, 1).<PopulationTypeView>getView(0).index();
        long countryId = 0;
        float share = 0f;
        Field<Population> populationField = iter.field(Population.class, 0);
        for (int i = 0; i < iter.count(); i++) {
            PopulationMutView population = populationField.getMutView(i);
            if (population.countryId() != countryId) {
                countryId = population.countryId();
                EntityView country = world.obtainEntityView(countryId);
                float deaths = country.<CountryCasualtiesView>getView(CountryCasualties.class).deaths(popTypeIndex);
                long total = country.<CountryDemographicsView>getView(CountryDemographics.class).totalByPopType(popTypeIndex);
                share = deaths > 0f && total > 0 ? Math.min(1f, deaths / total) : 0f;
            }
            if (share > 0f) {
                population.amount(population.amount() - Math.round(population.amount() * share));
            }
        }
    }
}
