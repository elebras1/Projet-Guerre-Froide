package com.populaire.projetguerrefroide.component;

import io.github.elebras1.flecs.annotation.Component;
import io.github.elebras1.flecs.annotation.FixedArray;

import static com.populaire.projetguerrefroide.simulation.Constants.*;

@Component
public record GovernmentPolicy(
    @FixedArray(length = MAX_GOVERNMENT_ASSOCIATED_IDEOLOGIES) long[] associatedIdeologieIds,
    @FixedArray(length = LAW_COUNT) long[] supportedLawGroupIds,
    @FixedArray(length = LAW_COUNT) long[] supportedLawIds,
    int index) {
}
