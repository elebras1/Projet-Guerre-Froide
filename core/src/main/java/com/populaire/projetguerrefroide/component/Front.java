package com.populaire.projetguerrefroide.component;

import io.github.elebras1.flecs.annotation.Component;

@Component
public record Front(
    long warId,
    int attackerProvinces,
    int defenderProvinces,
    long attackerPopulation,
    long defenderPopulation,
    float attackerProgress,
    float defenderProgress,
    float attackerStrength,
    float defenderStrength,
    float attackerAdvancing,
    float defenderAdvancing,
    int attackerAdvancingUnits,
    int defenderAdvancingUnits,
    int battleSide,
    int battleCount,
    long battleProvinceId,
    long mergedIntoId) {
}
