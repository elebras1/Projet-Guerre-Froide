package com.populaire.projetguerrefroide.component;

import io.github.elebras1.flecs.annotation.Component;

@Component
public record CountryModernization(
    float startProductivity,
    float technicalLevel,
    float startEfficiency,
    float utilization,
    double capital,
    double equipmentCapital,
    double efficientCapital,
    double usedCapital) {
}
