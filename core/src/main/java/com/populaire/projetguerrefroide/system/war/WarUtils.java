package com.populaire.projetguerrefroide.system.war;

import com.populaire.projetguerrefroide.component.AllyCall;
import com.populaire.projetguerrefroide.component.Country;
import com.populaire.projetguerrefroide.component.CountryDiplomacy;
import com.populaire.projetguerrefroide.component.CountryDiplomacyView;
import com.populaire.projetguerrefroide.component.CountryMilitary;
import com.populaire.projetguerrefroide.component.CountryMilitaryView;
import com.populaire.projetguerrefroide.component.CountryView;
import com.populaire.projetguerrefroide.component.CountryWarSupport;
import com.populaire.projetguerrefroide.component.CountryWarSupportView;
import com.populaire.projetguerrefroide.component.EventSettings;
import com.populaire.projetguerrefroide.component.EventSettingsView;
import com.populaire.projetguerrefroide.component.FormationAssignmentView;
import com.populaire.projetguerrefroide.component.FormationStrengthView;
import com.populaire.projetguerrefroide.component.PeaceTreaty;
import com.populaire.projetguerrefroide.component.PeaceTreatyMutView;
import com.populaire.projetguerrefroide.component.Province;
import com.populaire.projetguerrefroide.component.ProvinceMilitary;
import com.populaire.projetguerrefroide.component.ProvinceMilitaryMutView;
import com.populaire.projetguerrefroide.component.ProvinceMutView;
import com.populaire.projetguerrefroide.component.ProvinceView;
import com.populaire.projetguerrefroide.component.RegionGuerrillaView;
import com.populaire.projetguerrefroide.component.SeaTheatre;
import com.populaire.projetguerrefroide.component.SeaTheatreView;
import com.populaire.projetguerrefroide.component.SeaZoneMember;
import com.populaire.projetguerrefroide.component.Terrain;
import com.populaire.projetguerrefroide.component.TerrainView;
import com.populaire.projetguerrefroide.component.Truce;
import com.populaire.projetguerrefroide.component.TruceView;
import com.populaire.projetguerrefroide.component.UnitInstanceView;
import com.populaire.projetguerrefroide.component.UnitView;
import com.populaire.projetguerrefroide.component.War;
import com.populaire.projetguerrefroide.component.WarFleets;
import com.populaire.projetguerrefroide.component.WarFleetsView;
import com.populaire.projetguerrefroide.component.WarLedger;
import com.populaire.projetguerrefroide.component.WarLedgerMutView;
import com.populaire.projetguerrefroide.component.WarView;
import com.populaire.projetguerrefroide.protocol.command.ArmyOrder;
import com.populaire.projetguerrefroide.protocol.command.WarGoal;
import com.populaire.projetguerrefroide.protocol.response.WarRefusal;
import com.populaire.projetguerrefroide.simulation.EcsConstants;
import com.populaire.projetguerrefroide.system.diplomacy.DiplomacyUtils;
import com.populaire.projetguerrefroide.system.event.EventRandom;
import io.github.elebras1.flecs.EntityView;
import io.github.elebras1.flecs.World;

