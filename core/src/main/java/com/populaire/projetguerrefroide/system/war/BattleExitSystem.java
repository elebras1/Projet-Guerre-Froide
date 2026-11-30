package com.populaire.projetguerrefroide.system.war;

import com.populaire.projetguerrefroide.component.Battle;
import com.populaire.projetguerrefroide.component.BattleView;
import com.populaire.projetguerrefroide.component.Formation;
import com.populaire.projetguerrefroide.component.FormationBattle;
import com.populaire.projetguerrefroide.component.FormationMutView;
import io.github.elebras1.flecs.Field;
import io.github.elebras1.flecs.Iter;
import io.github.elebras1.flecs.World;

public class BattleExitSystem {

    public BattleExitSystem(World ecsWorld, long phaseId) {
        ecsWorld.system("BattleExitSystem")
            .kind(phaseId)
            .with(Formation.class)
            .with(FormationBattle.class)
            .write(FormationBattle.class)
            .iter(this::exit);
    }

    private void exit(Iter iter) {
        World world = iter.stage();
        Field<Formation> formationField = iter.field(Formation.class, 0);
        for (int i = 0; i < iter.count(); i++) {
            long provinceId = formationField.<FormationMutView>getMutView(i).provinceId();
            BattleView battle = world.obtainEntityView(provinceId).getView(Battle.class);
            if (battle.winner() != WarUtils.NO_SIDE) {
                world.obtainEntity(iter.entity(i)).remove(FormationBattle.class);
            }
        }
    }
}
