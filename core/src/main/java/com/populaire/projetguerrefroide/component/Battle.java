package com.populaire.projetguerrefroide.component;

import io.github.elebras1.flecs.annotation.Component;
import io.github.elebras1.flecs.annotation.FixedArray;

import static com.populaire.projetguerrefroide.simulation.Constants.BASE_COMBAT_WIDTH;

@Component
public record Battle(
    long warId,
    long attackerId,
    long defenderId,
    boolean warAttackerAttacks,
    int startDay,
    int attackerDice,
    int defenderDice,
    long nextBattleProvinceId,
    boolean guerrilla,
    boolean surprise,
    int engagedAttackerUnits,
    int engagedDefenderUnits,
    float attackerLosses,
    float defenderLosses,
    int winner,
    float attackerStrength,
    float defenderStrength,
    int attackerReserve,
    int defenderReserve,
    int attackerFrontCount,
    int attackerBackCount,
    int defenderFrontCount,
    int defenderBackCount,
    @FixedArray(length = BASE_COMBAT_WIDTH) long[] attackerFront,
    @FixedArray(length = BASE_COMBAT_WIDTH) long[] attackerBack,
    @FixedArray(length = BASE_COMBAT_WIDTH) long[] defenderFront,
    @FixedArray(length = BASE_COMBAT_WIDTH) long[] defenderBack) {
}
