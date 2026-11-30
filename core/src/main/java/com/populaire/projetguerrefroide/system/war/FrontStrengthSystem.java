package com.populaire.projetguerrefroide.system.war;

import com.populaire.projetguerrefroide.component.Formation;
import com.populaire.projetguerrefroide.component.FormationAssignment;
import com.populaire.projetguerrefroide.component.FormationAssignmentMutView;
import com.populaire.projetguerrefroide.component.FormationBattle;
import com.populaire.projetguerrefroide.component.FormationStrength;
import com.populaire.projetguerrefroide.component.FormationStrengthMutView;
import com.populaire.projetguerrefroide.component.FormationView;
import com.populaire.projetguerrefroide.component.Front;
import com.populaire.projetguerrefroide.component.FrontMutView;
import com.populaire.projetguerrefroide.simulation.EcsConstants;
import com.populaire.projetguerrefroide.system.politics.PoliticsUtils;
import io.github.elebras1.flecs.EntityView;
import io.github.elebras1.flecs.Field;
import io.github.elebras1.flecs.Iter;
import io.github.elebras1.flecs.World;

public class FrontStrengthSystem {
    private final EcsConstants ecsConstants;

    public FrontStrengthSystem(World ecsWorld, EcsConstants ecsConstants, long phaseId) {
        this.ecsConstants = ecsConstants;
        ecsWorld.system("FrontStrengthSystem")
            .kind(phaseId)
            .with(Formation.class)
            .with(FormationStrength.class)
            .with(FormationAssignment.class).optional()
            .with(FormationBattle.class).optional()
            .without(ecsConstants.formationRouted())
            .iter(this::spread);
    }

    private void spread(Iter iter) {
        World world = iter.stage();
        if (world.count(Front.class) == 0) {
            return;
        }
        int today = PoliticsUtils.today(world, this.ecsConstants);
        long landForceTag = this.ecsConstants.landForceTag();
        long onFront = this.ecsConstants.onFront();
        boolean assigned = iter.isSet(2);
        boolean engaged = iter.isSet(3);
        Field<Formation> formationField = iter.field(Formation.class, 0);
        Field<FormationStrength> strengthField = iter.field(FormationStrength.class, 1);
        Field<FormationAssignment> assignmentField = assigned ? iter.field(FormationAssignment.class, 2) : null;
        for (int i = 0; i < iter.count(); i++) {
            FormationView formation = formationField.getMutView(i);
            FormationStrengthMutView strength = strengthField.getMutView(i);
            if (formation.forceTypeTagId() != landForceTag || strength.units() == 0) {
                continue;
            }
            long countryId = formation.countryId();
            long provinceId = formation.provinceId();
            float amount = strength.strength();
            int units = strength.units();
            if (assigned) {
                FormationAssignmentMutView assignment = assignmentField.getMutView(i);
                long targetId = assignment.targetId();
                if (world.obtainEntityView(targetId).has(Front.class)) {
                    if (WarUtils.arrived(assignment, provinceId, today) || engaged) {
                        this.add(world, targetId, countryId, amount, units, !engaged && assignment.order() == WarUtils.ORDER_ADVANCE);
                    }
                    continue;
                }
                if (!WarUtils.arrived(assignment, provinceId, today)) {
                    continue;
                }
            }
            EntityView province = world.obtainEntityView(provinceId);
            for (int k = 0; ; k++) {
                long frontId = province.target(onFront, k);
                if (frontId == 0) {
                    break;
                }
                this.add(world, frontId, countryId, amount, units, false);
                province = world.obtainEntityView(provinceId);
            }
        }
    }

    private void add(World world, long frontId, long countryId, float amount, int units, boolean advancing) {
        FrontMutView front = world.obtainEntityView(frontId).getMutView(Front.class);
        int side = WarUtils.side(world, this.ecsConstants, countryId, front.warId());
        front = world.obtainEntityView(frontId).getMutView(Front.class);
        if (side == WarUtils.ATTACKER) {
            front.attackerStrength(front.attackerStrength() + amount);
            if (advancing) {
                front.attackerAdvancing(front.attackerAdvancing() + amount);
                front.attackerAdvancingUnits(front.attackerAdvancingUnits() + units);
            }
        } else if (side == WarUtils.DEFENDER) {
            front.defenderStrength(front.defenderStrength() + amount);
            if (advancing) {
                front.defenderAdvancing(front.defenderAdvancing() + amount);
                front.defenderAdvancingUnits(front.defenderAdvancingUnits() + units);
            }
        }
    }
}
