package com.populaire.projetguerrefroide.system.event;

public record Reinforcement(Force[] forces, Wing[] wings) {

    public record Force(long forceTypeTagId, long provinceId, long baseId, String nameId, Troop[] troops) {
    }

    public record Wing(long baseId, Troop troop) {
    }

    public record Troop(long typeId, float strength, float organisation, float experience, String nameId) {
    }
}
