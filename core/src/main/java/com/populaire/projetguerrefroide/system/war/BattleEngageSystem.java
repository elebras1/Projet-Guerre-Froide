package com.populaire.projetguerrefroide.system.war;

import com.populaire.projetguerrefroide.component.Battle;
import com.populaire.projetguerrefroide.component.BattleMutView;
import com.populaire.projetguerrefroide.component.Formation;
import com.populaire.projetguerrefroide.component.FormationAssignment;
import com.populaire.projetguerrefroide.component.FormationAssignmentMutView;
import com.populaire.projetguerrefroide.component.FormationBattle;
import com.populaire.projetguerrefroide.component.FormationBattleMutView;
import com.populaire.projetguerrefroide.component.FormationMutView;
import com.populaire.projetguerrefroide.component.FormationStrength;
import com.populaire.projetguerrefroide.component.FormationStrengthMutView;
import com.populaire.projetguerrefroide.component.Front;
import com.populaire.projetguerrefroide.component.FrontMutView;
import com.populaire.projetguerrefroide.component.WarLedger;
import com.populaire.projetguerrefroide.component.WarLedgerMutView;
import com.populaire.projetguerrefroide.simulation.EcsConstants;
import com.populaire.projetguerrefroide.system.politics.PoliticsUtils;
import io.github.elebras1.flecs.EntityView;
import io.github.elebras1.flecs.Field;
import io.github.elebras1.flecs.Iter;
import io.github.elebras1.flecs.World;

import static com.populaire.projetguerrefroide.simulation.Constants.BASE_COMBAT_WIDTH;

public class BattleEngageSystem {
    private final EcsConstants ecsConstants;

    public BattleEngageSystem(World ecsWorld, EcsConstants ecsConstants, long phaseId) {
        this.ecsConstants = ecsConstants;
        ecsWorld.system("BattleEngageSystem")
            .kind(phaseId)
            .with(Formation.class)
            .with(FormationStrength.class)
            .with(FormationAssignment.class).optional()
            .without(FormationBattle.class)
            .without(ecsConstants.formationRouted())
            .read(Battle.class)
            .write(FormationBattle.class)
            .iter(this::engage);
    }

    private void engage(Iter iter) {
        World world = iter.stage();
        if (world.count(Battle.class) == 0) {
            return;
        }
        int today = PoliticsUtils.today(world, this.ecsConstants);
        long landForceTag = this.ecsConstants.landForceTag();
        long onFront = this.ecsConstants.onFront();
        boolean assigned = iter.isSet(2);
        Field<Formation> formationField = iter.field(Formation.class, 0);
        Field<FormationStrength> strengthField = iter.field(FormationStrength.class, 1);
        Field<FormationAssignment> assignmentField = assigned ? iter.field(FormationAssignment.class, 2) : null;
        for (int i = 0; i < iter.count(); i++) {
            FormationMutView formation = formationField.getMutView(i);
            int units = strengthField.<FormationStrengthMutView>getMutView(i).units();
            if (formation.forceTypeTagId() != landForceTag || units == 0) {
                continue;
            }
            long formationId = iter.entity(i);
            long provinceId = formation.provinceId();
            if (assigned) {
                FormationAssignmentMutView assignment = assignmentField.getMutView(i);
                long targetId = assignment.targetId();
                if (world.obtainEntityView(targetId).has(Front.class)) {
                    if (WarUtils.arrived(assignment, provinceId, today)) {
                        this.join(world, formationId, formation, targetId, units, assignment.order() == WarUtils.ORDER_ADVANCE);
                    }
                    continue;
                }
                if (!WarUtils.arrived(assignment, provinceId, today)) {
                    continue;
                }
            }
            for (int k = 0; ; k++) {
                long frontId = world.obtainEntityView(provinceId).target(onFront, k);
                if (frontId == 0 || this.join(world, formationId, formation, frontId, units, false)) {
                    break;
                }
            }
        }
    }

    private boolean join(World world, long formationId, FormationMutView formation, long frontId, int units, boolean advancing) {
        FrontMutView front = world.obtainEntityView(frontId).getMutView(Front.class);
        long firstBattleProvinceId = front.battleProvinceId();
        int battleSide = front.battleSide();
        if (firstBattleProvinceId == 0 || battleSide == WarUtils.NO_SIDE) {
            return false;
        }
        long countryId = formation.countryId();
        int side = WarUtils.side(world, this.ecsConstants, countryId, front.warId());
        boolean attacker = side == battleSide;
        if (attacker ? !advancing : side != WarUtils.opposite(battleSide)) {
            return false;
        }
        long battleProvinceId = 0L;
        for (long provinceId = firstBattleProvinceId; provinceId != 0; ) {
            BattleMutView battle = world.obtainEntityView(provinceId).getMutView(Battle.class);
            if (!attacker && formation.provinceId() == provinceId) {
                battleProvinceId = provinceId;
                break;
            }
            if (battleProvinceId == 0 && (attacker ? battle.engagedAttackerUnits() : battle.engagedDefenderUnits()) < BASE_COMBAT_WIDTH) {
                battleProvinceId = provinceId;
                if (attacker) {
                    break;
                }
            }
            provinceId = battle.nextBattleProvinceId();
        }
        if (battleProvinceId == 0) {
            return false;
        }
        BattleMutView battle = world.obtainEntityView(battleProvinceId).getMutView(Battle.class);
        if (attacker) {
            battle.engagedAttackerUnits(battle.engagedAttackerUnits() + units);
            if (battle.attackerId() == 0) {
                battle.attackerId(countryId);
            }
        } else {
            battle.engagedDefenderUnits(battle.engagedDefenderUnits() + units);
        }
        EntityView entity = world.obtainEntityView(formationId);
        entity.<FormationBattleMutView>ensure(FormationBattle.class).attacker(attacker);
        if (entity.has(FormationAssignment.class)) {
            entity.<FormationAssignmentMutView>getMutView(FormationAssignment.class).destinationId(battleProvinceId);
        }
        formation.provinceId(battleProvinceId);
        if (WarUtils.player(world, this.ecsConstants, countryId)) {
            WarLedgerMutView ledger = world.obtainEntityView(this.ecsConstants.warLedger()).getMutView(WarLedger.class);
            if (ledger.lastBattleProvinceId() != battleProvinceId) {
                ledger.playerBattles(ledger.playerBattles() + 1);
                ledger.lastBattleProvinceId(battleProvinceId);
            }
        }
        return true;
    }
}
