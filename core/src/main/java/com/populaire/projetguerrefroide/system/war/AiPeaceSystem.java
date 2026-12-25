package com.populaire.projetguerrefroide.system.war;

import com.populaire.projetguerrefroide.component.PeaceOffer;
import com.populaire.projetguerrefroide.component.PeaceOfferMutView;
import com.populaire.projetguerrefroide.component.PeaceTreaty;
import com.populaire.projetguerrefroide.component.War;
import com.populaire.projetguerrefroide.component.WarLedger;
import com.populaire.projetguerrefroide.component.WarLedgerMutView;
import com.populaire.projetguerrefroide.component.WarMutView;
import com.populaire.projetguerrefroide.protocol.command.WarGoal;
import com.populaire.projetguerrefroide.simulation.EcsConstants;
import com.populaire.projetguerrefroide.system.politics.PoliticsUtils;
import io.github.elebras1.flecs.Field;
import io.github.elebras1.flecs.Iter;
import io.github.elebras1.flecs.World;

import static com.populaire.projetguerrefroide.simulation.Constants.AI_PEACE_OFFER_DAYS;
import static com.populaire.projetguerrefroide.simulation.Constants.ARMISTICE_STALL_DAYS;
import static com.populaire.projetguerrefroide.simulation.Constants.MILITARY_AI_DAYS;

public class AiPeaceSystem {
    private final EcsConstants ecsConstants;

    public AiPeaceSystem(World ecsWorld, EcsConstants ecsConstants, long phaseId) {
        this.ecsConstants = ecsConstants;
        ecsWorld.system("AiPeaceSystem")
            .kind(phaseId)
            .with(War.class)
            .without(PeaceTreaty.class)
            .write(PeaceTreaty.class)
            .write(PeaceOffer.class)
            .iter(this::negotiate);
    }

    private void negotiate(Iter iter) {
        World world = iter.stage();
        int today = PoliticsUtils.today(world, this.ecsConstants);
        if (today % MILITARY_AI_DAYS != 0) {
            return;
        }
        Field<War> warField = iter.field(War.class, 0);
        for (int i = 0; i < iter.count(); i++) {
            long warId = iter.entity(i);
            WarMutView war = warField.getMutView(i);
            boolean civilWar = WarUtils.civilWar(war);
            long attackerId = war.attackerId();
            long defenderId = war.defenderId();
            boolean attackerPlayer = WarUtils.player(world, this.ecsConstants, attackerId);
            boolean defenderPlayer = WarUtils.player(world, this.ecsConstants, defenderId);
            if (!civilWar && !attackerPlayer && WarUtils.goal(war.goalType()) != WarGoal.STATUS_QUO && WarUtils.goalCovered(war, today)) {
                this.conclude(world, warId, war, attackerId, war.goalType(), war.goalSubjectId(), defenderPlayer, today);
            } else if (today - war.frontDay() >= ARMISTICE_STALL_DAYS && !(attackerPlayer && defenderPlayer)
                && (attackerPlayer || WarUtils.armisticeAccepted(world, attackerId)) && (defenderPlayer || WarUtils.armisticeAccepted(world, defenderId))) {
                this.conclude(world, warId, war, attackerPlayer ? defenderId : attackerId, WarGoal.ARMISTICE.ordinal(), 0L, attackerPlayer || defenderPlayer, today);
            } else if (!civilWar && !attackerPlayer && WarUtils.whitePeaceWanted(war, WarUtils.ATTACKER, today)
                && (defenderPlayer || WarUtils.whitePeaceAccepted(war, WarUtils.DEFENDER, today))) {
                this.conclude(world, warId, war, attackerId, WarGoal.STATUS_QUO.ordinal(), 0L, defenderPlayer, today);
            } else if (!civilWar && !defenderPlayer && WarUtils.whitePeaceWanted(war, WarUtils.DEFENDER, today)
                && (attackerPlayer || WarUtils.whitePeaceAccepted(war, WarUtils.ATTACKER, today))) {
                this.conclude(world, warId, war, defenderId, WarGoal.STATUS_QUO.ordinal(), 0L, attackerPlayer, today);
            }
        }
    }

    private void conclude(World world, long warId, WarMutView war, long fromId, int goalType, long subjectId, boolean playerAnswers, int today) {
        if (!playerAnswers) {
            WarUtils.sign(world, warId, goalType, subjectId);
            return;
        }
        if (war.offerFromId() != 0 || today % AI_PEACE_OFFER_DAYS != 0) {
            return;
        }
        war.offerFromId(fromId);
        long offerId = world.entity();
        PeaceOfferMutView offer = world.obtainEntityView(offerId).ensure(PeaceOffer.class);
        offer.warId(warId);
        offer.fromId(fromId);
        offer.goalType(goalType);
        offer.subjectId(subjectId);
        offer.day(today);
        WarLedgerMutView ledger = world.obtainEntityView(this.ecsConstants.warLedger()).getMutView(WarLedger.class);
        ledger.playerOffers(ledger.playerOffers() + 1);
        ledger.lastOfferId(offerId);
        ledger.lastOfferFromId(fromId);
        ledger.lastOfferGoal(goalType);
    }
}
