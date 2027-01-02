package com.populaire.projetguerrefroide.system.war;

import com.populaire.projetguerrefroide.component.Battle;
import com.populaire.projetguerrefroide.component.BattleView;
import com.populaire.projetguerrefroide.component.FleetPatrol;
import com.populaire.projetguerrefroide.component.FleetPatrolMutView;
import com.populaire.projetguerrefroide.component.Formation;
import com.populaire.projetguerrefroide.component.FormationAssignment;
import com.populaire.projetguerrefroide.component.FormationAssignmentMutView;
import com.populaire.projetguerrefroide.component.FormationBattle;
import com.populaire.projetguerrefroide.component.FormationBattleMutView;
import com.populaire.projetguerrefroide.component.FormationMutView;
import com.populaire.projetguerrefroide.component.FormationStrength;
import com.populaire.projetguerrefroide.component.FormationStrengthMutView;
import com.populaire.projetguerrefroide.simulation.EcsConstants;
import com.populaire.projetguerrefroide.system.politics.PoliticsUtils;
import io.github.elebras1.flecs.Field;
import io.github.elebras1.flecs.Iter;
import io.github.elebras1.flecs.World;

public class BattleExitSystem {

    private final EcsConstants ecsConstants;

    public BattleExitSystem(World ecsWorld, EcsConstants ecsConstants, long phaseId) {
        this.ecsConstants = ecsConstants;
        ecsWorld.system("BattleExitSystem")
            .kind(phaseId)
            .with(Formation.class)
            .with(FormationBattle.class)
            .with(FormationStrength.class)
            .with(FormationAssignment.class).optional()
            .with(FleetPatrol.class).optional()
            .write(FormationBattle.class)
            .iter(this::exit);
    }

    private void exit(Iter iter) {
        World world = iter.stage();
        int today = PoliticsUtils.today(world, this.ecsConstants);
        boolean fleet = iter.isSet(4);
        Field<Formation> formationField = iter.field(Formation.class, 0);
        Field<FormationBattle> formationBattleField = iter.field(FormationBattle.class, 1);
        for (int i = 0; i < iter.count(); i++) {
            long provinceId = formationField.<FormationMutView>getMutView(i).provinceId();
            BattleView battle = world.obtainEntityView(provinceId).getView(Battle.class);
            int winner = battle.winner();
            if (winner == WarUtils.NO_SIDE) {
                continue;
            }
            int side = formationBattleField.<FormationBattleMutView>getMutView(i).attacker() ? WarUtils.ATTACKER : WarUtils.DEFENDER;
            if (fleet && winner == WarUtils.opposite(side)) {
                float distance = iter.field(FleetPatrol.class, 4).<FleetPatrolMutView>getMutView(i).distance();
                float speed = iter.field(FormationStrength.class, 2).<FormationStrengthMutView>getMutView(i).speeds(0);
                FormationAssignmentMutView assignment = iter.field(FormationAssignment.class, 3).getMutView(i);
                assignment.destinationId(formationField.<FormationMutView>getMutView(i).baseId());
                assignment.arrivalDay(today + WarUtils.sailingDays(distance, speed));
            }
            world.obtainEntity(iter.entity(i)).remove(FormationBattle.class);
        }
    }
}
