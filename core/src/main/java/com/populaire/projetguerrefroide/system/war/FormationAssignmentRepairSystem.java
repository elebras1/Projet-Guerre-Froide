package com.populaire.projetguerrefroide.system.war;

import com.populaire.projetguerrefroide.component.Formation;
import com.populaire.projetguerrefroide.component.FormationAssignment;
import com.populaire.projetguerrefroide.component.FormationAssignmentMutView;
import com.populaire.projetguerrefroide.component.FormationMutView;
import com.populaire.projetguerrefroide.component.Front;
import com.populaire.projetguerrefroide.component.FrontView;
import com.populaire.projetguerrefroide.simulation.EcsConstants;
import io.github.elebras1.flecs.EntityView;
import io.github.elebras1.flecs.Field;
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
            .write(FormationAssignment.class)
            .iter(this::repair);
    }

    private void repair(Iter iter) {
        World world = iter.stage();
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
                continue;
            }
            long mergedIntoId = front.mergedIntoId();
            if (mergedIntoId == 0 || !world.isAlive(mergedIntoId)) {
                world.obtainEntity(iter.entity(i)).remove(FormationAssignment.class);
                continue;
            }
            assignment.targetId(mergedIntoId);
            long provinceId = formationField.<FormationMutView>getMutView(i).provinceId();
            if (!world.obtainEntityView(provinceId).has(this.ecsConstants.onFront(), mergedIntoId)) {
                assignment.arrivalDay(WarUtils.PENDING);
                assignment.destinationId(0L);
            }
        }
    }
}
