package com.populaire.projetguerrefroide.system.diplomacy;

import com.populaire.projetguerrefroide.component.CountryDiplomacy;
import com.populaire.projetguerrefroide.component.CountryDiplomacyMutView;
import com.populaire.projetguerrefroide.component.CountryDiplomacyView;
import com.populaire.projetguerrefroide.component.DiplomaticRelation;
import com.populaire.projetguerrefroide.component.DiplomaticRelationView;
import com.populaire.projetguerrefroide.component.WarLedger;
import com.populaire.projetguerrefroide.component.WarLedgerMutView;
import com.populaire.projetguerrefroide.protocol.command.DiplomaticAction;
import com.populaire.projetguerrefroide.protocol.response.DiplomaticRefusal;
import com.populaire.projetguerrefroide.simulation.EcsConstants;
import io.github.elebras1.flecs.EntityView;
import io.github.elebras1.flecs.World;

import static com.populaire.projetguerrefroide.simulation.Constants.*;

public final class DiplomacyUtils {

    private DiplomacyUtils() {
    }

    public static long administrator(World world, EcsConstants ecsConstants, long countryId) {
        EntityView country = world.obtainEntityView(countryId);
        long colonizerId = country.target(ecsConstants.isColonyOf());
        return colonizerId != 0 ? colonizerId : country.target(ecsConstants.isMandateOf());
    }

    public static long overlord(World world, EcsConstants ecsConstants, long countryId) {
        long administratorId = administrator(world, ecsConstants, countryId);
        return administratorId != 0 ? administratorId : world.obtainEntityView(countryId).target(ecsConstants.isPuppetOf());
    }

    public static boolean sovereign(World world, EcsConstants ecsConstants, long countryId) {
        return overlord(world, ecsConstants, countryId) == 0;
    }

    public static boolean recognises(World world, EcsConstants ecsConstants, long countryId, long otherId) {
        return !world.obtainEntityView(countryId).has(ecsConstants.doesNotRecognise(), otherId);
    }

    public static boolean allied(World world, EcsConstants ecsConstants, long countryId, long otherId) {
        return world.obtainEntityView(countryId).has(ecsConstants.alliedWith(), otherId);
    }

    public static boolean guarantees(World world, EcsConstants ecsConstants, long guarantorId, long guaranteedId) {
        return world.obtainEntityView(guarantorId).has(ecsConstants.guarantees(), guaranteedId);
    }

    public static boolean grantedMilitaryAccess(World world, EcsConstants ecsConstants, long guestId, long hostId) {
        return world.obtainEntityView(guestId).has(ecsConstants.hasMilitaryAccessIn(), hostId);
    }

    public static boolean hasMilitaryAccess(World world, EcsConstants ecsConstants, long guestId, long hostId) {
        return grantedMilitaryAccess(world, ecsConstants, guestId, hostId) || overlord(world, ecsConstants, hostId) == guestId;
    }

    public static int relation(World world, long countryId, long otherId) {
        EntityView country = world.obtainEntityView(countryId);
        if (!country.has(DiplomaticRelation.class, otherId)) {
            return 0;
        }
        return country.<DiplomaticRelationView>getView(DiplomaticRelation.class, otherId).value();
    }

    public static void changeRelation(World world, long countryId, long otherId, int change) {
        if (change == 0) {
            return;
        }
        int value = Math.clamp(relation(world, countryId, otherId) + change, MIN_RELATION, MAX_RELATION);
        world.obtainEntity(countryId).set(new DiplomaticRelation(value), otherId);
        world.obtainEntity(otherId).set(new DiplomaticRelation(value), countryId);
    }

    public static void ally(World world, EcsConstants ecsConstants, long countryId, long otherId) {
        world.obtainEntity(countryId).add(ecsConstants.alliedWith(), otherId);
        world.obtainEntity(otherId).add(ecsConstants.alliedWith(), countryId);
    }

    public static void breakAlliance(World world, EcsConstants ecsConstants, long countryId, long otherId) {
        world.obtainEntity(countryId).remove(ecsConstants.alliedWith(), otherId);
        world.obtainEntity(otherId).remove(ecsConstants.alliedWith(), countryId);
    }

    public static void guarantee(World world, EcsConstants ecsConstants, long guarantorId, long guaranteedId) {
        world.obtainEntity(guarantorId).add(ecsConstants.guarantees(), guaranteedId);
        world.obtainEntity(guaranteedId).add(ecsConstants.isGuaranteedBy(), guarantorId);
    }

    public static void revokeGuarantee(World world, EcsConstants ecsConstants, long guarantorId, long guaranteedId) {
        world.obtainEntity(guarantorId).remove(ecsConstants.guarantees(), guaranteedId);
        world.obtainEntity(guaranteedId).remove(ecsConstants.isGuaranteedBy(), guarantorId);
    }

