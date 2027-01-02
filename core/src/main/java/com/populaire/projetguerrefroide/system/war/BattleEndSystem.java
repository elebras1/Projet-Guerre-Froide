package com.populaire.projetguerrefroide.system.war;

import com.populaire.projetguerrefroide.component.Battle;
import com.populaire.projetguerrefroide.component.BattleView;
import com.populaire.projetguerrefroide.component.Province;
import com.populaire.projetguerrefroide.component.ProvinceCapture;
import com.populaire.projetguerrefroide.component.ProvinceCaptureMutView;
import com.populaire.projetguerrefroide.component.War;
import com.populaire.projetguerrefroide.component.WarLedger;
import com.populaire.projetguerrefroide.component.WarLedgerMutView;
import com.populaire.projetguerrefroide.component.WarMutView;
import com.populaire.projetguerrefroide.simulation.EcsConstants;
import io.github.elebras1.flecs.Field;
import io.github.elebras1.flecs.Iter;
import io.github.elebras1.flecs.World;

import static com.populaire.projetguerrefroide.simulation.Constants.BATTLE_SCORE_FACTOR;
import static com.populaire.projetguerrefroide.simulation.Constants.CAPTURE_SHARE;

public class BattleEndSystem {
    private final EcsConstants ecsConstants;

    public BattleEndSystem(World ecsWorld, EcsConstants ecsConstants, long phaseId) {
        this.ecsConstants = ecsConstants;
        ecsWorld.system("BattleEndSystem")
            .kind(phaseId)
            .with(Battle.class)
            .write(Battle.class)
            .write(ProvinceCapture.class)
            .iter(this::end);
    }

    private void end(Iter iter) {
        World world = iter.stage();
        Field<Battle> battleField = iter.field(Battle.class, 0);
        for (int i = 0; i < iter.count(); i++) {
            BattleView battle = battleField.getMutView(i);
            int winner = battle.winner();
            if (winner == WarUtils.NO_SIDE) {
                continue;
            }
            long provinceId = iter.entity(i);
            world.obtainEntity(provinceId).remove(Battle.class);
            if (winner == WarUtils.CANCELLED) {
                continue;
            }
            boolean attackerWon = winner == WarUtils.ATTACKER;
            float score = BATTLE_SCORE_FACTOR * Math.max(0f, attackerWon ? battle.defenderLosses() - battle.attackerLosses() : battle.attackerLosses() - battle.defenderLosses());
            WarMutView war = world.obtainEntityView(battle.warId()).getMutView(War.class);
            if (attackerWon == battle.warAttackerAttacks()) {
                war.attackerBattleScore(war.attackerBattleScore() + score);
            } else {
                war.defenderBattleScore(war.defenderBattleScore() + score);
            }
            war.battles(war.battles() + 1);
            if (world.obtainEntityView(provinceId).has(Province.class) && (attackerWon || !battle.guerrilla())) {
                float loserLosses = attackerWon ? battle.defenderLosses() : battle.attackerLosses();
                float losses = battle.attackerLosses() + battle.defenderLosses();
                ProvinceCaptureMutView capture = world.obtainEntityView(provinceId).ensure(ProvinceCapture.class);
                capture.warId(battle.warId());
                capture.side(attackerWon == battle.warAttackerAttacks() ? WarUtils.ATTACKER : WarUtils.DEFENDER);
                capture.countryId(attackerWon ? battle.attackerId() : battle.defenderId());
                capture.share(losses > 0f ? CAPTURE_SHARE * loserLosses / losses : CAPTURE_SHARE);
            }
            boolean attackerPlayer = WarUtils.player(world, this.ecsConstants, battle.attackerId());
            if (attackerPlayer || WarUtils.player(world, this.ecsConstants, battle.defenderId())) {
                WarLedgerMutView ledger = world.obtainEntityView(this.ecsConstants.warLedger()).getMutView(WarLedger.class);
                ledger.playerBattleResults(ledger.playerBattleResults() + 1);
                ledger.lastResultProvinceId(provinceId);
                ledger.lastResultWon(attackerPlayer == attackerWon);
            }
        }
    }
}
