package com.populaire.projetguerrefroide.protocol.event;

public enum EventKind {
    BUILDING_LEVEL_UP,
    COMMAND_REJECTED,
    LAW_ENACTED,
    LAW_REJECTED,
    COUNTRY_EVENT,
    DIPLOMACY_RESULT,
    WORLD_NEWS;

    private static final EventKind[] VALUES = values();

    public static EventKind of(int ordinal) {
        return VALUES[ordinal];
    }
}
