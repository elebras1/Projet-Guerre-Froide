package com.populaire.projetguerrefroide.component;

import io.github.elebras1.flecs.annotation.Component;

@Component
public record SeaTheatre(
    long warId,
    long zoneId,
    int attackerFleets,
    int defenderFleets,
    float attackerForce,
    float defenderForce,
    float attackerSweep,
    float defenderSweep) {
}
