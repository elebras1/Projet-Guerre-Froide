package com.populaire.projetguerrefroide.component;

import io.github.elebras1.flecs.annotation.Component;
import io.github.elebras1.flecs.annotation.FixedArray;

import static com.populaire.projetguerrefroide.simulation.Constants.IDEOLOGY_COUNT;

@Component
public record PopulationIdeology(@FixedArray(length = IDEOLOGY_COUNT) float[] shares) {
}
