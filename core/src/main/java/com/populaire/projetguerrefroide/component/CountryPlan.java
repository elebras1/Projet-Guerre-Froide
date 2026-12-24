package com.populaire.projetguerrefroide.component;

import io.github.elebras1.flecs.annotation.Component;

@Component
public record CountryPlan(
    int priority,
    int number,
    int startDay,
    double startOutput,
    double output,
    float fulfilment,
    float lastFulfilment,
    float modernization) {
}
