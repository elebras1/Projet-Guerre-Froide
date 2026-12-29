package com.populaire.projetguerrefroide.component;

import io.github.elebras1.flecs.annotation.Component;
import io.github.elebras1.flecs.annotation.FixedArray;

import static com.populaire.projetguerrefroide.simulation.Constants.MAX_GOODS;

@Component
public record UnitConstruction(
    long countryId,
    long unitTypeId,
    long provinceId,
    int daysLeft,
    double committedCost,
    @FixedArray(length = MAX_GOODS) int[] goodIndexes,
    @FixedArray(length = MAX_GOODS) float[] goodsLeft,
    @FixedArray(length = MAX_GOODS) float[] dailyGoods,
    @FixedArray(length = MAX_GOODS) float[] demandedGoods) {
}