import static com.populaire.projetguerrefroide.simulation.Constants.ALLY_CALL_REFUSED_RELATION;
import static com.populaire.projetguerrefroide.simulation.Constants.ARMISTICE_WAR_SUPPORT;
import static com.populaire.projetguerrefroide.simulation.Constants.CAPITULATION_WAR_SUPPORT;
import static com.populaire.projetguerrefroide.simulation.Constants.DAYS_PER_CALENDAR_MONTH;
import static com.populaire.projetguerrefroide.simulation.Constants.DECISIVE_WAR_SCORE;
import static com.populaire.projetguerrefroide.simulation.Constants.DICE_DAYS;
import static com.populaire.projetguerrefroide.simulation.Constants.DICE_FACES;
import static com.populaire.projetguerrefroide.simulation.Constants.ENGAGEMENT_NEUTRALITY_LIMIT;
import static com.populaire.projetguerrefroide.simulation.Constants.GUERRILLA_MIN_SUPPORT;
import static com.populaire.projetguerrefroide.simulation.Constants.KNOT_DISTANCE_PER_DAY;
import static com.populaire.projetguerrefroide.simulation.Constants.MAX_BATTLE_SCORE;
import static com.populaire.projetguerrefroide.simulation.Constants.MAX_WAR_SCORE;
import static com.populaire.projetguerrefroide.simulation.Constants.PROTECTORATE_PEACE_COST;
import static com.populaire.projetguerrefroide.simulation.Constants.REINFORCE_ALLIED_FACTOR;
import static com.populaire.projetguerrefroide.simulation.Constants.REINFORCE_CONTROLLED_FACTOR;
import static com.populaire.projetguerrefroide.simulation.Constants.REINFORCE_HOME_FACTOR;
import static com.populaire.projetguerrefroide.simulation.Constants.REINFORCE_HOSTILE_FACTOR;
import static com.populaire.projetguerrefroide.simulation.Constants.REINFORCE_SPEED;
import static com.populaire.projetguerrefroide.simulation.Constants.RETREAT_ORGANISATION_SHARE;
import static com.populaire.projetguerrefroide.simulation.Constants.WAR_FATIGUE_DAYS;
import static com.populaire.projetguerrefroide.simulation.Constants.WAR_FATIGUE_PER_YEAR;
import static com.populaire.projetguerrefroide.simulation.Constants.WAR_SUPPORT_DAYS;
import static com.populaire.projetguerrefroide.simulation.Constants.WAR_SUPPORT_PER_EXHAUSTION;
import static com.populaire.projetguerrefroide.simulation.Constants.WAR_SUPPORT_PER_LOSS_PERCENT;
import static com.populaire.projetguerrefroide.simulation.Constants.WAR_SUPPORT_PER_OCCUPIED_PERCENT;
import static com.populaire.projetguerrefroide.simulation.Constants.WAR_SUPPORT_WEEKLY_LOSS;

public final class WarUtils {
    public static final int NO_SIDE = 0;
    public static final int ATTACKER = 1;
    public static final int DEFENDER = 2;
    public static final int CANCELLED = 3;
    public static final int ORDER_HOLD = ArmyOrder.HOLD.ordinal();
    public static final int ORDER_ADVANCE = ArmyOrder.ADVANCE.ordinal();
    public static final int ORDER_GUERRILLA = ArmyOrder.GUERRILLA.ordinal();
    public static final int ORDER_PATROL = ArmyOrder.PATROL.ordinal();
    public static final int ORDER_RAID = ArmyOrder.RAID.ordinal();
    public static final int PENDING = -1;
    public static final int FORBIDDEN = 0;
    public static final int ENTER = 1;
    public static final int SAFE = 2;
    public static final int UNREACHABLE = Integer.MAX_VALUE / 4;
    private static final WarGoal[] GOALS = WarGoal.values();

    private WarUtils() {
    }

    public static WarGoal goal(int goalType) {
        return GOALS[goalType];
    }

    public static int opposite(int side) {
        return side == ATTACKER ? DEFENDER : ATTACKER;
    }

    public static long relation(EcsConstants ecsConstants, int side) {
        return side == ATTACKER ? ecsConstants.warAttacker() : ecsConstants.warDefender();
    }

    public static int side(World world, EcsConstants ecsConstants, long countryId, long warId) {
        EntityView country = world.obtainEntityView(countryId);
        if (country.has(ecsConstants.warAttacker(), warId)) {
            return ATTACKER;
        }
        return country.has(ecsConstants.warDefender(), warId) ? DEFENDER : NO_SIDE;
    }

    public static long war(World world, EcsConstants ecsConstants, long countryId, int index) {
        EntityView country = world.obtainEntityView(countryId);
        long warId = country.target(ecsConstants.warAttacker(), index);
        if (warId != 0) {
            return warId;
        }
        int attackerWars = 0;
        while (country.target(ecsConstants.warAttacker(), attackerWars) != 0) {
            attackerWars++;
        }
        return country.target(ecsConstants.warDefender(), index - attackerWars);
    }

