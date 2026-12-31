package com.populaire.projetguerrefroide.system.war;

import com.github.tommyettinger.ds.LongList;
import com.populaire.projetguerrefroide.component.Formation;
import com.populaire.projetguerrefroide.component.FormationAssignment;
import com.populaire.projetguerrefroide.component.FormationAssignmentMutView;
import com.populaire.projetguerrefroide.component.FormationOrder;
import com.populaire.projetguerrefroide.component.FormationOrderView;
import com.populaire.projetguerrefroide.component.FormationStrength;
import com.populaire.projetguerrefroide.component.FormationStrengthView;
import com.populaire.projetguerrefroide.component.FormationView;
import com.populaire.projetguerrefroide.simulation.EcsConstants;
import com.populaire.projetguerrefroide.simulation.RouteSearch;
import com.populaire.projetguerrefroide.system.politics.PoliticsUtils;
import io.github.elebras1.flecs.Field;
import io.github.elebras1.flecs.Iter;
import io.github.elebras1.flecs.World;

public class FormationAssignmentSystem {
    private static final int ENTRY_SIZE = 5;

    private final EcsConstants ecsConstants;
    private final LongList requests = new LongList();
    private final RouteSearch routeSearch;

    public FormationAssignmentSystem(World ecsWorld, EcsConstants ecsConstants, long phaseId) {
        this.ecsConstants = ecsConstants;
        this.routeSearch = new RouteSearch(ecsConstants);
        ecsWorld.system("FormationAssignmentSystem")
            .kind(phaseId)
            .with(Formation.class)
            .with(FormationOrder.class).optional()
            .with(FormationAssignment.class).optional()
            .write(FormationOrder.class)
            .write(FormationAssignment.class)
            .run(this::assign);
    }

    private void assign(Iter iter) {
        World world = iter.stage();
        int today = PoliticsUtils.today(world, this.ecsConstants);
        long landForceTag = this.ecsConstants.landForceTag();
        this.requests.clear();
        while (iter.next()) {
            boolean ordered = iter.isSet(1);
            boolean assigned = iter.isSet(2);
            if (!ordered && !assigned) {
                continue;
            }
            Field<Formation> formationField = iter.field(Formation.class, 0);
            Field<FormationOrder> orderField = ordered ? iter.field(FormationOrder.class, 1) : null;
            Field<FormationAssignment> assignmentField = assigned ? iter.field(FormationAssignment.class, 2) : null;
            for (int i = 0; i < iter.count(); i++) {
                long formationId = iter.entity(i);
                FormationView formation = formationField.getMutView(i);
                if (formation.forceTypeTagId() != landForceTag) {
                    continue;
                }
                if (ordered) {
                    FormationOrderView order = orderField.getMutView(i);
                    long targetId = order.targetId();
                    int kind = order.order();
                    world.obtainEntity(formationId).remove(FormationOrder.class);
                    if (assigned && assignmentField.<FormationAssignmentMutView>getMutView(i).targetId() == targetId) {
                        assignmentField.<FormationAssignmentMutView>getMutView(i).order(kind);
                        continue;
                    }
                    this.request(formationId, formation, targetId, kind);
                    continue;
                }
                FormationAssignmentMutView assignment = assignmentField.getMutView(i);
                if (assignment.arrivalDay() == WarUtils.PENDING) {
                    this.request(formationId, formation, assignment.targetId(), assignment.order());
                }
            }
        }
        if (this.requests.isEmpty()) {
            return;
        }
        this.routeSearch.prepare(world);
        long previousCountryId = 0;
        long previousFromId = 0;
        long previousTargetId = 0;
        long previousSlowest = 0;
        int previousKind = WarUtils.ORDER_HOLD;
        int previousDays = WarUtils.UNREACHABLE;
        long previousDestinationId = 0;
        for (int r = 0; r < this.requests.size(); r += ENTRY_SIZE) {
            long formationId = this.requests.get(r);
            long countryId = this.requests.get(r + 1);
            long fromId = this.requests.get(r + 2);
            long targetId = this.requests.get(r + 3);
            int kind = (int) this.requests.get(r + 4);
            FormationStrengthView strength = world.obtainEntityView(formationId).getView(FormationStrength.class);
            long slowest = this.slowestKey(strength) * 31L + Float.floatToRawIntBits(strength.strength());
            boolean guerrilla = kind == WarUtils.ORDER_GUERRILLA;
            if (countryId != previousCountryId || fromId != previousFromId || targetId != previousTargetId || slowest != previousSlowest || guerrilla != (previousKind == WarUtils.ORDER_GUERRILLA)) {
                previousDays = this.routeSearch.search(world, countryId, fromId, targetId, formationId, guerrilla);
                previousDestinationId = this.routeSearch.reachedId();
                previousCountryId = countryId;
                previousFromId = fromId;
                previousTargetId = targetId;
                previousSlowest = slowest;
                previousKind = kind;
            }
            if (previousDays >= WarUtils.UNREACHABLE) {
                world.obtainEntity(formationId).remove(FormationAssignment.class);
                continue;
            }
            FormationAssignmentMutView assignment = world.obtainEntityView(formationId).ensure(FormationAssignment.class);
            assignment.targetId(targetId);
            assignment.order(kind);
            assignment.arrivalDay(today + previousDays);
            assignment.destinationId(previousDestinationId);
        }
    }

    private void request(long formationId, FormationView formation, long targetId, int kind) {
        this.requests.add(formationId);
        this.requests.add(formation.countryId());
        this.requests.add(formation.provinceId());
        this.requests.add(targetId);
        this.requests.add(kind);
    }

    private long slowestKey(FormationStrengthView strength) {
        long key = 0;
        for (int t = 0; t < strength.speedsLength(); t++) {
            key = key * 31L + Float.floatToRawIntBits(strength.speeds(t));
        }
        return key;
    }
}
