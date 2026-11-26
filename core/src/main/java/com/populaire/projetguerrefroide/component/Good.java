package com.populaire.projetguerrefroide.component;

import io.github.elebras1.flecs.annotation.Component;

@Component
public record Good(float cost, float value, float stockDecay, float stockDays, int tariffCategory) {
}
