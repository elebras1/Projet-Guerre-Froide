package com.populaire.projetguerrefroide.system.politics;

import com.populaire.projetguerrefroide.component.Population;
import com.populaire.projetguerrefroide.component.PopulationIdeology;
import com.populaire.projetguerrefroide.component.PopulationIdeologyMutView;
import com.populaire.projetguerrefroide.component.PopulationMutView;
import com.populaire.projetguerrefroide.component.Province;
import com.populaire.projetguerrefroide.component.ProvinceView;
import com.populaire.projetguerrefroide.component.RegionGuerrilla;
import com.populaire.projetguerrefroide.component.RegionGuerrillaMutView;
import com.populaire.projetguerrefroide.simulation.EcsConstants;
import io.github.elebras1.flecs.Field;
import io.github.elebras1.flecs.Iter;
import io.github.elebras1.flecs.World;

import static com.populaire.projetguerrefroide.simulation.Constants.MILITARY_AI_DAYS;

public class PopulationRegionSupportSystem {
    private final EcsConstants ecsConstants;

    public PopulationRegionSupportSystem(World ecsWorld, EcsConstants ecsConstants, long phaseId) {
        this.ecsConstants = ecsConstants;
        ecsWorld.system("PopulationRegionSupportSystem")
            .kind(phaseId)
            .with(Population.class)
            .with(PopulationIdeology.class)
            .write(RegionGuerrilla.class)
            .iter(this::spread);
    }

    private void spread(Iter iter) {
        World world = iter.stage();
        if (PoliticsUtils.today(world, this.ecsConstants) % MILITARY_AI_DAYS != 0) {
            return;
        }
        Field<Population> populationField = iter.field(Population.class, 0);
        Field<PopulationIdeology> ideologyField = iter.field(PopulationIdeology.class, 1);
        long provinceId = 0L;
        long regionId = 0L;
        for (int i = 0; i < iter.count(); i++) {
            PopulationMutView population = populationField.getMutView(i);
            int amount = population.amount();
            if (amount <= 0) {
                continue;
            }
            if (population.provinceId() != provinceId) {
                provinceId = population.provinceId();
                regionId = world.obtainEntityView(provinceId).<ProvinceView>getView(Province.class).regionId();
            }
            RegionGuerrillaMutView region = world.obtainEntityView(regionId).getMutView(RegionGuerrilla.class);
            PopulationIdeologyMutView ideology = ideologyField.getMutView(i);
            for (int k = 0; k < ideology.sharesLength(); k++) {
                region.supporters(k, region.supporters(k) + ideology.shares(k) * amount);
            }
            region.population(region.population() + amount);
        }
    }
}
