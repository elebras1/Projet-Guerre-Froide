package com.populaire.projetguerrefroide.component;

import io.github.elebras1.flecs.annotation.Component;
import io.github.elebras1.flecs.annotation.FixedArray;

import static com.populaire.projetguerrefroide.simulation.Constants.IDEOLOGY_COUNT;

@Component
public record RegionGuerrilla(
    @FixedArray(length = IDEOLOGY_COUNT) float[] supporters,
    long population,
    long controllerId,
    boolean contested,
    long countryId,
    long occupierId,
    long provinceId,
    float guerrillaStrength,
    float occupierStrength) {
}
