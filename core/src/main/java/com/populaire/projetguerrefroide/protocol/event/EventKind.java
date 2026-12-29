package com.populaire.projetguerrefroide.protocol.event;

public enum EventKind {
    BUILDING_LEVEL_UP,
    COMMAND_REJECTED,
    LAW_ENACTED,
    LAW_REJECTED,
    COUNTRY_EVENT,
    DIPLOMACY_RESULT,
    WORLD_NEWS,
    WAR_DECLARED,
    WAR_JOINED,
    PEACE_OFFERED,
    ALLY_CALLED,
    PEACE_SIGNED,
    CAPITULATION_NEAR,
    BATTLE_STARTED,
    BATTLE_ENDED,
    PROVINCE_OCCUPIED,
    UNIT_DELIVERED;

    private static final EventKind[] VALUES = values();

    public static EventKind of(int ordinal) {
        return VALUES[ordinal];
    }
}
