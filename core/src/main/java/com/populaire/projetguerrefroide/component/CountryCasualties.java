package com.populaire.projetguerrefroide.component;

import io.github.elebras1.flecs.annotation.Component;
import io.github.elebras1.flecs.annotation.FixedArray;

import static com.populaire.projetguerrefroide.simulation.Constants.POP_TYPE_COUNT;

@Component
public record CountryCasualties(@FixedArray(length = POP_TYPE_COUNT) float[] deaths) {
}