    public static boolean atWar(World world, EcsConstants ecsConstants, long countryId) {
        EntityView country = world.obtainEntityView(countryId);
        return country.target(ecsConstants.warAttacker(), 0) != 0 || country.target(ecsConstants.warDefender(), 0) != 0;
    }

    public static long warBetween(World world, EcsConstants ecsConstants, long countryId, long otherId) {
        if (countryId == otherId || countryId == 0 || otherId == 0) {
            return 0;
        }
        for (int i = 0; ; i++) {
            long warId = war(world, ecsConstants, countryId, i);
            if (warId == 0) {
                return 0;
            }
            int side = side(world, ecsConstants, countryId, warId);
            if (side(world, ecsConstants, otherId, warId) == opposite(side)) {
                return warId;
            }
        }
    }

    public static boolean atWar(World world, EcsConstants ecsConstants, long countryId, long otherId) {
        return warBetween(world, ecsConstants, countryId, otherId) != 0;
    }

    public static boolean warAllies(World world, EcsConstants ecsConstants, long countryId, long otherId) {
        if (countryId == otherId || countryId == 0 || otherId == 0) {
            return false;
        }
        for (int i = 0; ; i++) {
            long warId = war(world, ecsConstants, countryId, i);
            if (warId == 0) {
                return false;
            }
            if (side(world, ecsConstants, otherId, warId) == side(world, ecsConstants, countryId, warId)) {
                return true;
            }
        }
    }

    public static boolean truce(World world, long countryId, long otherId, int today) {
        EntityView country = world.obtainEntityView(countryId);
        if (!country.has(Truce.class, otherId)) {
            return false;
        }
        return country.<TruceView>getView(Truce.class, otherId).endDay() > today;
    }

    public static boolean leader(World world, long warId, long countryId) {
        WarView war = world.obtainEntityView(warId).getView(War.class);
        return war.attackerId() == countryId || war.defenderId() == countryId;
    }

    public static long enemyLeader(World world, EcsConstants ecsConstants, long warId, long countryId) {
        WarView war = world.obtainEntityView(warId).getView(War.class);
        return side(world, ecsConstants, countryId, warId) == ATTACKER ? war.defenderId() : war.attackerId();
    }

    public static WarRefusal refusal(World world, EcsConstants ecsConstants, long attackerId, long targetId, WarGoal goal, long subjectId, boolean claims, int today) {
        if (attackerId == targetId) {
            return WarRefusal.SELF;
        }
        if (!DiplomacyUtils.sovereign(world, ecsConstants, attackerId)) {
            return WarRefusal.NOT_SOVEREIGN;
        }
        if (!DiplomacyUtils.sovereign(world, ecsConstants, targetId)) {
            return WarRefusal.TARGET_NOT_SOVEREIGN;
        }
        if (world.obtainEntityView(attackerId).<CountryDiplomacyView>getView(CountryDiplomacy.class).neutrality() >= ENGAGEMENT_NEUTRALITY_LIMIT) {
            return WarRefusal.NEUTRALITY;
        }
        if (DiplomacyUtils.allied(world, ecsConstants, attackerId, targetId)) {
            return WarRefusal.ALLIED;
        }
        if (truce(world, attackerId, targetId, today)) {
            return WarRefusal.TRUCE;
        }
        if (atWar(world, ecsConstants, attackerId, targetId)) {
            return WarRefusal.ALREADY_AT_WAR;
        }
        return validGoal(world, ecsConstants, attackerId, targetId, goal, subjectId, claims) ? WarRefusal.NONE : WarRefusal.INVALID_GOAL;
    }

    public static boolean validGoal(World world, EcsConstants ecsConstants, long declarerId, long targetId, WarGoal goal, long subjectId, boolean claims) {
        if (goal == null) {
            return false;
        }
        return switch (goal) {
            case STATUS_QUO, CIVIL_WAR, ARMISTICE -> false;
            case LIBERATE -> subjectId != 0 && subjectId != declarerId && DiplomacyUtils.overlord(world, ecsConstants, subjectId) == targetId;
            case PROTECTORATE -> subjectId == 0 && DiplomacyUtils.overlord(world, ecsConstants, targetId) == 0;
            case CEDE_CORES -> subjectId == 0 && claims;
        };
    }

