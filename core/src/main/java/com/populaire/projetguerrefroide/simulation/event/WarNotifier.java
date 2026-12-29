package com.populaire.projetguerrefroide.simulation.event;

import com.github.tommyettinger.ds.LongLongMap;
import com.github.tommyettinger.ds.LongSet;
import com.populaire.projetguerrefroide.component.CountryExhaustion;
import com.populaire.projetguerrefroide.component.CountryExhaustionView;
import com.populaire.projetguerrefroide.component.CountryWarSupport;
import com.populaire.projetguerrefroide.component.PeaceOffer;
import com.populaire.projetguerrefroide.component.PeaceOfferView;
import com.populaire.projetguerrefroide.component.AllyCall;
import com.populaire.projetguerrefroide.component.AllyCallView;
import com.populaire.projetguerrefroide.component.War;
import com.populaire.projetguerrefroide.component.WarLedger;
import com.populaire.projetguerrefroide.component.WarLedgerView;
import com.populaire.projetguerrefroide.component.WarView;
import com.populaire.projetguerrefroide.protocol.SimulationHeader;
import com.populaire.projetguerrefroide.protocol.event.EventKind;
import com.populaire.projetguerrefroide.protocol.event.EventRing;
import com.populaire.projetguerrefroide.simulation.EcsConstants;
import com.populaire.projetguerrefroide.system.politics.PoliticsUtils;
import com.populaire.projetguerrefroide.system.war.WarUtils;
import io.github.elebras1.flecs.World;

import static com.populaire.projetguerrefroide.simulation.Constants.CAPITULATION_WARNING_DAYS;

public final class WarNotifier {
    private final EventRing events;
    private final SimulationHeader header;
    private final LongSet wars = new LongSet();
    private final LongSet currentWars = new LongSet();
    private final LongLongMap enemies = new LongLongMap();
    private long countryId;
    private int controlChanges;
    private int ownershipChanges;
    private int frontParticipations;
    private int battles;
    private int battleResults;
    private int occupations;
    private int offers;
    private int calls;
    private boolean capitulationNear;

    public WarNotifier(EventRing events, SimulationHeader header) {
        this.events = events;
        this.header = header;
    }

    public void check(World world, EcsConstants ecsConstants, long playerCountryId) {
        WarLedgerView ledger = world.obtainEntityView(ecsConstants.warLedger()).getView(WarLedger.class);
        if (ledger.controlChanges() != this.controlChanges) {
            this.controlChanges = ledger.controlChanges();
            this.header.publishControlChange();
        }
        if (ledger.frontParticipations() != this.frontParticipations) {
            this.frontParticipations = ledger.frontParticipations();
            this.header.publishControlChange();
        }
        if (ledger.ownershipChanges() != this.ownershipChanges) {
            this.ownershipChanges = ledger.ownershipChanges();
            this.header.publishOwnershipChange();
        }
        if (ledger.playerBattles() != this.battles) {
            this.battles = ledger.playerBattles();
            this.events.publish(EventKind.BATTLE_STARTED, ledger.lastBattleProvinceId(), playerCountryId, 0d);
        }
        if (ledger.playerBattleResults() != this.battleResults) {
            this.battleResults = ledger.playerBattleResults();
            this.events.publish(EventKind.BATTLE_ENDED, ledger.lastResultProvinceId(), playerCountryId, ledger.lastResultWon() ? 1d : 0d);
        }
        if (ledger.playerOccupations() != this.occupations) {
            this.occupations = ledger.playerOccupations();
            this.events.publish(EventKind.PROVINCE_OCCUPIED, ledger.lastOccupiedProvinceId(), ledger.lastOccupierId(), 0d);
        }
        if (ledger.playerOffers() != this.offers) {
            this.offers = ledger.playerOffers();
            long offerId = ledger.lastOfferId();
            if (world.isAlive(offerId)) {
                long warId = world.obtainEntityView(offerId).<PeaceOfferView>getView(PeaceOffer.class).warId();
                this.events.publish(EventKind.PEACE_OFFERED, warId, ledger.lastOfferFromId(), ledger.lastOfferGoal());
            }
        }
        if (ledger.playerCalls() != this.calls) {
            this.calls = ledger.playerCalls();
            long callId = ledger.lastCallId();
            if (world.isAlive(callId)) {
                AllyCallView call = world.obtainEntityView(callId).getView(AllyCall.class);
                long defenderId = call.defenderId();
                long attackerId = world.obtainEntityView(call.warId()).<WarView>getView(War.class).attackerId();
                this.events.publish(EventKind.ALLY_CALLED, callId, defenderId, attackerId);
            }
        }
        if (playerCountryId == 0) {
            return;
        }
        boolean newPlayer = playerCountryId != this.countryId;
        this.countryId = playerCountryId;
        if (newPlayer) {
            this.wars.clear();
            this.enemies.clear();
        }
        this.currentWars.clear();
        for (int i = 0; ; i++) {
            long warId = WarUtils.war(world, ecsConstants, playerCountryId, i);
            if (warId == 0) {
                break;
            }
            this.currentWars.add(warId);
            if (!this.wars.contains(warId)) {
                long enemyId = WarUtils.enemyLeader(world, ecsConstants, warId, playerCountryId);
                this.enemies.put(warId, enemyId);
                if (!newPlayer) {
                    this.events.publish(EventKind.WAR_DECLARED, warId, enemyId, 0d);
                }
            }
        }
        if (!newPlayer) {
            LongSet.LongSetIterator iterator = this.wars.iterator();
            while (iterator.hasNext()) {
                long warId = iterator.nextLong();
                if (!this.currentWars.contains(warId)) {
                    this.events.publish(EventKind.PEACE_SIGNED, warId, this.enemies.remove(warId), 0d);
                }
            }
        }
        this.wars.clear();
        this.wars.addAll(this.currentWars);
        this.checkCapitulation(world, ecsConstants, playerCountryId);
    }

    private void checkCapitulation(World world, EcsConstants ecsConstants, long playerCountryId) {
        long threatenedWarId = this.threatenedWar(world, ecsConstants, playerCountryId);
        if (threatenedWarId == 0) {
            this.capitulationNear = false;
            return;
        }
        int today = PoliticsUtils.today(world, ecsConstants);
        float exhaustion = world.obtainEntityView(playerCountryId).<CountryExhaustionView>getView(CountryExhaustion.class).value();
        int capitulationDay = WarUtils.capitulationDay(world.obtainEntityView(playerCountryId).getView(CountryWarSupport.class), exhaustion, today);
        boolean near = capitulationDay - today <= CAPITULATION_WARNING_DAYS;
        if (near && !this.capitulationNear) {
            this.events.publish(EventKind.CAPITULATION_NEAR, threatenedWarId, playerCountryId, capitulationDay);
        }
        this.capitulationNear = near;
    }

    private long threatenedWar(World world, EcsConstants ecsConstants, long playerCountryId) {
        for (int i = 0; ; i++) {
            long warId = WarUtils.war(world, ecsConstants, playerCountryId, i);
            if (warId == 0 || WarUtils.capitulates(world.obtainEntityView(warId).getView(War.class), playerCountryId)) {
                return warId;
            }
        }
    }
}
