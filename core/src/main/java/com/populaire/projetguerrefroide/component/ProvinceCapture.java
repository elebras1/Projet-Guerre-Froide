package com.populaire.projetguerrefroide.component;

import io.github.elebras1.flecs.annotation.Component;

@Component
public record ProvinceCapture(long warId, int side, long countryId, float share) {
}
