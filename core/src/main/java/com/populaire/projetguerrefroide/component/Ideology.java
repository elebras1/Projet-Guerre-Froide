package com.populaire.projetguerrefroide.component;

import io.github.elebras1.flecs.annotation.Component;

@Component
public record Ideology(int color, byte factionDriftingSpeed, int index, boolean radical) {
}
