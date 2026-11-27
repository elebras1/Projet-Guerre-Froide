package com.populaire.projetguerrefroide.component;

import io.github.elebras1.flecs.annotation.Component;
import io.github.elebras1.flecs.annotation.FixedArray;

import static com.populaire.projetguerrefroide.simulation.Constants.*;

@Component
public record Law(
    long lawGroupId,
    @FixedArray(length = MAX_LAW_IDEOLOGIES) long[] supportIdeologieIds,
    @FixedArray(length = MAX_LAW_IDEOLOGIES) long[] opponentIdeologieIds,
    @FixedArray(length = IDEOLOGY_COUNT) float[] ideologyPositions,
    @FixedArray(length = MAX_LAW_REQUIREMENTS) int[] requiredTechnologyIndexes,
    @FixedArray(length = POP_TYPE_COUNT) float[] politicalWeights,
    boolean politicalPower,
    boolean partyMembers) {
}
