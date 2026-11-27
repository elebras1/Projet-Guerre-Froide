package com.populaire.projetguerrefroide.component;

import io.github.elebras1.flecs.annotation.Component;
import io.github.elebras1.flecs.annotation.FixedArray;

import static com.populaire.projetguerrefroide.simulation.Constants.*;

@Component
public record PopulationType(
    @FixedArray(length = MAX_LIFE_NEEDS_GOODS) int[] lifeNeedsGoodIndexes,
    @FixedArray(length = MAX_LIFE_NEEDS_GOODS) long[] lifeNeedsGoodIds,
    @FixedArray(length = MAX_LIFE_NEEDS_GOODS) float[] lifeNeedsGoodAmounts,
    @FixedArray(length = MAX_EVERYDAY_NEEDS_GOODS) int[] everydayNeedsGoodIndexes,
    @FixedArray(length = MAX_EVERYDAY_NEEDS_GOODS) long[] everydayNeedsGoodIds,
    @FixedArray(length = MAX_EVERYDAY_NEEDS_GOODS) float[] everydayNeedsGoodAmounts,
    @FixedArray(length = MAX_LUXURY_DEMAND_GOODS) int[] luxuryNeedsGoodIndexes,
    @FixedArray(length = MAX_LUXURY_DEMAND_GOODS) long[] luxuryNeedsGoodIds,
    @FixedArray(length = MAX_LUXURY_DEMAND_GOODS) float[] luxuryNeedsGoodAmounts,
    @FixedArray(length = POP_TYPE_COUNT) float[] promotionWeights,
    @FixedArray(length = POP_TYPE_COUNT) float[] demotionWeights,
    @FixedArray(length = IDEOLOGY_COUNT) boolean[] naturalIdeologies,
    int strata,
    int incomeType,
    int index) {
}

