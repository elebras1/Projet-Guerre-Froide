package com.populaire.projetguerrefroide.component;

import io.github.elebras1.flecs.annotation.Component;
import io.github.elebras1.flecs.annotation.FixedArray;

import static com.populaire.projetguerrefroide.simulation.Constants.MAX_TERRAINS;

@Component
public record FormationStrength(
    int units,
    float strength,
    float organisation,
    float attack,
    float defence,
    float weakest,
    int escorts,
    float endurance,
    float sweep,
    @FixedArray(length = MAX_TERRAINS) float[] speeds) {
}
