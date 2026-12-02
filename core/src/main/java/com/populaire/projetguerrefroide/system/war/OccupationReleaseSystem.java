package com.populaire.projetguerrefroide.system.war;

import com.populaire.projetguerrefroide.component.Province;
import com.populaire.projetguerrefroide.component.ProvinceTransfer;
import com.populaire.projetguerrefroide.component.ProvinceView;
import com.populaire.projetguerrefroide.simulation.EcsConstants;
import io.github.elebras1.flecs.Field;
import io.github.elebras1.flecs.Iter;
import io.github.elebras1.flecs.World;

public class OccupationReleaseSystem {
    private final EcsConstants ecsConstants;

    public OccupationReleaseSystem(World ecsWorld, EcsConstants ecsConstants, long phaseId) {
        this.ecsConstants = ecsConstants;
        ecsWorld.system("OccupationReleaseSystem")
            .kind(phaseId)
            .with(Province.class)
            .with(ecsConstants.occupiedByWar())
            .without(ProvinceTransfer.class)
            .iter(this::release);
    }

    private void release(Iter iter) {
        World world = iter.stage();
        Field<Province> provinceField = iter.field(Province.class, 0);
        for (int i = 0; i < iter.count(); i++) {
            ProvinceView province = provinceField.getMutView(i);
            long ownerId = province.ownerId();
            if (!WarUtils.atWar(world, this.ecsConstants, ownerId, province.controllerId())) {
                WarUtils.occupy(world, this.ecsConstants, iter.entity(i), ownerId);
            }
        }
    }
}
