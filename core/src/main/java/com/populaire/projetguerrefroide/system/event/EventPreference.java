package com.populaire.projetguerrefroide.system.event;

public enum EventPreference {
    HISTORICAL,
    PLAUSIBLE,
    FREE;

    private static final EventPreference[] VALUES = values();

    public static EventPreference of(int ordinal) {
        return VALUES[ordinal];
    }
}
