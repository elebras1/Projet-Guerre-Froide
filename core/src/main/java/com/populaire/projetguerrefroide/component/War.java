package com.populaire.projetguerrefroide.component;

import io.github.elebras1.flecs.annotation.Component;

@Component
public record War(
    long attackerId,
    long defenderId,
    int startDay,
    int frontDay,
    float attackerBattleScore,
    float defenderBattleScore,
    int battles,
    int goalType,
    long goalTargetId,
    long goalSubjectId,
    float score,
    float cost,
    long offerFromId,
    float attackerValue,
    float attackerOccupied,
    float defenderValue,
    float defenderOccupied,
    float goalValue,
    float dependentsValue,
    String nameId) {
}
