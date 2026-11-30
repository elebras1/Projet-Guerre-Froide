package com.populaire.projetguerrefroide.component;

import io.github.elebras1.flecs.annotation.Component;

@Component
public record FormationAssignment(long targetId, int order, int arrivalDay, long destinationId) {
}
