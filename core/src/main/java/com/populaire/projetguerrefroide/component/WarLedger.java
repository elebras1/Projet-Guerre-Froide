package com.populaire.projetguerrefroide.component;

import io.github.elebras1.flecs.annotation.Component;

@Component
public record WarLedger(
    int controlChanges,
    int ownershipChanges,
    int casualtyDay,
    int playerBattles,
    long lastBattleProvinceId,
    int playerBattleResults,
    long lastResultProvinceId,
    boolean lastResultWon,
    int playerOccupations,
    long lastOccupiedProvinceId,
    long lastOccupierId,
    int playerOffers,
    long lastOfferId,
    long lastOfferFromId,
    int lastOfferGoal,
    int playerCalls,
    long lastCallId,
    int frontControlChanges,
    int frontOwnershipChanges,
    int frontParticipations) {
}
