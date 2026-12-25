package com.populaire.projetguerrefroide.component;

import io.github.elebras1.flecs.annotation.Component;

@Component
public record ProvinceMilitary(float infrastructure, int fortLevel, long randomKey, long guerrillaId, int portLevel) {
}