    public static void grantMilitaryAccess(World world, EcsConstants ecsConstants, long guestId, long hostId) {
        world.obtainEntity(guestId).add(ecsConstants.hasMilitaryAccessIn(), hostId);
        world.obtainEntity(hostId).add(ecsConstants.grantsMilitaryAccessTo(), guestId);
    }

    public static void removeMilitaryAccess(World world, EcsConstants ecsConstants, long guestId, long hostId) {
        world.obtainEntity(guestId).remove(ecsConstants.hasMilitaryAccessIn(), hostId);
        world.obtainEntity(hostId).remove(ecsConstants.grantsMilitaryAccessTo(), guestId);
    }

    public static void recognise(World world, EcsConstants ecsConstants, long countryId, long otherId) {
        world.obtainEntity(countryId).remove(ecsConstants.doesNotRecognise(), otherId);
    }

    public static void free(World world, EcsConstants ecsConstants, long subjectId) {
        long overlordId = overlord(world, ecsConstants, subjectId);
        if (overlordId == 0) {
            return;
        }
        world.obtainEntity(subjectId).remove(ecsConstants.isColonyOf(), overlordId).remove(ecsConstants.isMandateOf(), overlordId)
            .remove(ecsConstants.isPuppetOf(), overlordId);
        world.obtainEntity(overlordId).remove(ecsConstants.colonizes(), subjectId).remove(ecsConstants.mandates(), subjectId)
            .remove(ecsConstants.isPuppetMasterOf(), subjectId);
        ownershipChanged(world, ecsConstants);
    }

    public static void ownershipChanged(World world, EcsConstants ecsConstants) {
        WarLedgerMutView ledger = world.obtainEntityView(ecsConstants.warLedger()).getMutView(WarLedger.class);
        ledger.ownershipChanges(ledger.ownershipChanges() + 1);
    }

    public static void makeProtectorate(World world, EcsConstants ecsConstants, long overlordId, long subjectId) {
        free(world, ecsConstants, subjectId);
        world.obtainEntity(overlordId).add(ecsConstants.isPuppetMasterOf(), subjectId);
        world.obtainEntity(subjectId).add(ecsConstants.isPuppetOf(), overlordId);
    }

    public static float cost(DiplomaticAction action) {
        return switch (action) {
            case IMPROVE_RELATION -> IMPROVE_RELATION_COST;
            case WORSEN_RELATION -> WORSEN_RELATION_COST;
            case PROPOSE_ALLIANCE -> ALLIANCE_COST;
            case CANCEL_ALLIANCE -> CANCEL_ALLIANCE_COST;
            case GUARANTEE -> GUARANTEE_COST;
            case REVOKE_GUARANTEE -> REVOKE_GUARANTEE_COST;
            case ASK_MILITARY_ACCESS, GIVE_MILITARY_ACCESS, REVOKE_MILITARY_ACCESS, RENOUNCE_MILITARY_ACCESS -> MILITARY_ACCESS_COST;
            case RECOGNISE -> RECOGNITION_COST;
        };
    }

    public static int relationChange(DiplomaticAction action, boolean accepted) {
        if (!accepted) {
            return switch (action) {
                case PROPOSE_ALLIANCE -> ALLIANCE_DECLINED_RELATION;
                case ASK_MILITARY_ACCESS -> ACCESS_DECLINED_RELATION;
                default -> 0;
            };
        }
        return switch (action) {
            case IMPROVE_RELATION -> IMPROVE_RELATION_CHANGE;
            case WORSEN_RELATION -> WORSEN_RELATION_CHANGE;
            case PROPOSE_ALLIANCE -> ALLIANCE_ACCEPTED_RELATION;
            case CANCEL_ALLIANCE -> ALLIANCE_CANCELLED_RELATION;
            case REVOKE_GUARANTEE -> GUARANTEE_REVOKED_RELATION;
            case ASK_MILITARY_ACCESS -> ACCESS_ACCEPTED_RELATION;
            case GIVE_MILITARY_ACCESS -> ACCESS_GIVEN_RELATION;
            case REVOKE_MILITARY_ACCESS -> ACCESS_REVOKED_RELATION;
            case GUARANTEE, RENOUNCE_MILITARY_ACCESS, RECOGNISE -> 0;
        };
    }