    public static boolean hasCore(ProvinceView province, long countryId) {
        for (int c = 0; c < province.coreIdsLength(); c++) {
            if (province.coreIds(c) == countryId) {
                return true;
            }
        }
        return false;
    }

    public static long declare(World world, EcsConstants ecsConstants, long attackerId, long defenderId, WarGoal goal, long subjectId, int today) {
        long warId = create(world, attackerId, defenderId, today, goal, subjectId, "");
        join(world, ecsConstants, warId, attackerId, ATTACKER);
        join(world, ecsConstants, warId, defenderId, DEFENDER);
        callDefenders(world, ecsConstants, warId, defenderId, attackerId);
        long overlordId = DiplomacyUtils.overlord(world, ecsConstants, defenderId);
        if (overlordId != 0) {
            callDefenders(world, ecsConstants, warId, overlordId, attackerId);
        }
        return warId;
    }

    public static long create(World world, long attackerId, long defenderId, int startDay, WarGoal goal, long subjectId, String nameId) {
        long warId = world.entity();
        float cost = switch (goal) {
            case STATUS_QUO, ARMISTICE -> 0f;
            case PROTECTORATE -> PROTECTORATE_PEACE_COST;
            case LIBERATE, CEDE_CORES, CIVIL_WAR -> MAX_WAR_SCORE;
        };
        world.obtainEntityView(warId).set(new War(attackerId, defenderId, startDay, startDay, 0f, 0f, 0, goal.ordinal(), defenderId, subjectId, 0f, cost, 0L, 0f, 0f, 0f, 0f, 0f, 0f, nameId));
        world.obtainEntityView(warId).set(new WarFleets(false, false));
        return warId;
    }

    public static void join(World world, EcsConstants ecsConstants, long warId, long countryId, int side) {
        if (side(world, ecsConstants, countryId, warId) != NO_SIDE) {
            return;
        }
        world.obtainEntity(countryId).add(relation(ecsConstants, side), warId);
        long overlordId = DiplomacyUtils.overlord(world, ecsConstants, countryId);
        if (overlordId != 0) {
            join(world, ecsConstants, warId, overlordId, side);
        }
        joinDependents(world, ecsConstants, warId, countryId, ecsConstants.colonizes(), side);
        joinDependents(world, ecsConstants, warId, countryId, ecsConstants.mandates(), side);
        joinDependents(world, ecsConstants, warId, countryId, ecsConstants.isPuppetMasterOf(), side);
    }

    private static void joinDependents(World world, EcsConstants ecsConstants, long warId, long countryId, long relationId, int side) {
        for (int i = 0; ; i++) {
            long dependentId = world.obtainEntityView(countryId).target(relationId, i);
            if (dependentId == 0) {
                return;
            }
            join(world, ecsConstants, warId, dependentId, side);
        }
    }

    private static void callDefenders(World world, EcsConstants ecsConstants, long warId, long defenderId, long attackerId) {
        for (int i = 0; ; i++) {
            long guarantorId = world.obtainEntityView(defenderId).target(ecsConstants.isGuaranteedBy(), i);
            if (guarantorId == 0) {
                break;
            }
            if (guarantorId != attackerId) {
                join(world, ecsConstants, warId, guarantorId, DEFENDER);
            }
        }
        for (int i = 0; ; i++) {
            long allyId = world.obtainEntityView(defenderId).target(ecsConstants.alliedWith(), i);
            if (allyId == 0) {
                break;
            }
            if (allyId == attackerId || DiplomacyUtils.allied(world, ecsConstants, allyId, attackerId)) {
                continue;
            }
            if (world.obtainEntityView(allyId).<CountryDiplomacyView>getView(CountryDiplomacy.class).neutrality() < ENGAGEMENT_NEUTRALITY_LIMIT) {
                callAlly(world, ecsConstants, warId, allyId, defenderId, attackerId);
            }
        }
    }

