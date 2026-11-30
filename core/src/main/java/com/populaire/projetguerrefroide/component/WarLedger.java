package com.populaire.projetguerrefroide.component;

import io.github.elebras1.flecs.annotation.Component;

@Component
public record WarLedger(
    int controlChanges,
    int ownershipChanges,
    int playerOccupations,
    long lastOccupiedProvinceId,
    long lastOccupierId,
    int playerOffers,
    long lastOfferId,
    long lastOfferFromId,
    int lastOfferGoal,
    int playerCalls,
    long lastCallId) {
}
