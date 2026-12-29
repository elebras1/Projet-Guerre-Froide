package com.populaire.projetguerrefroide.component;

import io.github.elebras1.flecs.annotation.Component;

@Component
public record CountryWarSupport(float value, float weekDeaths, long inPlayPopulation, long occupiedPopulation, boolean capitalLost, float occupiedPercent, float lossPercent) {
}
