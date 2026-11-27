package com.populaire.projetguerrefroide.component;

import io.github.elebras1.flecs.annotation.Component;
import io.github.elebras1.flecs.annotation.FixedArray;

import static com.populaire.projetguerrefroide.simulation.Constants.IDEOLOGY_COUNT;

@Component
public record CountryPolitics(
    @FixedArray(length = IDEOLOGY_COUNT) float[] startPopularity,
    @FixedArray(length = IDEOLOGY_COUNT) float[] popularity,
    @FixedArray(length = IDEOLOGY_COUNT) float[] voteIntentions,
    @FixedArray(length = IDEOLOGY_COUNT) float[] lastVotes,
    float nationalUnity,
    float militancy,
    float consciousness,
    double populationSum,
    double politicalWeightSum,
    double lawSupportSum,
    long politicalPowerLawId,
    long enactingLawId,
    int enactmentEndDay,
    float lawSupport,
    long lastEnactedLawId,
    boolean lastEnactmentPassed,
    int lastEnactmentDay,
    float lastEnactmentSupport,
    long pendingOppositionLawId,
    int nextElectionDay,
    int electionTerm,
    int lastElectionDay) {
}