    private static void callAlly(World world, EcsConstants ecsConstants, long warId, long allyId, long defenderId, long attackerId) {
        if (side(world, ecsConstants, allyId, warId) != NO_SIDE) {
            return;
        }
        if (player(world, ecsConstants, allyId)) {
            long callId = world.entity();
            world.obtainEntityView(callId).set(new AllyCall(warId, allyId, defenderId));
            WarLedgerMutView ledger = world.obtainEntityView(ecsConstants.warLedger()).getMutView(WarLedger.class);
            ledger.playerCalls(ledger.playerCalls() + 1);
            ledger.lastCallId(callId);
        } else {
            answerCall(world, ecsConstants, warId, allyId, defenderId, DiplomacyUtils.relation(world, allyId, attackerId) <= DiplomacyUtils.relation(world, allyId, defenderId));
        }
    }

    public static void answerCall(World world, EcsConstants ecsConstants, long warId, long allyId, long defenderId, boolean accept) {
        if (accept) {
            join(world, ecsConstants, warId, allyId, DEFENDER);
        } else {
            DiplomacyUtils.changeRelation(world, allyId, defenderId, ALLY_CALL_REFUSED_RELATION);
        }
    }

    public static void joinAlongside(World world, EcsConstants ecsConstants, long countryId, long allyId) {
        for (int i = 0; ; i++) {
            long warId = war(world, ecsConstants, allyId, i);
            if (warId == 0) {
                return;
            }
            if (side(world, ecsConstants, countryId, warId) == NO_SIDE) {
                join(world, ecsConstants, warId, countryId, side(world, ecsConstants, allyId, warId));
            }
        }
    }

    public static void sign(World world, long warId, int goalType, long subjectId) {
        PeaceTreatyMutView treaty = world.obtainEntityView(warId).ensure(PeaceTreaty.class);
        treaty.goalType(goalType);
        treaty.subjectId(subjectId);
    }

    public static void withdraw(World world, EcsConstants ecsConstants, long warId, long countryId) {
        if (leader(world, warId, countryId)) {
            sign(world, warId, WarGoal.STATUS_QUO.ordinal(), 0L);
            return;
        }
        world.obtainEntity(countryId).add(ecsConstants.warWithdrawal(), warId);
    }

    public static boolean armisticeAccepted(World world, long countryId) {
        return world.obtainEntityView(countryId).<CountryWarSupportView>getView(CountryWarSupport.class).value() < ARMISTICE_WAR_SUPPORT;
    }

    public static WarRefusal peaceRefusal(World world, EcsConstants ecsConstants, long warId, long countryId, WarGoal term, int today) {
        if (world.obtainEntityView(warId).has(PeaceTreaty.class)) {
            return WarRefusal.PEACE_PENDING;
        }
        WarView war = world.obtainEntityView(warId).getView(War.class);
        int side = side(world, ecsConstants, countryId, warId);
        boolean leader = leader(world, warId, countryId);
        return switch (term) {
            case STATUS_QUO -> !leader || whitePeaceAccepted(war, opposite(side), today) ? WarRefusal.NONE : WarRefusal.INSUFFICIENT_SCORE;
            case ARMISTICE -> !leader ? WarRefusal.NOT_LEADER
                : armisticeAccepted(world, enemyLeader(world, ecsConstants, warId, countryId)) ? WarRefusal.NONE : WarRefusal.ENEMY_DETERMINED;
            case LIBERATE, PROTECTORATE, CEDE_CORES, CIVIL_WAR -> !leader ? WarRefusal.NOT_LEADER
                : term.ordinal() != war.goalType() || civilWar(war) ? WarRefusal.INVALID_GOAL
                : side == DEFENDER || goalCovered(war, today) ? WarRefusal.NONE : WarRefusal.INSUFFICIENT_SCORE;
        };
    }

    public static float weeklySupportLoss(CountryWarSupportView support, float exhaustion) {
        return WAR_SUPPORT_WEEKLY_LOSS + WAR_SUPPORT_PER_OCCUPIED_PERCENT * support.occupiedPercent() + WAR_SUPPORT_PER_LOSS_PERCENT * support.lossPercent()
            + WAR_SUPPORT_PER_EXHAUSTION * exhaustion;
    }