    public static DiplomaticRefusal refusal(World world, EcsConstants ecsConstants, long countryId, long targetId, DiplomaticAction action) {
        if (countryId == targetId) {
            return DiplomaticRefusal.SELF;
        }
        if (!sovereign(world, ecsConstants, countryId)) {
            return DiplomaticRefusal.NOT_SOVEREIGN;
        }
        if (!sovereign(world, ecsConstants, targetId)) {
            return DiplomaticRefusal.TARGET_NOT_SOVEREIGN;
        }
        if (action == DiplomaticAction.RECOGNISE) {
            if (recognises(world, ecsConstants, countryId, targetId)) {
                return DiplomaticRefusal.ALREADY_DONE;
            }
        } else if (!recognises(world, ecsConstants, countryId, targetId) || !recognises(world, ecsConstants, targetId, countryId)) {
            return DiplomaticRefusal.NOT_RECOGNISED;
        }
        CountryDiplomacyView diplomacy = world.obtainEntityView(countryId).getView(CountryDiplomacy.class);
        if (diplomacy.influence() < cost(action)) {
            return DiplomaticRefusal.NO_INFLUENCE;
        }
        float neutrality = diplomacy.neutrality();
        int relation = relation(world, countryId, targetId);
        return switch (action) {
            case IMPROVE_RELATION -> relation >= MAX_RELATION ? DiplomaticRefusal.RELATION_AT_LIMIT : DiplomaticRefusal.NONE;
            case WORSEN_RELATION -> relation <= MIN_RELATION ? DiplomaticRefusal.RELATION_AT_LIMIT : DiplomaticRefusal.NONE;
            case PROPOSE_ALLIANCE -> allied(world, ecsConstants, countryId, targetId) ? DiplomaticRefusal.ALREADY_DONE
                : neutrality >= ENGAGEMENT_NEUTRALITY_LIMIT ? DiplomaticRefusal.NEUTRALITY : DiplomaticRefusal.NONE;
            case CANCEL_ALLIANCE -> allied(world, ecsConstants, countryId, targetId) ? DiplomaticRefusal.NONE : DiplomaticRefusal.NOTHING_TO_UNDO;
            case GUARANTEE -> guarantees(world, ecsConstants, countryId, targetId) ? DiplomaticRefusal.ALREADY_DONE
                : neutrality >= ENGAGEMENT_NEUTRALITY_LIMIT ? DiplomaticRefusal.NEUTRALITY : DiplomaticRefusal.NONE;
            case REVOKE_GUARANTEE -> guarantees(world, ecsConstants, countryId, targetId) ? DiplomaticRefusal.NONE : DiplomaticRefusal.NOTHING_TO_UNDO;
            case ASK_MILITARY_ACCESS -> grantedMilitaryAccess(world, ecsConstants, countryId, targetId) ? DiplomaticRefusal.ALREADY_DONE : DiplomaticRefusal.NONE;
            case GIVE_MILITARY_ACCESS -> grantedMilitaryAccess(world, ecsConstants, targetId, countryId) ? DiplomaticRefusal.ALREADY_DONE : DiplomaticRefusal.NONE;
            case REVOKE_MILITARY_ACCESS -> grantedMilitaryAccess(world, ecsConstants, targetId, countryId) ? DiplomaticRefusal.NONE : DiplomaticRefusal.NOTHING_TO_UNDO;
            case RENOUNCE_MILITARY_ACCESS -> grantedMilitaryAccess(world, ecsConstants, countryId, targetId) ? DiplomaticRefusal.NONE : DiplomaticRefusal.NOTHING_TO_UNDO;
            case RECOGNISE -> DiplomaticRefusal.NONE;
        };
    }

    public static boolean accepts(World world, long targetId, long countryId, DiplomaticAction action) {
        return switch (action) {
            case PROPOSE_ALLIANCE -> world.obtainEntityView(targetId).<CountryDiplomacyView>getView(CountryDiplomacy.class).neutrality() < ENGAGEMENT_NEUTRALITY_LIMIT
                && relation(world, targetId, countryId) >= ACCEPTANCE_RELATION;
            case ASK_MILITARY_ACCESS -> relation(world, targetId, countryId) >= ACCEPTANCE_RELATION;
            default -> true;
        };
    }

    public static boolean perform(World world, EcsConstants ecsConstants, long countryId, long targetId, DiplomaticAction action) {
        CountryDiplomacyMutView diplomacy = world.obtainEntityView(countryId).getMutView(CountryDiplomacy.class);
        diplomacy.influence(diplomacy.influence() - cost(action));
        boolean accepted = accepts(world, targetId, countryId, action);
        if (accepted) {
            switch (action) {
                case IMPROVE_RELATION, WORSEN_RELATION -> {
                }
                case PROPOSE_ALLIANCE -> ally(world, ecsConstants, countryId, targetId);
                case CANCEL_ALLIANCE -> breakAlliance(world, ecsConstants, countryId, targetId);
                case GUARANTEE -> guarantee(world, ecsConstants, countryId, targetId);
                case REVOKE_GUARANTEE -> revokeGuarantee(world, ecsConstants, countryId, targetId);
                case ASK_MILITARY_ACCESS -> grantMilitaryAccess(world, ecsConstants, countryId, targetId);
                case GIVE_MILITARY_ACCESS -> grantMilitaryAccess(world, ecsConstants, targetId, countryId);
                case REVOKE_MILITARY_ACCESS -> removeMilitaryAccess(world, ecsConstants, targetId, countryId);
                case RENOUNCE_MILITARY_ACCESS -> removeMilitaryAccess(world, ecsConstants, countryId, targetId);
                case RECOGNISE -> recognise(world, ecsConstants, countryId, targetId);
            }
        }
        changeRelation(world, countryId, targetId, relationChange(action, accepted));
        return accepted;
    }
}
