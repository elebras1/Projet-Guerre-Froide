package com.populaire.projetguerrefroide.component;

import io.github.elebras1.flecs.annotation.Component;

@Component
public record PeaceOffer(
    long warId,
    long fromId,
    int goalType,
    long subjectId,
    int day) {
}
