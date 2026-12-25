package com.populaire.projetguerrefroide.component;

import io.github.elebras1.flecs.annotation.Component;

@Component
public record RegionVolunteers(float pledged, long formationId) {
}