    public static int capitulationDay(CountryWarSupportView support, float exhaustion, int today) {
        int weeks = (int) Math.ceil((support.value() - CAPITULATION_WAR_SUPPORT) / weeklySupportLoss(support, exhaustion));
        return today - Math.floorMod(today, WAR_SUPPORT_DAYS) + weeks * WAR_SUPPORT_DAYS;
    }

    public static boolean capitulates(WarView war, long countryId) {
        return !civilWar(war) || (war.attackerId() != countryId && war.defenderId() != countryId);
    }

    public static float battleScore(WarView war) {
        return civilWar(war) ? 0f : Math.clamp(war.attackerBattleScore() - war.defenderBattleScore(), -MAX_BATTLE_SCORE, MAX_BATTLE_SCORE);
    }

    public static boolean canShip(World world, EcsConstants ecsConstants, long countryId) {
        if (world.obtainEntityView(countryId).<CountryMilitaryView>getView(CountryMilitary.class).navalLoad() > 0f) {
            return true;
        }
        for (int i = 0; ; i++) {
            long warId = war(world, ecsConstants, countryId, i);
            if (warId == 0) {
                return false;
            }
            int side = side(world, ecsConstants, countryId, warId);
            WarFleetsView fleets = world.obtainEntityView(warId).getView(WarFleets.class);
            if (side == ATTACKER ? fleets.attacker() : fleets.defender()) {
                return true;
            }
        }
    }

    public static boolean civilWar(WarView war) {
        return goal(war.goalType()) == WarGoal.CIVIL_WAR;
    }

    public static boolean goalCovered(WarView war, int today) {
        if (civilWar(war)) {
            return false;
        }
        float score = war.score();
        float cost = war.cost();
        return score >= cost || (score > 0f && fatigue(war, today) > 0f && score / 2f > cost - fatigue(war, today));
    }

    public static boolean whitePeaceWanted(WarView war, int side, int today) {
        if (civilWar(war)) {
            return false;
        }
        float score = side == ATTACKER ? war.score() : -war.score();
        boolean decided = demands(war, side) ? score <= -DECISIVE_WAR_SCORE : Math.abs(score) >= (goal(war.goalType()) == WarGoal.STATUS_QUO ? MAX_WAR_SCORE : DECISIVE_WAR_SCORE);
        return decided || stalemate(war, today);
    }

    public static boolean whitePeaceAccepted(WarView war, int side, int today) {
        return !demands(war, side) || whitePeaceWanted(war, side, today);
    }

    private static boolean demands(WarView war, int side) {
        return civilWar(war) || (side == ATTACKER && war.cost() > 0f);
    }

    private static boolean stalemate(WarView war, int today) {
        float fatigue = fatigue(war, today);
        return fatigue > 0f && ((war.cost() > 0f && war.score() < 0f) || 2f * Math.abs(war.score()) < fatigue);
    }

    private static float fatigue(WarView war, int today) {
        return (today - war.startDay() - WAR_FATIGUE_DAYS) * WAR_FATIGUE_PER_YEAR / WAR_FATIGUE_DAYS;
    }

    public static int access(World world, EcsConstants ecsConstants, long countryId, long controllerId, long ownerId) {
        if (controllerId == 0 || controllerId == ecsConstants.rebels()) {
            return ownerId == countryId || DiplomacyUtils.overlord(world, ecsConstants, ownerId) == countryId || warAllies(world, ecsConstants, countryId, ownerId) ? ENTER : FORBIDDEN;
        }
        if (controllerId == countryId || warAllies(world, ecsConstants, countryId, controllerId)) {
            return ENTER | SAFE;
        }
        if (atWar(world, ecsConstants, countryId, controllerId)) {
            return ENTER;
        }
        return DiplomacyUtils.hasMilitaryAccess(world, ecsConstants, countryId, controllerId) ? ENTER | SAFE : FORBIDDEN;
    }

