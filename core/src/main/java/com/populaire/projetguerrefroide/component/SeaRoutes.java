package com.populaire.projetguerrefroide.component;

import io.github.elebras1.flecs.annotation.Component;
import io.github.elebras1.flecs.annotation.FixedArray;

import static com.populaire.projetguerrefroide.simulation.Constants.MAX_ADJACENCIES;

@Component
public record SeaRoutes(
    int index,
    int count,
    @FixedArray(length = MAX_ADJACENCIES) long[] provinceIds,
    @FixedArray(length = MAX_ADJACENCIES) int[] provinceIndexes,
    @FixedArray(length = MAX_ADJACENCIES) float[] distances) {
}
