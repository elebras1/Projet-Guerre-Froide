package com.populaire.projetguerrefroide.system.war;

import com.populaire.projetguerrefroide.component.Formation;
import com.populaire.projetguerrefroide.component.FormationAssignment;
import com.populaire.projetguerrefroide.component.FormationAssignmentMutView;
import com.populaire.projetguerrefroide.component.FormationBattle;
import com.populaire.projetguerrefroide.component.FormationMutView;
import com.populaire.projetguerrefroide.component.Front;
import com.populaire.projetguerrefroide.component.FrontView;
import com.populaire.projetguerrefroide.simulation.EcsConstants;
import com.populaire.projetguerrefroide.system.politics.PoliticsUtils;
import io.github.elebras1.flecs.EntityView;
import io.github.elebras1.flecs.Field;
import io.github.elebras1.flecs.Flecs;
import io.github.elebras1.flecs.Iter;
import io.github.elebras1.flecs.World;

public class FormationAssignmentRepairSystem {
    private final EcsConstants ecsConstants;

    public FormationAssignmentRepairSystem(World ecsWorld, EcsConstants ecsConstants, long phaseId) {
        this.ecsConstants = ecsConstants;
        ecsWorld.system("FormationAssignmentRepairSystem")
            .kind(phaseId)
            .with(Formation.class)
            .with(FormationAssignment.class)
            .with(FormationBattle.class).optional()
            .with(ecsConstants.onFront(), Flecs.Wildcard).inoutStage(Flecs.In)
            .write(FormationAssignment.class)
            .iter(this::repair);
    }

    private void repair(Iter iter) {
        World world = iter.stage();
        int today = PoliticsUtils.today(world, this.ecsConstants);
        boolean fighting = iter.isSet(2);
        long onFront = this.ecsConstants.onFront();
        Field<Formation> formationField = iter.field(Formation.class, 0);
        Field<FormationAssignment> assignmentField = iter.field(FormationAssignment.class, 1);
        for (int i = 0; i < iter.count(); i++) {
            FormationAssignmentMutView assignment = assignmentField.getMutView(i);
            long targetId = assignment.targetId();
            if (!world.isAlive(targetId)) {
                world.obtainEntity(iter.entity(i)).remove(FormationAssignment.class);
                continue;
            }
            EntityView target = world.obtainEntityView(targetId);
            if (!target.has(Front.class)) {
                continue;
            }
            FrontView front = target.getView(Front.class);
            if (front.attackerProvinces() + front.defenderProvinces() > 0) {
                long provinceId = formationField.<FormationMutView>getMutView(i).provinceId();
                if (!fighting && WarUtils.arrived(assignment, provinceId, today) && !world.obtainEntityView(provinceId).has(onFront, targetId)) {
                    assignment.arrivalDay(WarUtils.PENDING);
                    assignment.destinationId(0L);
                }
                continue;
            }
            long mergedIntoId = front.mergedIntoId();
            if (mergedIntoId == 0 || !world.isAlive(mergedIntoId)) {
                world.obtainEntity(iter.entity(i)).remove(FormationAssignment.class);
                continue;
            }
            assignment.targetId(mergedIntoId);
            long provinceId = formationField.<FormationMutView>getMutView(i).provinceId();
            if (!world.obtainEntityView(provinceId).has(onFront, mergedIntoId)) {
                assignment.arrivalDay(WarUtils.PENDING);
                assignment.destinationId(0L);
            }
        }
    }
}
