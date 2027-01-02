package com.populaire.projetguerrefroide.system.war;

import com.populaire.projetguerrefroide.component.Battle;
import com.populaire.projetguerrefroide.component.BattleMutView;
import com.populaire.projetguerrefroide.component.CountryCasualties;
import com.populaire.projetguerrefroide.component.CountryCasualtiesMutView;
import com.populaire.projetguerrefroide.component.Formation;
import com.populaire.projetguerrefroide.component.FormationView;
import com.populaire.projetguerrefroide.component.Province;
import com.populaire.projetguerrefroide.component.ProvinceMilitary;
import com.populaire.projetguerrefroide.component.ProvinceMilitaryMutView;
import com.populaire.projetguerrefroide.component.ProvinceView;
import com.populaire.projetguerrefroide.component.SeaRoutes;
import com.populaire.projetguerrefroide.component.SeaRoutesMutView;
import com.populaire.projetguerrefroide.component.Terrain;
import com.populaire.projetguerrefroide.component.TerrainView;
import com.populaire.projetguerrefroide.component.Unit;
import com.populaire.projetguerrefroide.component.UnitInstance;
import com.populaire.projetguerrefroide.component.UnitInstanceMutView;
import com.populaire.projetguerrefroide.component.UnitInstanceView;
import com.populaire.projetguerrefroide.component.UnitView;
import com.populaire.projetguerrefroide.component.WarLedger;
import com.populaire.projetguerrefroide.component.WarLedgerMutView;
import com.populaire.projetguerrefroide.simulation.EcsConstants;
import com.populaire.projetguerrefroide.system.military.MilitaryUtils;
import com.populaire.projetguerrefroide.system.politics.PoliticsUtils;
import io.github.elebras1.flecs.Field;
import io.github.elebras1.flecs.Iter;
import io.github.elebras1.flecs.World;

import static com.populaire.projetguerrefroide.simulation.Constants.BASE_COMBAT_WIDTH;
import static com.populaire.projetguerrefroide.simulation.Constants.BASE_MILITARY_TACTICS;
import static com.populaire.projetguerrefroide.simulation.Constants.COMBAT_MODIFIERS;
import static com.populaire.projetguerrefroide.simulation.Constants.DICE_DAYS;
import static com.populaire.projetguerrefroide.simulation.Constants.DICE_OFFSET;
import static com.populaire.projetguerrefroide.simulation.Constants.EXPERIENCE_GAIN_PER_COMBAT_DAY;
import static com.populaire.projetguerrefroide.simulation.Constants.FORT_DEFENCE_PER_LEVEL;
import static com.populaire.projetguerrefroide.simulation.Constants.ORGANISATION_DAMAGE_MULTIPLIER;
import static com.populaire.projetguerrefroide.simulation.Constants.SOLDIER_DEATH_SHARE;
import static com.populaire.projetguerrefroide.simulation.Constants.STRENGTH_DAMAGE_MULTIPLIER;
import static com.populaire.projetguerrefroide.simulation.Constants.SUBMARINE_SURPRISE_BONUS;
import static com.populaire.projetguerrefroide.simulation.Constants.SUBMARINE_SURPRISE_DAYS;

public class BattleSystem {
    private static final int OPEN_SEA = -1;
    private final EcsConstants ecsConstants;
    private boolean casualties;

    public BattleSystem(World ecsWorld, EcsConstants ecsConstants, long phaseId) {
        this.ecsConstants = ecsConstants;
        ecsWorld.system("BattleSystem")
            .kind(phaseId)
            .with(Battle.class)
            .with(Province.class).optional()
            .with(ProvinceMilitary.class).optional()
            .with(SeaRoutes.class).optional()
            .iter(this::fight);
    }

