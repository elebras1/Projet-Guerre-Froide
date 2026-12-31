package com.populaire.projetguerrefroide.system.war;

import com.populaire.projetguerrefroide.component.Formation;
import com.populaire.projetguerrefroide.component.FormationAssignment;
import com.populaire.projetguerrefroide.component.FormationAssignmentMutView;
import com.populaire.projetguerrefroide.component.FormationBattle;
import com.populaire.projetguerrefroide.component.FormationMutView;
import com.populaire.projetguerrefroide.component.FormationOrder;
import com.populaire.projetguerrefroide.component.FormationOrderMutView;
import com.populaire.projetguerrefroide.component.FormationStrength;
import com.populaire.projetguerrefroide.component.FormationStrengthMutView;
import com.populaire.projetguerrefroide.simulation.EcsConstants;
import com.populaire.projetguerrefroide.simulation.SeaSearch;
import com.populaire.projetguerrefroide.system.politics.PoliticsUtils;
import io.github.elebras1.flecs.Field;
import io.github.elebras1.flecs.Iter;
import io.github.elebras1.flecs.World;

public class FleetBaseSystem {
    private final EcsConstants ecsConstants;
    private final SeaSearch seaSearch;

    public FleetBaseSystem(World ecsWorld, EcsConstants ecsConstants, long phaseId) {
        this.ecsConstants = ecsConstants;
        this.seaSearch = new SeaSearch(ecsConstants);
        ecsWorld.system("FleetBaseSystem")
            .kind(phaseId)
            .with(Formation.class)
            .with(FormationStrength.class)
            .with(FormationOrder.class).optional()
            .with(FormationAssignment.class).optional()
            .without(FormationBattle.class)
            .write(FormationOrder.class)
            .write(FormationAssignment.class)
            .iter(this::rebase);
    }

    private void rebase(Iter iter) {
        World world = iter.stage();
        int today = PoliticsUtils.today(world, this.ecsConstants);
        long seaForceTag = this.ecsConstants.seaForceTag();
        boolean ordered = iter.isSet(2);
        boolean assigned = iter.isSet(3);
        Field<Formation> formationField = iter.field(Formation.class, 0);
        Field<FormationStrength> strengthField = iter.field(FormationStrength.class, 1);
        for (int i = 0; i < iter.count(); i++) {
            FormationMutView formation = formationField.getMutView(i);
            FormationStrengthMutView strength = strengthField.getMutView(i);
            if (formation.forceTypeTagId() != seaForceTag || strength.units() == 0) {
                continue;
            }
            long formationId = iter.entity(i);
            long countryId = formation.countryId();
            long provinceId = formation.provinceId();
            long baseId = formation.baseId();
            if (ordered) {
                baseId = iter.field(FormationOrder.class, 2).<FormationOrderMutView>getMutView(i).targetId();
                world.obtainEntity(formationId).remove(FormationOrder.class);
            }
            boolean harbour = this.seaSearch.harbour(world, countryId, baseId);
            if (!ordered && harbour) {
                boolean sailing = assigned && iter.field(FormationAssignment.class, 3).<FormationAssignmentMutView>getMutView(i).arrivalDay() != WarUtils.PENDING;
                if (provinceId != baseId && sailing) {
                    continue;
                }
                if (provinceId == baseId && !assigned) {
                    continue;
                }
            }
            float distance = harbour ? this.seaSearch.port(world, countryId, provinceId, baseId) : SeaSearch.UNREACHABLE;
            if (distance == SeaSearch.UNREACHABLE) {
                distance = this.seaSearch.nearestPort(world, countryId, provinceId);
            }
            if (distance == SeaSearch.UNREACHABLE) {
                world.obtainEntity(formationId).add(this.ecsConstants.formationDisbandOrder());
                continue;
            }
            long portId = this.seaSearch.reachedId();
            formation.baseId(portId);
            if (portId == provinceId) {
                world.obtainEntity(formationId).remove(FormationAssignment.class);
                continue;
            }
            FormationAssignmentMutView assignment = world.obtainEntityView(formationId).ensure(FormationAssignment.class);
            assignment.targetId(portId);
            assignment.order(WarUtils.ORDER_HOLD);
            assignment.arrivalDay(today + WarUtils.sailingDays(distance, strength.speeds(0)));
            assignment.destinationId(portId);
        }
    }
}
