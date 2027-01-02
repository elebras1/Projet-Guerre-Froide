package com.populaire.projetguerrefroide.system.war;

import com.populaire.projetguerrefroide.component.CountryMilitary;
import com.populaire.projetguerrefroide.component.FleetPatrol;
import com.populaire.projetguerrefroide.component.FleetPatrolMutView;
import com.populaire.projetguerrefroide.component.Formation;
import com.populaire.projetguerrefroide.component.FormationAssignment;
import com.populaire.projetguerrefroide.component.FormationAssignmentMutView;
import com.populaire.projetguerrefroide.component.FormationBattle;
import com.populaire.projetguerrefroide.component.FormationMutView;
import com.populaire.projetguerrefroide.component.FormationOrder;
import com.populaire.projetguerrefroide.component.FormationOrderMutView;
import com.populaire.projetguerrefroide.component.FormationStrength;
import com.populaire.projetguerrefroide.component.FormationStrengthMutView;
import com.populaire.projetguerrefroide.component.SeaZone;
import com.populaire.projetguerrefroide.simulation.EcsConstants;
import com.populaire.projetguerrefroide.simulation.SeaSearch;
import com.populaire.projetguerrefroide.system.military.MilitaryUtils;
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
            .with(FleetPatrol.class).optional()
            .without(FormationBattle.class)
            .write(FormationOrder.class)
            .write(FormationAssignment.class)
            .write(FleetPatrol.class)
            .iter(this::rebase);
    }

    private void rebase(Iter iter) {
        World world = iter.stage();
        int today = PoliticsUtils.today(world, this.ecsConstants);
        long seaForceTag = this.ecsConstants.seaForceTag();
        boolean ordered = iter.isSet(2);
        boolean assigned = iter.isSet(3);
        boolean patrolling = iter.isSet(4);
        Field<Formation> formationField = iter.field(Formation.class, 0);
        Field<FormationStrength> strengthField = iter.field(FormationStrength.class, 1);
        for (int i = 0; i < iter.count(); i++) {
            FormationMutView formation = formationField.getMutView(i);
            FormationStrengthMutView strength = strengthField.getMutView(i);
            if (formation.forceTypeTagId() != seaForceTag || strength.units() == 0) {
                continue;
            }
            long formationId = iter.entity(i);
            long zoneId = patrolling ? iter.field(FleetPatrol.class, 4).<FleetPatrolMutView>getMutView(i).zoneId() : 0L;
            int kind = WarUtils.ORDER_HOLD;
            boolean returning = false;
            boolean sailing = false;
            int arrivalDay = WarUtils.PENDING;
            if (assigned) {
                FormationAssignmentMutView assignment = iter.field(FormationAssignment.class, 3).getMutView(i);
                kind = assignment.order();
                returning = assignment.destinationId() == formation.baseId();
                arrivalDay = assignment.arrivalDay();
                sailing = arrivalDay != WarUtils.PENDING && assignment.destinationId() != formation.provinceId();
            }
            if (ordered) {
                FormationOrderMutView order = iter.field(FormationOrder.class, 2).getMutView(i);
                long targetId = order.targetId();
                kind = order.order();
                returning = false;
                world.obtainEntity(formationId).remove(FormationOrder.class);
                if (world.obtainEntityView(targetId).has(SeaZone.class)) {
                    zoneId = targetId;
                } else {
                    zoneId = 0L;
                    formation.baseId(targetId);
                }
            }
            boolean harbour = this.seaSearch.harbour(world, formation.countryId(), formation.baseId());
            if (!ordered && harbour) {
                boolean docked = formation.provinceId() == formation.baseId();
                boolean settled = zoneId == 0L ? docked && !assigned
                    : docked ? !this.repaired(world, formation, strength)
                    : today - arrivalDay < strength.endurance() || this.repaired(world, formation, strength);
                if (sailing || settled) {
                    continue;
                }
                returning = zoneId != 0L && !docked;
            }
            if (!harbour && !this.moveBase(world, formation)) {
                world.obtainEntity(formationId).add(this.ecsConstants.formationDisbandOrder());
                continue;
            }
            float distance = zoneId == 0L ? SeaSearch.UNREACHABLE : this.seaSearch.zone(world, formation.countryId(), formation.baseId(), zoneId);
            if (distance == SeaSearch.UNREACHABLE) {
                world.obtainEntity(formationId).remove(FleetPatrol.class);
                this.dock(world, formationId, formation, strength);
                continue;
            }
            FleetPatrolMutView patrol = world.obtainEntityView(formationId).ensure(FleetPatrol.class);
            patrol.zoneId(zoneId);
            patrol.distance(distance);
            if (returning) {
                this.sail(world, formationId, strength, zoneId, kind, formation.baseId(), this.seaSearch.port(world, formation.countryId(), formation.provinceId(), formation.baseId()));
            } else if (ordered || harbour) {
                float crossing = this.seaSearch.zone(world, formation.countryId(), formation.provinceId(), zoneId);
                this.sail(world, formationId, strength, zoneId, kind, this.seaSearch.reachedId(), crossing);
            }
        }
    }

    private boolean repaired(World world, FormationMutView formation, FormationStrengthMutView strength) {
        float ceiling = MilitaryUtils.fillRatio(world.obtainEntityView(formation.countryId()).getView(CountryMilitary.class));
        return strength.weakest() + WarUtils.dailyReinforcement(world, this.ecsConstants, formation.countryId(), formation.baseId()) >= ceiling;
    }

    private boolean moveBase(World world, FormationMutView formation) {
        if (this.seaSearch.nearestPort(world, formation.countryId(), formation.provinceId()) == SeaSearch.UNREACHABLE) {
            return false;
        }
        formation.baseId(this.seaSearch.reachedId());
        return true;
    }

    private void dock(World world, long formationId, FormationMutView formation, FormationStrengthMutView strength) {
        long baseId = formation.baseId();
        if (formation.provinceId() == baseId) {
            world.obtainEntity(formationId).remove(FormationAssignment.class);
            return;
        }
        this.sail(world, formationId, strength, baseId, WarUtils.ORDER_HOLD, baseId, this.seaSearch.port(world, formation.countryId(), formation.provinceId(), baseId));
    }

    private void sail(World world, long formationId, FormationStrengthMutView strength, long targetId, int kind, long destinationId, float distance) {
        FormationAssignmentMutView assignment = world.obtainEntityView(formationId).ensure(FormationAssignment.class);
        assignment.targetId(targetId);
        assignment.order(kind);
        assignment.arrivalDay(PoliticsUtils.today(world, this.ecsConstants) + WarUtils.sailingDays(distance, strength.speeds(0)));
        assignment.destinationId(destinationId);
    }
}
