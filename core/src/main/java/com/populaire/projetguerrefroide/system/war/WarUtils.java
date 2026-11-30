package com.populaire.projetguerrefroide.system.war;

import com.populaire.projetguerrefroide.component.AllyCall;
import com.populaire.projetguerrefroide.component.CountryDiplomacy;
import com.populaire.projetguerrefroide.component.CountryDiplomacyView;
import com.populaire.projetguerrefroide.component.PeaceTreaty;
import com.populaire.projetguerrefroide.component.PeaceTreatyMutView;
import com.populaire.projetguerrefroide.component.Province;
import com.populaire.projetguerrefroide.component.ProvinceMutView;
import com.populaire.projetguerrefroide.component.ProvinceView;
import com.populaire.projetguerrefroide.component.Truce;
import com.populaire.projetguerrefroide.component.TruceView;
import com.populaire.projetguerrefroide.component.War;
import com.populaire.projetguerrefroide.component.WarLedger;
import com.populaire.projetguerrefroide.component.WarLedgerMutView;
import com.populaire.projetguerrefroide.component.WarView;
import com.populaire.projetguerrefroide.protocol.command.WarGoal;
import com.populaire.projetguerrefroide.protocol.response.WarRefusal;
import com.populaire.projetguerrefroide.simulation.EcsConstants;
import com.populaire.projetguerrefroide.system.diplomacy.DiplomacyUtils;
import io.github.elebras1.flecs.EntityView;
import io.github.elebras1.flecs.World;

import static com.populaire.projetguerrefroide.simulation.Constants.ALLY_CALL_REFUSED_RELATION;
import static com.populaire.projetguerrefroide.simulation.Constants.DECISIVE_WAR_SCORE;
import static com.populaire.projetguerrefroide.simulation.Constants.ENGAGEMENT_NEUTRALITY_LIMIT;
import static com.populaire.projetguerrefroide.simulation.Constants.MAX_WAR_SCORE;
import static com.populaire.projetguerrefroide.simulation.Constants.PROTECTORATE_PEACE_COST;
import static com.populaire.projetguerrefroide.simulation.Constants.WAR_FATIGUE_DAYS;
import static com.populaire.projetguerrefroide.simulation.Constants.WAR_FATIGUE_PER_YEAR;

public final class WarUtils {
    public static final int NO_SIDE = 0;
    public static final int ATTACKER = 1;
    public static final int DEFENDER = 2;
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
            case STATUS_QUO -> false;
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
            case STATUS_QUO -> 0f;
            case PROTECTORATE -> PROTECTORATE_PEACE_COST;
            case LIBERATE, CEDE_CORES -> MAX_WAR_SCORE;
        };
        world.obtainEntityView(warId).set(new War(attackerId, defenderId, startDay, goal.ordinal(), defenderId, subjectId, 0f, cost, 0L, 0f, 0f, 0f, 0f, 0f, 0f, nameId));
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

    public static boolean goalCovered(WarView war, int today) {
        float score = war.score();
        float cost = war.cost();
        return score >= cost || (score > 0f && fatigue(war, today) > 0f && score / 2f > cost - fatigue(war, today));
    }

    public static boolean whitePeaceWanted(WarView war, int side, int today) {
        float score = side == ATTACKER ? war.score() : -war.score();
        boolean decided = demands(war, side) ? score <= -DECISIVE_WAR_SCORE : Math.abs(score) >= (goal(war.goalType()) == WarGoal.STATUS_QUO ? MAX_WAR_SCORE : DECISIVE_WAR_SCORE);
        return decided || stalemate(war, today);
    }

    public static boolean whitePeaceAccepted(WarView war, int side, int today) {
        return !demands(war, side) || whitePeaceWanted(war, side, today);
    }

    private static boolean demands(WarView war, int side) {
        return side == ATTACKER && war.cost() > 0f;
    }

    private static boolean stalemate(WarView war, int today) {
        float fatigue = fatigue(war, today);
        return fatigue > 0f && ((war.cost() > 0f && war.score() < 0f) || 2f * Math.abs(war.score()) < fatigue);
    }

    private static float fatigue(WarView war, int today) {
        return (today - war.startDay() - WAR_FATIGUE_DAYS) * WAR_FATIGUE_PER_YEAR / WAR_FATIGUE_DAYS;
    }

    public static void occupy(World world, EcsConstants ecsConstants, long provinceId, long controllerId) {
        ProvinceMutView province = world.obtainEntityView(provinceId).getMutView(Province.class);
        long previousId = province.controllerId();
        if (previousId == controllerId) {
            return;
        }
        province.controllerId(controllerId);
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

    public static boolean player(World world, EcsConstants ecsConstants, long countryId) {
        return countryId != 0 && world.obtainEntityView(countryId).has(ecsConstants.player());
    }
}
