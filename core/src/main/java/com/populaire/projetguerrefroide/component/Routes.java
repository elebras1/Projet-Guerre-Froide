package com.populaire.projetguerrefroide.component;

import io.github.elebras1.flecs.annotation.Component;
import io.github.elebras1.flecs.annotation.FixedArray;

import static com.populaire.projetguerrefroide.simulation.Constants.MAX_ROUTES;

@Component
public record Routes(
    int index,
    int count,
    int landmass,
    @FixedArray(length = MAX_ROUTES) long[] provinceIds,
    @FixedArray(length = MAX_ROUTES) int[] provinceIndexes,
    @FixedArray(length = MAX_ROUTES) float[] distances,
    @FixedArray(length = MAX_ROUTES) long[] throughIds, boolean coastal) {
}
