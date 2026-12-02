package com.populaire.projetguerrefroide.component;

import io.github.elebras1.flecs.annotation.Component;

@Component
public record ProvinceTransfer(
    long ownerId,
    long previousOwnerId,
    long previousRegionInstanceId,
    double deposits) {
}
