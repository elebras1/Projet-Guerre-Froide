package com.populaire.projetguerrefroide.system.war;

import com.populaire.projetguerrefroide.component.FleetPatrol;
import com.populaire.projetguerrefroide.component.Formation;
import com.populaire.projetguerrefroide.component.FormationBattle;
import com.populaire.projetguerrefroide.component.FormationOrder;
import com.populaire.projetguerrefroide.component.FormationOrderMutView;
import com.populaire.projetguerrefroide.component.FormationStrength;
import com.populaire.projetguerrefroide.component.FormationStrengthMutView;
import com.populaire.projetguerrefroide.component.FormationView;
import com.populaire.projetguerrefroide.component.SeaZoneMember;
import com.populaire.projetguerrefroide.component.SeaZoneMemberView;
import com.populaire.projetguerrefroide.simulation.EcsConstants;
import com.populaire.projetguerrefroide.simulation.SeaSearch;
import com.populaire.projetguerrefroide.system.politics.PoliticsUtils;
import io.github.elebras1.flecs.Field;
import io.github.elebras1.flecs.Iter;
import io.github.elebras1.flecs.World;

import static com.populaire.projetguerrefroide.simulation.Constants.MILITARY_AI_DAYS;

public class FleetAiSystem {
    private final EcsConstants ecsConstants;
    private final SeaSearch seaSearch;

    public FleetAiSystem(World ecsWorld, EcsConstants ecsConstants, long phaseId) {
        this.ecsConstants = ecsConstants;
        this.seaSearch = new SeaSearch(ecsConstants);
        ecsWorld.system("FleetAiSystem")
            .kind(phaseId)
            .with(Formation.class)
            .with(FormationStrength.class)
            .with(FleetPatrol.class).optional()
            .without(FormationBattle.class)
            .write(FormationOrder.class)
            .iter(this::command);
    }

    private void command(Iter iter) {
        World world = iter.stage();
        if (PoliticsUtils.today(world, this.ecsConstants) % MILITARY_AI_DAYS != 0) {
            return;
        }
        long seaForceTag = this.ecsConstants.seaForceTag();
        boolean patrolling = iter.isSet(2);
        Field<Formation> formationField = iter.field(Formation.class, 0);
        Field<FormationStrength> strengthField = iter.field(FormationStrength.class, 1);
        for (int i = 0; i < iter.count(); i++) {
            FormationView formation = formationField.getMutView(i);
            if (formation.forceTypeTagId() != seaForceTag || strengthField.<FormationStrengthMutView>getMutView(i).units() == 0) {
                continue;
            }
            long countryId = formation.countryId();
            long baseId = formation.baseId();
            if (WarUtils.player(world, this.ecsConstants, countryId) || WarUtils.atWar(world, this.ecsConstants, countryId) == patrolling) {
                continue;
            }
            if (patrolling) {
                this.order(world, iter.entity(i), baseId, WarUtils.ORDER_HOLD);
            } else if (this.seaSearch.harbour(world, countryId, baseId) && this.seaSearch.nearestZone(world, countryId, baseId) != SeaSearch.UNREACHABLE) {
                long stationId = this.seaSearch.reachedId();
                this.order(world, iter.entity(i), world.obtainEntityView(stationId).<SeaZoneMemberView>getView(SeaZoneMember.class).zoneId(), WarUtils.ORDER_PATROL);
            }
        }
    }

    private void order(World world, long formationId, long targetId, int kind) {
        FormationOrderMutView order = world.obtainEntityView(formationId).ensure(FormationOrder.class);
        order.targetId(targetId);
        order.order(kind);
    }
}
