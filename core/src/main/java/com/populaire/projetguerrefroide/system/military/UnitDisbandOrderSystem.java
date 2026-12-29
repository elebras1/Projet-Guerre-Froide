package com.populaire.projetguerrefroide.system.military;

import io.github.elebras1.flecs.EntityView;
import io.github.elebras1.flecs.Field;
import io.github.elebras1.flecs.Iter;
import io.github.elebras1.flecs.World;
import com.populaire.projetguerrefroide.component.*;
import com.populaire.projetguerrefroide.simulation.EcsConstants;

public class UnitDisbandOrderSystem {

    private final EcsConstants ecsConstants;

    public UnitDisbandOrderSystem(World ecsWorld, EcsConstants ecsConstants, long phaseId) {
        this.ecsConstants = ecsConstants;
        ecsWorld.system("UnitDisbandOrderSystem")
            .kind(phaseId)
            .with(UnitInstance.class)
            .without(AirWing.class)
            .read(ecsConstants.formationDisbandOrder())
            .write(UnitInstance.class)
            .iter(this::disband);
    }

    private void disband(Iter iter) {
        World world = iter.stage();
        long disbandOrder = this.ecsConstants.formationDisbandOrder();
        if (world.count(disbandOrder) == 0) {
            return;
        }
        Field<UnitInstance> unitField = iter.field(UnitInstance.class, 0);
        long formationId = 0;
        boolean disbanding = false;
        for (int i = 0; i < iter.count(); i++) {
            UnitInstanceView unit = unitField.getMutView(i);
            if (unit.formationId() != formationId) {
                formationId = unit.formationId();
                EntityView formation = world.obtainEntityView(formationId);
                disbanding = formation.has(disbandOrder) && !formation.has(FormationBattle.class);
            }
            if (disbanding) {
                world.obtainEntityView(iter.entity(i)).destruct();
            }
        }
    }
}
