package com.populaire.projetguerrefroide.system.war;

import com.populaire.projetguerrefroide.component.FleetPatrol;
import com.populaire.projetguerrefroide.component.FleetPatrolMutView;
import com.populaire.projetguerrefroide.component.Formation;
import com.populaire.projetguerrefroide.component.FormationAssignment;
import com.populaire.projetguerrefroide.component.FormationAssignmentMutView;
import com.populaire.projetguerrefroide.component.FormationMutView;
import com.populaire.projetguerrefroide.component.FormationStrength;
import com.populaire.projetguerrefroide.component.FormationStrengthMutView;
import com.populaire.projetguerrefroide.component.SeaTheatre;
import com.populaire.projetguerrefroide.component.SeaTheatreMutView;
import com.populaire.projetguerrefroide.simulation.EcsConstants;
import com.populaire.projetguerrefroide.system.politics.PoliticsUtils;
import io.github.elebras1.flecs.Field;
import io.github.elebras1.flecs.Iter;
import io.github.elebras1.flecs.World;

public class SeaTheatreStrengthSystem {
    private final EcsConstants ecsConstants;

    public SeaTheatreStrengthSystem(World ecsWorld, EcsConstants ecsConstants, long phaseId) {
        this.ecsConstants = ecsConstants;
        ecsWorld.system("SeaTheatreStrengthSystem")
            .kind(phaseId)
            .with(Formation.class)
            .with(FormationStrength.class)
            .with(FormationAssignment.class)
            .with(FleetPatrol.class)
            .read(SeaTheatre.class)
            .iter(this::spread);
    }

    private void spread(Iter iter) {
        World world = iter.stage();
        int today = PoliticsUtils.today(world, this.ecsConstants);
        Field<Formation> formationField = iter.field(Formation.class, 0);
        Field<FormationStrength> strengthField = iter.field(FormationStrength.class, 1);
        Field<FormationAssignment> assignmentField = iter.field(FormationAssignment.class, 2);
        Field<FleetPatrol> patrolField = iter.field(FleetPatrol.class, 3);
        for (int i = 0; i < iter.count(); i++) {
            FormationMutView formation = formationField.getMutView(i);
            FormationStrengthMutView strength = strengthField.getMutView(i);
            FormationAssignmentMutView assignment = assignmentField.getMutView(i);
            long zoneId = patrolField.<FleetPatrolMutView>getMutView(i).zoneId();
            long countryId = formation.countryId();
            boolean stationed = strength.units() > 0 && WarUtils.stationed(world, assignment, formation.provinceId(), today);
            float presence = stationed ? WarUtils.presence(strength, patrolField.<FleetPatrolMutView>getMutView(i).distance()) : 0f;
            float force = stationed && assignment.order() == WarUtils.ORDER_PATROL
                ? (strength.attack() + strength.defence()) * strength.organisation() / strength.units() * presence : 0f;
            float sweep = strength.sweep() * presence;
            for (int w = 0; ; w++) {
                long warId = WarUtils.war(world, this.ecsConstants, countryId, w);
                if (warId == 0) {
                    break;
                }
                int side = WarUtils.side(world, this.ecsConstants, countryId, warId);
                SeaTheatreMutView theatre = world.obtainEntityView(WarUtils.theatre(world, this.ecsConstants, warId, zoneId)).getMutView(SeaTheatre.class);
                if (side == WarUtils.ATTACKER) {
                    theatre.attackerFleets(theatre.attackerFleets() + 1);
                    theatre.attackerForce(theatre.attackerForce() + force);
                    theatre.attackerSweep(theatre.attackerSweep() + sweep);
                } else {
                    theatre.defenderFleets(theatre.defenderFleets() + 1);
                    theatre.defenderForce(theatre.defenderForce() + force);
                    theatre.defenderSweep(theatre.defenderSweep() + sweep);
                }
            }
        }
    }
}
