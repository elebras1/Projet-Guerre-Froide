package com.populaire.projetguerrefroide.system.war;

import com.github.tommyettinger.ds.FloatList;
import com.github.tommyettinger.ds.LongList;
import com.populaire.projetguerrefroide.component.Battle;
import com.populaire.projetguerrefroide.component.BattleMutView;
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
import com.populaire.projetguerrefroide.component.ProvinceMilitary;
import com.populaire.projetguerrefroide.component.ProvinceMilitaryView;
import com.populaire.projetguerrefroide.component.SeaRoutes;
import com.populaire.projetguerrefroide.component.SeaRoutesView;
import com.populaire.projetguerrefroide.component.SeaZone;
import com.populaire.projetguerrefroide.component.SeaZoneView;
import com.populaire.projetguerrefroide.component.WarLedger;
import com.populaire.projetguerrefroide.component.WarLedgerMutView;
import com.populaire.projetguerrefroide.simulation.EcsConstants;
import com.populaire.projetguerrefroide.system.politics.PoliticsUtils;
import io.github.elebras1.flecs.Field;
import io.github.elebras1.flecs.Iter;
import io.github.elebras1.flecs.World;

import static com.populaire.projetguerrefroide.simulation.Constants.SUBMARINE_SURPRISE_CHANCE;

public class SeaBattleEngageSystem {
    private static final int FLEET_ENTRY_SIZE = 6;
    private static final int RATE_ENTRY_SIZE = 3;
    private static final int BATTLE_ENTRY_SIZE = 4;
    private static final long PAIR_KEY_FACTOR = 65_537L;
    private final EcsConstants ecsConstants;
    private final LongList fleets = new LongList();
    private final FloatList rates = new FloatList();
    private final LongList battles = new LongList();

    public SeaBattleEngageSystem(World ecsWorld, EcsConstants ecsConstants, long phaseId) {
        this.ecsConstants = ecsConstants;
        ecsWorld.system("SeaBattleEngageSystem")
            .kind(phaseId)
            .with(Formation.class)
            .with(FormationStrength.class)
            .with(FormationAssignment.class)
            .with(FleetPatrol.class)
            .with(FormationBattle.class).optional()
            .write(Battle.class)
            .write(FormationBattle.class)
            .run(this::engage);
    }

    private void engage(Iter iter) {
        World world = iter.stage();
        int today = PoliticsUtils.today(world, this.ecsConstants);
        this.fleets.clear();
        this.rates.clear();
        this.battles.clear();
        while (iter.next()) {
            this.collect(iter, today);
        }
        long seed = WarUtils.seed(world, this.ecsConstants);
        int fleetCount = this.fleets.size() / FLEET_ENTRY_SIZE;
        int battleCount = this.battles.size();
        for (int f = 0; f < fleetCount; f++) {
            this.reinforce(world, f, battleCount, seed, today);
        }
        for (int f = 0; f < fleetCount; f++) {
            for (int o = f + 1; o < fleetCount && this.formationId(f) != 0; o++) {
                if (this.formationId(o) != 0 && this.zoneId(o) == this.zoneId(f)) {
                    this.meet(world, f, o, seed, today);
                }
            }
        }
    }

    private void collect(Iter iter, int today) {
        World world = iter.stage();
        boolean fighting = iter.isSet(4);
        Field<Formation> formationField = iter.field(Formation.class, 0);
        Field<FormationStrength> strengthField = iter.field(FormationStrength.class, 1);
        Field<FormationAssignment> assignmentField = iter.field(FormationAssignment.class, 2);
        Field<FleetPatrol> patrolField = iter.field(FleetPatrol.class, 3);
        for (int i = 0; i < iter.count(); i++) {
            FormationMutView formation = formationField.getMutView(i);
            FormationStrengthMutView strength = strengthField.getMutView(i);
            FormationAssignmentMutView assignment = assignmentField.getMutView(i);
            FleetPatrolMutView patrol = patrolField.getMutView(i);
            long provinceId = formation.provinceId();
            if (fighting) {
                if (!this.contested(provinceId)) {
                    BattleView battle = world.obtainEntityView(provinceId).getView(Battle.class);
                    this.addBattle(provinceId, patrol.zoneId(), battle.warId(), battle.attackerId());
                }
                continue;
            }
            if (strength.units() == 0 || !WarUtils.stationed(world, assignment, provinceId, today) || !WarUtils.atWar(world, this.ecsConstants, formation.countryId())) {
                continue;
            }
            this.fleets.add(iter.entity(i));
            this.fleets.add(formation.countryId());
            this.fleets.add(provinceId);
            this.fleets.add(patrol.zoneId());
            this.fleets.add(world.obtainEntityView(formation.baseId()).<ProvinceMilitaryView>getView(ProvinceMilitary.class).randomKey());
            this.fleets.add(strength.units());
            this.rates.add(WarUtils.presence(strength, patrol.distance()));
            this.rates.add(assignment.order() == WarUtils.ORDER_PATROL ? strength.sweep() : 0f);
            this.rates.add((float) strength.escorts() / strength.units());
        }
    }

