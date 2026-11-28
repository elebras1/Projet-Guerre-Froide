package com.populaire.projetguerrefroide.component;

import io.github.elebras1.flecs.annotation.Component;

@Component
public record EventSettings(long seed, int preference, int playerEventCount, long lastPlayerEventId, int newsCount, long lastNewsEventId, long lastNewsCountryId) {
}
