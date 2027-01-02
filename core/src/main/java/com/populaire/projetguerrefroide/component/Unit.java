package com.populaire.projetguerrefroide.component;

import io.github.elebras1.flecs.annotation.Component;
import io.github.elebras1.flecs.annotation.FixedArray;

import static com.populaire.projetguerrefroide.simulation.Constants.MAX_CREW_TYPES;
import static com.populaire.projetguerrefroide.simulation.Constants.MAX_GOODS;
import static com.populaire.projetguerrefroide.simulation.Constants.MAX_TERRAINS;

@Component
public record Unit(
    long forceTypeTagId,
    long typeTagId,
    float attack,
    float defence,
    int priority,
    int defaultOrganisation,
    int supplyConsumption,
    int weightedValue,
    int buildTime,
    float maximumSpeed,
    float endurance,
    float detectionRange,
    float maxStrength,
    @FixedArray(length = MAX_GOODS) int[] buildCostGoodIndexes,
    @FixedArray(length = MAX_GOODS) float[] buildCostAmounts,
    @FixedArray(length = MAX_GOODS) int[] supplyCostGoodIndexes,
    @FixedArray(length = MAX_GOODS) long[] supplyCostIds,
    @FixedArray(length = MAX_GOODS) float[] supplyCostAmounts,
    @FixedArray(length = MAX_CREW_TYPES) int[] crewPopTypeIndexes,
    @FixedArray(length = MAX_CREW_TYPES) float[] crewAmounts,
    @FixedArray(length = MAX_TERRAINS) float[] terrainAttack,
    @FixedArray(length = MAX_TERRAINS) float[] terrainDefence,
    @FixedArray(length = MAX_TERRAINS) float[] terrainMovement,
    @FixedArray(length = MAX_TERRAINS) float[] terrainAttrition,
    float fortAttack,
    float fortDefence) {

}
