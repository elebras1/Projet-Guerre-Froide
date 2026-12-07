package com.populaire.projetguerrefroide.system.war;

import com.github.tommyettinger.ds.LongList;
import com.populaire.projetguerrefroide.component.Battle;
import com.populaire.projetguerrefroide.component.BattleMutView;
import com.populaire.projetguerrefroide.component.BattleView;
import com.populaire.projetguerrefroide.component.Formation;
import com.populaire.projetguerrefroide.component.FormationAssignment;
import com.populaire.projetguerrefroide.component.FormationAssignmentMutView;
import com.populaire.projetguerrefroide.component.FormationBattle;
import com.populaire.projetguerrefroide.component.FormationBattleMutView;
import com.populaire.projetguerrefroide.component.FormationMutView;
import com.populaire.projetguerrefroide.component.FormationStrength;
import com.populaire.projetguerrefroide.component.FormationStrengthMutView;
import com.populaire.projetguerrefroide.component.Province;
import com.populaire.projetguerrefroide.component.ProvinceMilitary;
import com.populaire.projetguerrefroide.component.ProvinceMilitaryView;
import com.populaire.projetguerrefroide.component.ProvinceView;
import com.populaire.projetguerrefroide.component.RegionGuerrilla;
import com.populaire.projetguerrefroide.component.RegionGuerrillaView;
import com.populaire.projetguerrefroide.component.WarLedger;
import com.populaire.projetguerrefroide.component.WarLedgerMutView;
import com.populaire.projetguerrefroide.simulation.EcsConstants;
import com.populaire.projetguerrefroide.system.politics.PoliticsUtils;
import io.github.elebras1.flecs.EntityView;
import io.github.elebras1.flecs.Field;
import io.github.elebras1.flecs.Iter;
import io.github.elebras1.flecs.World;

public class FormationGuerrillaBattleSystem {
    private static final int ENTRY_SIZE = 3;
    private final EcsConstants ecsConstants;
    private final LongList attackers = new LongList();
    private final LongList defenders = new LongList();
    private final LongList opened = new LongList();

    public FormationGuerrillaBattleSystem(World ecsWorld, EcsConstants ecsConstants, long phaseId) {
        this.ecsConstants = ecsConstants;
        ecsWorld.system("FormationGuerrillaBattleSystem")
            .kind(phaseId)
            .with(Formation.class)
            .with(FormationStrength.class)
            .with(FormationAssignment.class)
            .without(FormationBattle.class)
            .without(ecsConstants.formationRouted())
            .write(Battle.class)
            .write(FormationBattle.class)
            .run(this::engage);
    }

    private void engage(Iter iter) {
        World world = iter.stage();
        int today = PoliticsUtils.today(world, this.ecsConstants);
        long landForceTag = this.ecsConstants.landForceTag();
        this.attackers.clear();
        this.defenders.clear();
        this.opened.clear();
        while (iter.next()) {
            Field<Formation> formationField = iter.field(Formation.class, 0);
            Field<FormationStrength> strengthField = iter.field(FormationStrength.class, 1);
            Field<FormationAssignment> assignmentField = iter.field(FormationAssignment.class, 2);
            for (int i = 0; i < iter.count(); i++) {
                FormationMutView formation = formationField.getMutView(i);
                if (formation.forceTypeTagId() != landForceTag || strengthField.<FormationStrengthMutView>getMutView(i).units() == 0) {
                    continue;
                }
                FormationAssignmentMutView assignment = assignmentField.getMutView(i);
                long provinceId = formation.provinceId();
                if (!WarUtils.arrived(assignment, provinceId, today)) {
                    continue;
                }
                int order = assignment.order();
                long targetId = assignment.targetId();
                if (order == WarUtils.ORDER_ADVANCE && world.obtainEntityView(targetId).has(RegionGuerrilla.class)) {
                    this.attackers.add(iter.entity(i));
                    this.attackers.add(formation.countryId());
                    this.attackers.add(targetId);
                } else if (order == WarUtils.ORDER_GUERRILLA) {
                    this.defenders.add(iter.entity(i));
                    this.defenders.add(formation.countryId());
                    this.defenders.add(provinceId);
                }
            }
        }
        for (int a = 0; a < this.attackers.size(); a += ENTRY_SIZE) {
            this.attack(world, this.attackers.get(a), this.attackers.get(a + 1), this.attackers.get(a + 2), today);
        }
        for (int d = 0; d < this.defenders.size(); d += ENTRY_SIZE) {
            this.defend(world, this.defenders.get(d), this.defenders.get(d + 1), this.defenders.get(d + 2));
        }
    }

