package com.populaire.projetguerrefroide.component;

import io.github.elebras1.flecs.annotation.Component;

@Component
public record ResourceGatheringType(
    int workforce,
    int workerPopTypeIndex,
    long workerPopTypeId,
    float workerPopTypeRatio,
    float workerEffectMultiplier,
    int slavePopTypeIndex,
    long slavePopTypeId,
    float slavePopTypeRatio,
    float slaveEffectMultiplier,
    float endowmentShare,
    boolean familyFarm) {

}
