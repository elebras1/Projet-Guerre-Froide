package com.populaire.projetguerrefroide.system.war;

import com.populaire.projetguerrefroide.component.Battle;
import com.populaire.projetguerrefroide.component.BattleMutView;
import io.github.elebras1.flecs.Field;
import io.github.elebras1.flecs.Iter;
import io.github.elebras1.flecs.World;

public class BattleResetSystem {

    public BattleResetSystem(World ecsWorld, long phaseId) {
        ecsWorld.system("BattleResetSystem")
            .kind(phaseId)
            .with(Battle.class)
            .iter(this::reset);
    }

    private void reset(Iter iter) {
        Field<Battle> battleField = iter.field(Battle.class, 0);
        for (int i = 0; i < iter.count(); i++) {
            BattleMutView battle = battleField.getMutView(i);
            battle.attackerFrontCount(0);
            battle.attackerBackCount(0);
            battle.defenderFrontCount(0);
            battle.defenderBackCount(0);
            battle.attackerReserve(0);
            battle.defenderReserve(0);
            battle.attackerStrength(0f);
            battle.defenderStrength(0f);
        }
    }
}
