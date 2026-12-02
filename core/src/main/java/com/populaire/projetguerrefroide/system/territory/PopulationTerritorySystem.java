package com.populaire.projetguerrefroide.system.territory;

import com.populaire.projetguerrefroide.component.Population;
import com.populaire.projetguerrefroide.component.PopulationMutView;
import com.populaire.projetguerrefroide.component.Province;
import com.populaire.projetguerrefroide.component.ProvinceTransfer;
import com.populaire.projetguerrefroide.component.ProvinceTransferMutView;
import com.populaire.projetguerrefroide.component.ProvinceView;
import io.github.elebras1.flecs.EntityView;
import io.github.elebras1.flecs.Field;
import io.github.elebras1.flecs.Iter;
import io.github.elebras1.flecs.World;

public class PopulationTerritorySystem {

    public PopulationTerritorySystem(World ecsWorld, long phaseId) {
        ecsWorld.system("PopulationTerritorySystem")
            .kind(phaseId)
            .with(Population.class)
            .iter(this::move);
    }

    private void move(Iter iter) {
        World world = iter.stage();
        if (world.count(ProvinceTransfer.class) == 0) {
            return;
        }
        Field<Population> populationField = iter.field(Population.class, 0);
        for (int i = 0; i < iter.count(); i++) {
            PopulationMutView population = populationField.getMutView(i);
            EntityView province = world.obtainEntityView(population.provinceId());
            if (!province.has(ProvinceTransfer.class)) {
                continue;
            }
            ProvinceView data = province.getView(Province.class);
            population.countryId(data.ownerId());
            population.regionInstanceId(data.regionInstanceId());
            ProvinceTransferMutView transfer = province.getMutView(ProvinceTransfer.class);
            transfer.deposits(transfer.deposits() + population.deposit());
        }
    }
}