    public static boolean canEnter(World world, EcsConstants ecsConstants, long countryId, long provinceId) {
        ProvinceView province = world.obtainEntityView(provinceId).getView(Province.class);
        return (access(world, ecsConstants, countryId, province.controllerId(), province.ownerId()) & ENTER) != 0;
    }

    public static int stepDays(float distance, float speed, float infrastructure) {
        float effectiveSpeed = speed * (1f + infrastructure);
        if (effectiveSpeed <= 0f) {
            return UNREACHABLE;
        }
        return Math.max(1, (int) Math.ceil(distance / effectiveSpeed));
    }

    public static int sailingDays(float distance, float speed) {
        return Math.max(1, (int) Math.ceil(distance / (speed * KNOT_DISTANCE_PER_DAY)));
    }

    public static long theatre(World world, EcsConstants ecsConstants, long warId, long zoneId) {
        for (int t = 0; ; t++) {
            long theatreId = world.obtainEntityView(warId).target(ecsConstants.warTheatre(), t);
            if (theatreId == 0 || world.obtainEntityView(theatreId).<SeaTheatreView>getView(SeaTheatre.class).zoneId() == zoneId) {
                return theatreId;
            }
        }
    }

    public static boolean stationed(World world, FormationAssignmentView assignment, long provinceId, int today) {
        return arrived(assignment, provinceId, today) && world.obtainEntityView(provinceId).has(SeaZoneMember.class);
    }

    public static float presence(FormationStrengthView strength, float distance) {
        float travelDays = distance / (strength.speeds(0) * KNOT_DISTANCE_PER_DAY);
        return strength.endurance() / (strength.endurance() + 2f * travelDays);
    }

    public static float coverage(float sweep, float area) {
        return 1f - (float) Math.exp(-sweep / area);
    }

    public static float dailyReinforcement(World world, EcsConstants ecsConstants, long countryId, long provinceId) {
        ProvinceView province = world.obtainEntityView(provinceId).getView(Province.class);
        long controllerId = province.controllerId();
        long ownerId = province.ownerId();
        float location = REINFORCE_HOSTILE_FACTOR;
        if (controllerId == countryId) {
            location = ownerId == countryId ? REINFORCE_HOME_FACTOR : REINFORCE_CONTROLLED_FACTOR;
        } else if ((access(world, ecsConstants, countryId, controllerId, ownerId) & SAFE) != 0) {
            location = REINFORCE_ALLIED_FACTOR;
        }
        float supplySatisfaction = world.obtainEntityView(countryId).<CountryMilitaryView>getView(CountryMilitary.class).supplySatisfaction();
        return (float) (REINFORCE_SPEED * location * Math.clamp(supplySatisfaction, 0f, 1f) / DAYS_PER_CALENDAR_MONTH);
    }

    public static int terrainIndex(World world, long provinceId) {
        long terrainId = world.obtainEntityView(provinceId).<ProvinceView>getView(Province.class).terrainId();
        return world.obtainEntityView(terrainId).<TerrainView>getView(Terrain.class).index();
    }

    public static void occupy(World world, EcsConstants ecsConstants, long provinceId, long controllerId) {
        ProvinceMutView province = world.obtainEntityView(provinceId).getMutView(Province.class);
        long previousId = province.controllerId();
        if (previousId == controllerId) {
            return;
        }
        province.controllerId(controllerId);
        world.obtainEntityView(provinceId).<ProvinceMilitaryMutView>getMutView(ProvinceMilitary.class).guerrillaId(0L);
        long ownerId = province.ownerId();
        if (controllerId == ownerId) {
            world.obtainEntity(provinceId).remove(ecsConstants.occupiedByWar());
        } else {
            world.obtainEntity(provinceId).add(ecsConstants.occupiedByWar());
        }
        WarLedgerMutView ledger = world.obtainEntityView(ecsConstants.warLedger()).getMutView(WarLedger.class);
        ledger.controlChanges(ledger.controlChanges() + 1);
        if (player(world, ecsConstants, previousId) || player(world, ecsConstants, controllerId)) {
            ledger.playerOccupations(ledger.playerOccupations() + 1);
            ledger.lastOccupiedProvinceId(provinceId);
            ledger.lastOccupierId(controllerId);
        }
    }

