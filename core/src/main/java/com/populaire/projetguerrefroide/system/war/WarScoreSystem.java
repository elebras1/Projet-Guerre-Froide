package com.populaire.projetguerrefroide.system.war;

import com.populaire.projetguerrefroide.component.War;
import com.populaire.projetguerrefroide.component.WarMutView;
import io.github.elebras1.flecs.Field;
import io.github.elebras1.flecs.Iter;
import io.github.elebras1.flecs.World;

import static com.populaire.projetguerrefroide.simulation.Constants.MAX_BATTLE_SCORE;
import static com.populaire.projetguerrefroide.simulation.Constants.MAX_WAR_SCORE;
import static com.populaire.projetguerrefroide.simulation.Constants.PROTECTORATE_PEACE_COST;
import static com.populaire.projetguerrefroide.simulation.Constants.PROVINCE_PEACE_COST;

public class WarScoreSystem {

    public WarScoreSystem(World ecsWorld, long phaseId) {
        ecsWorld.system("WarScoreSystem")
            .kind(phaseId)
            .with(War.class)
            .iter(this::score);
    }

    private void score(Iter iter) {
        Field<War> warField = iter.field(War.class, 0);
        for (int i = 0; i < iter.count(); i++) {
            WarMutView war = warField.getMutView(i);
            float occupation = 0f;
            if (war.defenderValue() > 0f) {
                occupation += MAX_WAR_SCORE * war.defenderOccupied() / war.defenderValue();
            }
            if (war.attackerValue() > 0f) {
                occupation -= MAX_WAR_SCORE * war.attackerOccupied() / war.attackerValue();
            }
            float battles = WarUtils.civilWar(war) ? 0f : Math.clamp(war.attackerBattleScore() - war.defenderBattleScore(), -MAX_BATTLE_SCORE, MAX_BATTLE_SCORE);
            war.score(Math.clamp(occupation + battles, -MAX_WAR_SCORE, MAX_WAR_SCORE));
            war.cost(switch (WarUtils.goal(war.goalType())) {
                case STATUS_QUO, ARMISTICE -> 0f;
                case PROTECTORATE -> PROTECTORATE_PEACE_COST;
                case CIVIL_WAR -> MAX_WAR_SCORE;
                case LIBERATE -> cost(war.goalValue(), war.defenderValue() + war.dependentsValue());
                case CEDE_CORES -> cost(war.goalValue(), war.defenderValue());
            });
            war.attackerValue(0f);
            war.attackerOccupied(0f);
            war.defenderValue(0f);
            war.defenderOccupied(0f);
            war.goalValue(0f);
            war.dependentsValue(0f);
        }
    }

    private static float cost(float ceded, float total) {
        if (total <= 0f) {
            return MAX_WAR_SCORE;
        }
        return Math.min(PROVINCE_PEACE_COST * ceded / total, MAX_WAR_SCORE);
    }
}
