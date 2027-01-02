package com.populaire.projetguerrefroide.system.war;

import com.populaire.projetguerrefroide.component.AirWing;
import com.populaire.projetguerrefroide.component.Battle;
import com.populaire.projetguerrefroide.component.BattleMutView;
import com.populaire.projetguerrefroide.component.Formation;
import com.populaire.projetguerrefroide.component.FormationBattle;
import com.populaire.projetguerrefroide.component.FormationBattleView;
import com.populaire.projetguerrefroide.component.FormationView;
import com.populaire.projetguerrefroide.component.Unit;
import com.populaire.projetguerrefroide.component.UnitInstance;
import com.populaire.projetguerrefroide.component.UnitInstanceView;
import com.populaire.projetguerrefroide.component.UnitView;
import com.populaire.projetguerrefroide.simulation.EcsConstants;
import io.github.elebras1.flecs.EntityView;
import io.github.elebras1.flecs.Field;
import io.github.elebras1.flecs.Iter;
import io.github.elebras1.flecs.World;

import static com.populaire.projetguerrefroide.simulation.Constants.BASE_COMBAT_WIDTH;

public class BattleLineSystem {
    private final EcsConstants ecsConstants;

    public BattleLineSystem(World ecsWorld, EcsConstants ecsConstants, long phaseId) {
        this.ecsConstants = ecsConstants;
        ecsWorld.system("BattleLineSystem")
            .kind(phaseId)
            .with(UnitInstance.class)
            .without(AirWing.class)
            .read(Battle.class)
            .read(FormationBattle.class)
            .iter(this::line);
    }

    private void line(Iter iter) {
        World world = iter.stage();
        if (world.count(Battle.class) == 0) {
            return;
        }
        long seaForceTag = this.ecsConstants.seaForceTag();
        long carrierShipTag = this.ecsConstants.carrierShipTag();
        long formationId = 0;
        boolean fighting = false;
        boolean attacker = false;
        long provinceId = 0;
        Field<UnitInstance> unitField = iter.field(UnitInstance.class, 0);
        for (int i = 0; i < iter.count(); i++) {
            UnitInstanceView unit = unitField.getMutView(i);
            if (unit.formationId() != formationId) {
                formationId = unit.formationId();
                EntityView formation = world.obtainEntityView(formationId);
                fighting = formation.has(FormationBattle.class);
                if (fighting) {
                    attacker = formation.<FormationBattleView>getView(FormationBattle.class).attacker();
                    provinceId = formation.<FormationView>getView(Formation.class).provinceId();
                }
            }
            if (!fighting) {
                continue;
            }
            UnitView type = world.obtainEntityView(unit.typeId()).getView(Unit.class);
            if (!WarUtils.eligible(unit, type)) {
                continue;
            }
            long role = type.typeTagId();
            boolean front = role == this.ecsConstants.infantryTag() || role == this.ecsConstants.assaultTag() || role == this.ecsConstants.specialTag()
                || (type.forceTypeTagId() == seaForceTag && role != carrierShipTag);
            if (front || role == this.ecsConstants.supportTag() || role == carrierShipTag) {
                this.place(world.obtainEntityView(provinceId).getMutView(Battle.class), attacker, front, iter.entity(i), unit.strength());
            }
        }
    }

    private void place(BattleMutView battle, boolean attacker, boolean front, long unitId, float strength) {
        if (attacker) {
            battle.attackerStrength(battle.attackerStrength() + strength);
            if (front && battle.attackerFrontCount() < BASE_COMBAT_WIDTH) {
                battle.attackerFront(battle.attackerFrontCount(), unitId);
                battle.attackerFrontCount(battle.attackerFrontCount() + 1);
            } else if (!front && battle.attackerBackCount() < BASE_COMBAT_WIDTH) {
                battle.attackerBack(battle.attackerBackCount(), unitId);
                battle.attackerBackCount(battle.attackerBackCount() + 1);
            } else {
                battle.attackerReserve(battle.attackerReserve() + 1);
            }
            return;
        }
        battle.defenderStrength(battle.defenderStrength() + strength);
        if (front && battle.defenderFrontCount() < BASE_COMBAT_WIDTH) {
            battle.defenderFront(battle.defenderFrontCount(), unitId);
            battle.defenderFrontCount(battle.defenderFrontCount() + 1);
        } else if (!front && battle.defenderBackCount() < BASE_COMBAT_WIDTH) {
            battle.defenderBack(battle.defenderBackCount(), unitId);
            battle.defenderBackCount(battle.defenderBackCount() + 1);
        } else {
            battle.defenderReserve(battle.defenderReserve() + 1);
        }
    }
}