    public static void rise(World world, EcsConstants ecsConstants, long provinceId, long countryId) {
        occupy(world, ecsConstants, provinceId, countryId);
        world.obtainEntityView(provinceId).<ProvinceMilitaryMutView>getMutView(ProvinceMilitary.class).guerrillaId(countryId);
    }

    public static boolean guerrillaHeld(long guerrillaId, long controllerId) {
        return guerrillaId != 0 && guerrillaId == controllerId;
    }

    public static float guerrillaSupport(RegionGuerrillaView region, int ideology) {
        return ideology < 0 || region.population() == 0 ? 0f : region.supporters(ideology) / region.population();
    }

    public static boolean guerrillaOpen(World world, EcsConstants ecsConstants, long countryId, int ideology, RegionGuerrillaView region) {
        return !region.contested() && guerrillaSupport(region, ideology) >= GUERRILLA_MIN_SUPPORT && atWar(world, ecsConstants, countryId, region.controllerId());
    }

    public static boolean guerrillaAllowed(World world, EcsConstants ecsConstants, long countryId, int ideology, RegionGuerrillaView region) {
        return (region.countryId() == countryId && region.occupierId() != 0) || guerrillaOpen(world, ecsConstants, countryId, ideology, region);
    }

    public static boolean guerrillaHostile(World world, EcsConstants ecsConstants, long countryId, RegionGuerrillaView region) {
        return region.provinceId() != 0 && atWar(world, ecsConstants, countryId, region.countryId());
    }

    public static long seed(World world, EcsConstants ecsConstants) {
        return world.obtainEntityView(ecsConstants.eventSettings()).<EventSettingsView>getView(EventSettings.class).seed();
    }

    public static int dice(long seed, long provinceKey, int side, int today) {
        return (int) Long.remainderUnsigned(EventRandom.mix(EventRandom.key(seed, provinceKey) + side + (long) (today / DICE_DAYS) * 1_000_003L), DICE_FACES);
    }

    public static int siegeRoll(long seed, long provinceKey, int today, int faces) {
        return (int) Long.remainderUnsigned(EventRandom.mix(EventRandom.key(seed, provinceKey) * 17L + today), faces);
    }

    public static boolean eligible(UnitInstanceView unit, UnitView type) {
        return unit.strength() > 0f && (type.defaultOrganisation() == 0 || unit.organisation() >= RETREAT_ORGANISATION_SHARE * type.defaultOrganisation());
    }

    public static double draw(long seed, long provinceKey, int today) {
        return ((EventRandom.mix(EventRandom.key(seed, provinceKey) * 31L + today) >>> 11) + 1L) * 0x1.0p-53;
    }

    public static boolean arrived(FormationAssignmentView assignment, long provinceId, int today) {
        return assignment.arrivalDay() != PENDING && assignment.arrivalDay() <= today && assignment.destinationId() == provinceId;
    }

    public static boolean goalProvince(WarView war, int side, ProvinceView province) {
        if (side != ATTACKER) {
            return false;
        }
        return switch (goal(war.goalType())) {
            case CEDE_CORES -> province.ownerId() == war.goalTargetId() && hasCore(province, war.attackerId());
            case LIBERATE -> hasCore(province, war.goalSubjectId());
            case CIVIL_WAR -> province.ownerId() == war.goalTargetId();
            case PROTECTORATE, STATUS_QUO, ARMISTICE -> false;
        };
    }

    public static long capitalRegion(World world, long countryId) {
        long capitalId = world.obtainEntityView(countryId).<CountryView>getView(Country.class).capitalId();
        return capitalId == 0 ? 0L : world.obtainEntityView(capitalId).<ProvinceView>getView(Province.class).regionId();
    }

    public static boolean player(World world, EcsConstants ecsConstants, long countryId) {
        return countryId != 0 && world.obtainEntityView(countryId).has(ecsConstants.player());
    }
}
