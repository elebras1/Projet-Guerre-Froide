package com.populaire.projetguerrefroide.system.war;

import com.populaire.projetguerrefroide.component.Front;
import com.populaire.projetguerrefroide.component.FrontMutView;
import io.github.elebras1.flecs.Field;
import io.github.elebras1.flecs.Iter;
import io.github.elebras1.flecs.World;

import static com.populaire.projetguerrefroide.simulation.Constants.ADVANCE_PROGRESS_PER_DAY;
import static com.populaire.projetguerrefroide.simulation.Constants.BASE_COMBAT_WIDTH;

public class FrontAdvanceSystem {

    public FrontAdvanceSystem(World ecsWorld, long phaseId) {
        ecsWorld.system("FrontAdvanceSystem")
            .kind(phaseId)
            .with(Front.class)
            .iter(this::advance);
    }

    private void advance(Iter iter) {
        Field<Front> frontField = iter.field(Front.class, 0);
        for (int i = 0; i < iter.count(); i++) {
            FrontMutView front = frontField.getMutView(i);
            front.battleSide(WarUtils.NO_SIDE);
            front.battleCount(0);
            front.battleProvinceId(0L);
            if (front.attackerProvinces() == 0 || front.defenderProvinces() == 0) {
                continue;
            }
            float attackerAdvancing = front.attackerAdvancing();
            float defenderAdvancing = front.defenderAdvancing();
            if (attackerAdvancing > 0f) {
                front.attackerProgress(front.attackerProgress() + ADVANCE_PROGRESS_PER_DAY * attackerAdvancing / (attackerAdvancing + front.defenderStrength()));
            }
            if (defenderAdvancing > 0f) {
                front.defenderProgress(front.defenderProgress() + ADVANCE_PROGRESS_PER_DAY * defenderAdvancing / (defenderAdvancing + front.attackerStrength()));
            }
            if (front.attackerProgress() < 1f && front.defenderProgress() < 1f) {
                continue;
            }
            if (front.attackerProgress() >= front.defenderProgress()) {
                front.attackerProgress(front.attackerProgress() - 1f);
                front.battleSide(WarUtils.ATTACKER);
                front.battleCount(Math.max(1, front.attackerAdvancingUnits() / BASE_COMBAT_WIDTH));
            } else {
                front.defenderProgress(front.defenderProgress() - 1f);
                front.battleSide(WarUtils.DEFENDER);
                front.battleCount(Math.max(1, front.defenderAdvancingUnits() / BASE_COMBAT_WIDTH));
            }
        }
    }
}