    private void attack(World world, long formationId, long countryId, long regionId, int today) {
        long provinceId = world.obtainEntityView(regionId).<RegionGuerrillaView>getView(RegionGuerrilla.class).provinceId();
        if (provinceId == 0) {
            return;
        }
        long controllerId = world.obtainEntityView(provinceId).<ProvinceView>getView(Province.class).controllerId();
        long warId = WarUtils.warBetween(world, this.ecsConstants, countryId, controllerId);
        if (warId == 0) {
            return;
        }
        int index = this.opened.indexOf(provinceId);
        if (index < 0) {
            EntityView province = world.obtainEntityView(provinceId);
            if (province.has(Battle.class)) {
                BattleView battle = province.getView(Battle.class);
                if (!battle.guerrilla() || !WarUtils.atWar(world, this.ecsConstants, countryId, battle.defenderId())) {
                    return;
                }
            } else {
                this.open(world, provinceId, warId, countryId, controllerId, today);
            }
        } else if (!WarUtils.atWar(world, this.ecsConstants, countryId, this.opened.get(index + 2))) {
            return;
        }
        this.join(world, formationId, provinceId, true);
    }

    private void defend(World world, long formationId, long countryId, long provinceId) {
        int index = this.opened.indexOf(provinceId);
        long attackerId;
        if (index >= 0) {
            attackerId = this.opened.get(index + 1);
        } else {
            EntityView province = world.obtainEntityView(provinceId);
            if (!province.has(Battle.class)) {
                return;
            }
            BattleView battle = province.getView(Battle.class);
            if (!battle.guerrilla()) {
                return;
            }
            attackerId = battle.attackerId();
        }
        if (WarUtils.atWar(world, this.ecsConstants, countryId, attackerId)) {
            this.join(world, formationId, provinceId, false);
        }
    }

    private void open(World world, long provinceId, long warId, long attackerId, long defenderId, int today) {
        long seed = WarUtils.seed(world, this.ecsConstants);
        EntityView province = world.obtainEntityView(provinceId);
        long provinceKey = province.<ProvinceMilitaryView>getView(ProvinceMilitary.class).randomKey();
        boolean warAttackerAttacks = WarUtils.side(world, this.ecsConstants, attackerId, warId) == WarUtils.ATTACKER;
        BattleMutView battle = world.obtainEntityView(provinceId).ensure(Battle.class);
        battle.warId(warId);
        battle.attackerId(attackerId);
        battle.defenderId(defenderId);
        battle.warAttackerAttacks(warAttackerAttacks);
        battle.startDay(today);
        battle.attackerDice(WarUtils.dice(seed, provinceKey, 0, today));
        battle.defenderDice(WarUtils.dice(seed, provinceKey, 1, today));
        battle.nextBattleProvinceId(0L);
        battle.guerrilla(true);
        battle.engagedAttackerUnits(0);
        battle.engagedDefenderUnits(0);
        this.opened.add(provinceId);
        this.opened.add(attackerId);
        this.opened.add(defenderId);
        if (WarUtils.player(world, this.ecsConstants, attackerId) || WarUtils.player(world, this.ecsConstants, defenderId)) {
            WarLedgerMutView ledger = world.obtainEntityView(this.ecsConstants.warLedger()).getMutView(WarLedger.class);
            ledger.playerBattles(ledger.playerBattles() + 1);
            ledger.lastBattleProvinceId(provinceId);
        }
    }

    private void join(World world, long formationId, long provinceId, boolean attacker) {
        EntityView formation = world.obtainEntityView(formationId);
        formation.<FormationBattleMutView>ensure(FormationBattle.class).attacker(attacker);
        formation = world.obtainEntityView(formationId);
        formation.<FormationAssignmentMutView>getMutView(FormationAssignment.class).destinationId(provinceId);
        formation = world.obtainEntityView(formationId);
        formation.<FormationMutView>getMutView(Formation.class).provinceId(provinceId);
    }
}
