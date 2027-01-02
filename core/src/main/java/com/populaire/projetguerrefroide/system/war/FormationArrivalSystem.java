package com.populaire.projetguerrefroide.system.war;

import com.populaire.projetguerrefroide.component.Formation;
import com.populaire.projetguerrefroide.component.FormationAssignment;
import com.populaire.projetguerrefroide.component.FormationAssignmentMutView;
import com.populaire.projetguerrefroide.component.FormationBattle;
import com.populaire.projetguerrefroide.component.FormationMutView;
import com.populaire.projetguerrefroide.component.Province;
import com.populaire.projetguerrefroide.component.ProvinceView;
import com.populaire.projetguerrefroide.component.SeaZoneMember;
import com.populaire.projetguerrefroide.simulation.EcsConstants;
import com.populaire.projetguerrefroide.system.politics.PoliticsUtils;
import io.github.elebras1.flecs.Field;
import io.github.elebras1.flecs.Iter;
import io.github.elebras1.flecs.World;

public class FormationArrivalSystem {
    private final EcsConstants ecsConstants;

    public FormationArrivalSystem(World ecsWorld, EcsConstants ecsConstants, long phaseId) {
        this.ecsConstants = ecsConstants;
        ecsWorld.system("FormationArrivalSystem")
            .kind(phaseId)
            .with(Formation.class)
            .with(FormationAssignment.class)
            .without(FormationBattle.class)
            .iter(this::arrive);
    }

    private void arrive(Iter iter) {
        World world = iter.stage();
        int today = PoliticsUtils.today(world, this.ecsConstants);
        long rebels = this.ecsConstants.rebels();
        Field<Formation> formationField = iter.field(Formation.class, 0);
        Field<FormationAssignment> assignmentField = iter.field(FormationAssignment.class, 1);
        for (int i = 0; i < iter.count(); i++) {
            FormationAssignmentMutView assignment = assignmentField.getMutView(i);
            int arrivalDay = assignment.arrivalDay();
            long destinationId = assignment.destinationId();
            FormationMutView formation = formationField.getMutView(i);
            if (arrivalDay == WarUtils.PENDING || arrivalDay > today || destinationId == 0 || formation.provinceId() == destinationId) {
                continue;
            }
            if (world.obtainEntityView(destinationId).has(SeaZoneMember.class)) {
                formation.provinceId(destinationId);
                continue;
            }
            ProvinceView destination = world.obtainEntityView(destinationId).getView(Province.class);
            long controllerId = destination.controllerId();
            int access = WarUtils.access(world, this.ecsConstants, formation.countryId(), controllerId, destination.ownerId());
            boolean guerrilla = assignment.order() == WarUtils.ORDER_GUERRILLA;
            if ((access & WarUtils.SAFE) != 0 || (controllerId == rebels && access == WarUtils.ENTER)) {
                formation.provinceId(destinationId);
            } else if (guerrilla && access == WarUtils.ENTER) {
                formation.provinceId(destinationId);
                WarUtils.rise(world, this.ecsConstants, destinationId, formation.countryId());
            } else {
                assignment.arrivalDay(WarUtils.PENDING);
                assignment.destinationId(0L);
            }
        }
    }
}