    private void fight(Iter iter) {
        World world = iter.stage();
        int today = PoliticsUtils.today(world, this.ecsConstants);
        long seed = WarUtils.seed(world, this.ecsConstants);
        this.casualties = false;
        Field<Battle> battleField = iter.field(Battle.class, 0);
        boolean land = iter.isSet(1);
        Field<Province> provinceField = land ? iter.field(Province.class, 1) : null;
        Field<ProvinceMilitary> militaryField = land ? iter.field(ProvinceMilitary.class, 2) : null;
        Field<SeaRoutes> seaRoutesField = land ? null : iter.field(SeaRoutes.class, 3);
        for (int i = 0; i < iter.count(); i++) {
            BattleMutView battle = battleField.getMutView(i);
            long warId = battle.warId();
            if (!world.isAlive(warId) || !WarUtils.atWar(world, this.ecsConstants, battle.attackerId(), battle.defenderId())) {
                battle.winner(WarUtils.CANCELLED);
                continue;
            }
            if ((today - battle.startDay()) % DICE_DAYS == DICE_DAYS - 1) {
                long provinceKey = land ? militaryField.<ProvinceMilitaryMutView>getMutView(i).randomKey() : seaRoutesField.<SeaRoutesMutView>getMutView(i).index();
                battle.attackerDice(WarUtils.dice(seed, provinceKey, 0, today));
                battle.defenderDice(WarUtils.dice(seed, provinceKey, 1, today));
            }
            promote(battle);
            int terrain = OPEN_SEA;
            float fort = 1f;
            if (land) {
                ProvinceView province = provinceField.getMutView(i);
                terrain = world.obtainEntityView(province.terrainId()).<TerrainView>getView(Terrain.class).index();
                long controllerId = province.controllerId();
                boolean defenderHome = controllerId != 0 && WarUtils.side(world, this.ecsConstants, controllerId, warId) == WarUtils.side(world, this.ecsConstants, battle.defenderId(), warId);
                fort = defenderHome ? 1f + FORT_DEFENCE_PER_LEVEL * militaryField.<ProvinceMilitaryMutView>getMutView(i).fortLevel() : 1f;
            }
            boolean surprise = battle.surprise() && today - battle.startDay() < SUBMARINE_SURPRISE_DAYS;
            float attackerModifier = COMBAT_MODIFIERS[Math.clamp(battle.attackerDice() + DICE_OFFSET, 0, COMBAT_MODIFIERS.length - 1)];
            float defenderModifier = COMBAT_MODIFIERS[Math.clamp(battle.defenderDice() + DICE_OFFSET, 0, COMBAT_MODIFIERS.length - 1)];
            float attackerLosses = 0f;
            float defenderLosses = 0f;
            for (int slot = 0; slot < BASE_COMBAT_WIDTH; slot++) {
                long attackerFront = slot < battle.attackerFrontCount() ? battle.attackerFront(slot) : 0;
                long defenderFront = slot < battle.defenderFrontCount() ? battle.defenderFront(slot) : 0;
                if (defenderFront != 0) {
                    if (attackerFront != 0) {
                        defenderLosses += this.hit(world, attackerFront, defenderFront, terrain, true, surprise, attackerModifier, fort, today);
                    }
                    if (slot < battle.attackerBackCount()) {
                        defenderLosses += this.hit(world, battle.attackerBack(slot), defenderFront, terrain, true, surprise, attackerModifier, fort, today);
                    }
                }
                if (attackerFront != 0) {
                    if (defenderFront != 0) {
                        attackerLosses += this.hit(world, defenderFront, attackerFront, terrain, false, false, defenderModifier, 1f, today);
                    }
                    if (slot < battle.defenderBackCount()) {
                        attackerLosses += this.hit(world, battle.defenderBack(slot), attackerFront, terrain, false, false, defenderModifier, 1f, today);
                    }
                }
            }
            battle.attackerLosses(battle.attackerLosses() + attackerLosses);
            battle.defenderLosses(battle.defenderLosses() + defenderLosses);
            boolean attackerStands = battle.attackerReserve() > 0 || standing(world, battle, true);
            boolean defenderStands = battle.defenderReserve() > 0 || standing(world, battle, false);
            if (!attackerStands || !defenderStands) {
                battle.winner(attackerStands ? WarUtils.ATTACKER : WarUtils.DEFENDER);
            }
        }
        if (this.casualties) {
            world.obtainEntityView(this.ecsConstants.warLedger()).<WarLedgerMutView>getMutView(WarLedger.class).casualtyDay(today);
        }
    }