    private void reinforce(World world, int fleet, int battleCount, long seed, int today) {
        if (this.sweep(fleet) == 0f || WarUtils.draw(seed, this.key(fleet), today) > this.presence(fleet)) {
            return;
        }
        for (int b = 0; b < battleCount; b += BATTLE_ENTRY_SIZE) {
            long warId = this.battles.get(b + 2);
            if (this.battles.get(b + 1) != this.zoneId(fleet) || !world.isAlive(warId)) {
                continue;
            }
            int side = WarUtils.side(world, this.ecsConstants, this.countryId(fleet), warId);
            if (side != WarUtils.NO_SIDE) {
                this.join(world, fleet, this.battles.get(b), side == WarUtils.side(world, this.ecsConstants, this.battles.get(b + 3), warId));
                return;
            }
        }
    }

    private void meet(World world, int fleet, int other, long seed, int today) {
        float sweep = this.sweep(fleet) + this.sweep(other);
        if (sweep == 0f) {
            return;
        }
        long warId = WarUtils.warBetween(world, this.ecsConstants, this.countryId(fleet), this.countryId(other));
        if (warId == 0) {
            return;
        }
        float area = world.obtainEntityView(this.zoneId(fleet)).<SeaZoneView>getView(SeaZone.class).area();
        float chance = WarUtils.coverage(this.presence(fleet) * this.presence(other) * sweep, area);
        double draw = WarUtils.draw(seed, this.key(fleet) * PAIR_KEY_FACTOR + this.key(other), today);
        if (draw > chance) {
            return;
        }
        boolean first = draw <= chance * this.sweep(fleet) / sweep;
        this.open(world, warId, first ? fleet : other, first ? other : fleet, seed, today);
    }

    private void open(World world, long warId, int attacker, int defender, long seed, int today) {
        long provinceId = this.provinceId(defender);
        if (this.contested(provinceId)) {
            return;
        }
        long attackerId = this.countryId(attacker);
        long defenderId = this.countryId(defender);
        long provinceKey = world.obtainEntityView(provinceId).<SeaRoutesView>getView(SeaRoutes.class).index();
        BattleMutView battle = world.obtainEntityView(provinceId).ensure(Battle.class);
        battle.warId(warId);
        battle.attackerId(attackerId);
        battle.defenderId(defenderId);
        battle.warAttackerAttacks(WarUtils.side(world, this.ecsConstants, attackerId, warId) == WarUtils.ATTACKER);
        battle.startDay(today);
        battle.attackerDice(WarUtils.dice(seed, provinceKey, 0, today));
        battle.defenderDice(WarUtils.dice(seed, provinceKey, 1, today));
        battle.nextBattleProvinceId(0L);
        battle.guerrilla(false);
        battle.surprise(WarUtils.draw(seed, -provinceKey, today) <= SUBMARINE_SURPRISE_CHANCE * (1f - this.escortShare(defender)));
        battle.engagedAttackerUnits((int) this.units(attacker));
        battle.engagedDefenderUnits((int) this.units(defender));
        this.addBattle(provinceId, this.zoneId(defender), warId, attackerId);
        this.join(world, attacker, provinceId, true);
        this.join(world, defender, provinceId, false);
        if (WarUtils.player(world, this.ecsConstants, attackerId) || WarUtils.player(world, this.ecsConstants, defenderId)) {
            WarLedgerMutView ledger = world.obtainEntityView(this.ecsConstants.warLedger()).getMutView(WarLedger.class);
            ledger.playerBattles(ledger.playerBattles() + 1);
            ledger.lastBattleProvinceId(provinceId);
        }
    }

    private void join(World world, int fleet, long provinceId, boolean attacker) {
        long formationId = this.formationId(fleet);
        world.obtainEntityView(formationId).<FormationBattleMutView>ensure(FormationBattle.class).attacker(attacker);
        world.obtainEntityView(formationId).<FormationAssignmentMutView>getMutView(FormationAssignment.class).destinationId(provinceId);
        world.obtainEntityView(formationId).<FormationMutView>getMutView(Formation.class).provinceId(provinceId);
        this.fleets.set(fleet * FLEET_ENTRY_SIZE, 0L);
    }

    private void addBattle(long provinceId, long zoneId, long warId, long attackerId) {
        this.battles.add(provinceId);
        this.battles.add(zoneId);
        this.battles.add(warId);
        this.battles.add(attackerId);
    }

    private boolean contested(long provinceId) {
        for (int b = 0; b < this.battles.size(); b += BATTLE_ENTRY_SIZE) {
            if (this.battles.get(b) == provinceId) {
                return true;
            }
        }
        return false;
    }

    private long formationId(int fleet) {
        return this.fleets.get(fleet * FLEET_ENTRY_SIZE);
    }

    private long countryId(int fleet) {
        return this.fleets.get(fleet * FLEET_ENTRY_SIZE + 1);
    }

    private long provinceId(int fleet) {
        return this.fleets.get(fleet * FLEET_ENTRY_SIZE + 2);
    }

    private long zoneId(int fleet) {
        return this.fleets.get(fleet * FLEET_ENTRY_SIZE + 3);
    }

    private long key(int fleet) {
        return this.fleets.get(fleet * FLEET_ENTRY_SIZE + 4);
    }

    private long units(int fleet) {
        return this.fleets.get(fleet * FLEET_ENTRY_SIZE + 5);
    }

    private float presence(int fleet) {
        return this.rates.get(fleet * RATE_ENTRY_SIZE);
    }

    private float sweep(int fleet) {
        return this.rates.get(fleet * RATE_ENTRY_SIZE + 1);
    }

    private float escortShare(int fleet) {
        return this.rates.get(fleet * RATE_ENTRY_SIZE + 2);
    }
}
