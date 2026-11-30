package com.populaire.projetguerrefroide.system.war;

import com.github.tommyettinger.ds.LongList;
import com.populaire.projetguerrefroide.component.Formation;
import com.populaire.projetguerrefroide.component.FormationAssignment;
import com.populaire.projetguerrefroide.component.FormationAssignmentMutView;
import com.populaire.projetguerrefroide.component.FormationBattle;
import com.populaire.projetguerrefroide.component.FormationMutView;
import com.populaire.projetguerrefroide.component.FormationStrength;
import com.populaire.projetguerrefroide.component.FormationStrengthMutView;
import com.populaire.projetguerrefroide.component.Province;
import com.populaire.projetguerrefroide.component.ProvinceView;
import com.populaire.projetguerrefroide.component.Routes;
import com.populaire.projetguerrefroide.component.RoutesView;
import com.populaire.projetguerrefroide.simulation.EcsConstants;
import com.populaire.projetguerrefroide.system.politics.PoliticsUtils;
import io.github.elebras1.flecs.Field;
import io.github.elebras1.flecs.Iter;
import io.github.elebras1.flecs.World;

public class FormationDisplacementSystem {
    private final EcsConstants ecsConstants;
    private final LongList queue = new LongList();
    private int[] stamps = new int[0];
    private int stamp;

    public FormationDisplacementSystem(World ecsWorld, EcsConstants ecsConstants, long phaseId) {
        this.ecsConstants = ecsConstants;
        ecsWorld.system("FormationDisplacementSystem")
            .kind(phaseId)
            .with(Formation.class)
            .with(FormationStrength.class)
            .with(FormationAssignment.class).optional()
            .without(FormationBattle.class)
            .without(ecsConstants.formationRouted())
            .write(ecsConstants.formationRouted())
            .iter(this::displace);
    }

    private void displace(Iter iter) {
        World world = iter.stage();
        int today = PoliticsUtils.today(world, this.ecsConstants);
        long rebels = this.ecsConstants.rebels();
        long landForceTag = this.ecsConstants.landForceTag();
        boolean assigned = iter.isSet(2);
        Field<Formation> formationField = iter.field(Formation.class, 0);
        Field<FormationStrength> strengthField = iter.field(FormationStrength.class, 1);
        Field<FormationAssignment> assignmentField = assigned ? iter.field(FormationAssignment.class, 2) : null;
        for (int i = 0; i < iter.count(); i++) {
            FormationMutView formation = formationField.getMutView(i);
            if (formation.forceTypeTagId() != landForceTag || strengthField.<FormationStrengthMutView>getMutView(i).units() == 0) {
                continue;
            }
            long countryId = formation.countryId();
            long provinceId = formation.provinceId();
            long controllerId = world.obtainEntityView(provinceId).<ProvinceView>getView(Province.class).controllerId();
            if (controllerId == 0 || controllerId == rebels || controllerId == countryId || !WarUtils.atWar(world, this.ecsConstants, countryId, controllerId)) {
                continue;
            }
            long refugeId = this.refuge(world, countryId, provinceId);
            if (refugeId == 0) {
                world.obtainEntity(iter.entity(i)).add(this.ecsConstants.formationRouted());
                continue;
            }
            formation.provinceId(refugeId);
            if (assigned) {
                FormationAssignmentMutView assignment = assignmentField.getMutView(i);
                if (WarUtils.arrived(assignment, provinceId, today) && world.obtainEntityView(refugeId).has(this.ecsConstants.onFront(), assignment.targetId())) {
                    assignment.destinationId(refugeId);
                } else {
                    assignment.arrivalDay(WarUtils.PENDING);
                    assignment.destinationId(0L);
                }
            }
        }
    }

    private long refuge(World world, long countryId, long fromId) {
        int provinceCount = world.count(Routes.class);
        if (this.stamps.length != provinceCount) {
            this.stamps = new int[provinceCount];
        }
        this.stamp++;
        this.queue.clear();
        this.queue.add(fromId);
        this.stamps[world.obtainEntityView(fromId).<RoutesView>getView(Routes.class).index()] = this.stamp;
        for (int head = 0; head < this.queue.size(); head++) {
            long provinceId = this.queue.get(head);
            ProvinceView province = world.obtainEntityView(provinceId).getView(Province.class);
            if (head > 0 && (WarUtils.access(world, this.ecsConstants, countryId, province.controllerId(), province.ownerId()) & WarUtils.SAFE) != 0) {
                return provinceId;
            }
            RoutesView routes = world.obtainEntityView(provinceId).getView(Routes.class);
            for (int k = 0; k < routes.count(); k++) {
                int next = routes.provinceIndexes(k);
                if (routes.throughIds(k) == 0 && this.stamps[next] != this.stamp) {
                    this.stamps[next] = this.stamp;
                    this.queue.add(routes.provinceIds(k));
                }
            }
        }
        return 0L;
    }
}