    private static void promote(BattleMutView battle) {
        if (battle.attackerFrontCount() == 0) {
            for (int b = 0; b < battle.attackerBackCount(); b++) {
                battle.attackerFront(b, battle.attackerBack(b));
            }
            battle.attackerFrontCount(battle.attackerBackCount());
            battle.attackerBackCount(0);
        }
        if (battle.defenderFrontCount() == 0) {
            for (int b = 0; b < battle.defenderBackCount(); b++) {
                battle.defenderFront(b, battle.defenderBack(b));
            }
            battle.defenderFrontCount(battle.defenderBackCount());
            battle.defenderBackCount(0);
        }
    }

    private float hit(World world, long shooterId, long targetId, int terrain, boolean attacking, boolean surprise, float modifier, float fort, int today) {
        UnitInstanceMutView shooter = world.obtainEntityView(shooterId).getMutView(UnitInstance.class);
        shooter.experience(shooter.experience() + EXPERIENCE_GAIN_PER_COMBAT_DAY * (1f - shooter.experience()));
        UnitView shooterType = world.obtainEntityView(shooter.typeId()).getView(Unit.class);
        float terrainModifier = terrain == OPEN_SEA ? 0f : attacking ? shooterType.terrainAttack(terrain) : shooterType.terrainDefence(terrain);
        float stat = (attacking ? shooterType.attack() : shooterType.defence()) * Math.max(0f, 1f + terrainModifier);
        if (surprise && shooterType.typeTagId() == this.ecsConstants.submarineShipTag()) {
            stat *= 1f + SUBMARINE_SURPRISE_BONUS;
        }
        UnitInstanceMutView target = world.obtainEntityView(targetId).getMutView(UnitInstance.class);
        float power = (stat * 0.1f + 1f) * modifier * MilitaryUtils.experienceFactor(shooter.experience()) / (fort * MilitaryUtils.experienceFactor(target.experience()));
        float strengthDamage = Math.min(STRENGTH_DAMAGE_MULTIPLIER * power / BASE_MILITARY_TACTICS, target.strength());
        if (strengthDamage <= 0f) {
            return 0f;
        }
        float strength = target.strength() - strengthDamage;
        target.strength(strength);
        UnitView targetType = world.obtainEntityView(target.typeId()).getView(Unit.class);
        target.organisation(Math.max(0f, target.organisation() - ORGANISATION_DAMAGE_MULTIPLIER * power * targetType.defaultOrganisation()));
        long countryId = world.obtainEntityView(target.formationId()).<FormationView>getView(Formation.class).countryId();
        CountryCasualtiesMutView casualties = world.obtainEntityView(countryId).getMutView(CountryCasualties.class);
        for (int k = 0; k < targetType.crewPopTypeIndexesLength(); k++) {
            int popTypeIndex = targetType.crewPopTypeIndexes(k);
            if (popTypeIndex < 0) {
                break;
            }
            casualties.deaths(popTypeIndex, casualties.deaths(popTypeIndex) + SOLDIER_DEATH_SHARE * strengthDamage * targetType.crewAmounts(k));
        }
        this.casualties = true;
        if (strength <= 0f) {
            world.obtainEntityView(targetId).destruct();
        }
        return strengthDamage;
    }

    private static boolean standing(World world, BattleMutView battle, boolean attacker) {
        int front = attacker ? battle.attackerFrontCount() : battle.defenderFrontCount();
        int back = attacker ? battle.attackerBackCount() : battle.defenderBackCount();
        for (int slot = 0; slot < front; slot++) {
            if (standing(world, attacker ? battle.attackerFront(slot) : battle.defenderFront(slot))) {
                return true;
            }
        }
        for (int slot = 0; slot < back; slot++) {
            if (standing(world, attacker ? battle.attackerBack(slot) : battle.defenderBack(slot))) {
                return true;
            }
        }
        return false;
    }

    private static boolean standing(World world, long unitId) {
        UnitInstanceView unit = world.obtainEntityView(unitId).getView(UnitInstance.class);
        return WarUtils.eligible(unit, world.obtainEntityView(unit.typeId()).getView(Unit.class));
    }
}
