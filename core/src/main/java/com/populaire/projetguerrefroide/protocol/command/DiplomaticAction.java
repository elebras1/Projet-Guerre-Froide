package com.populaire.projetguerrefroide.protocol.command;

public enum DiplomaticAction {
    IMPROVE_RELATION,
    WORSEN_RELATION,
    PROPOSE_ALLIANCE,
    CANCEL_ALLIANCE,
    GUARANTEE,
    REVOKE_GUARANTEE,
    ASK_MILITARY_ACCESS,
    GIVE_MILITARY_ACCESS,
    REVOKE_MILITARY_ACCESS,
    RENOUNCE_MILITARY_ACCESS,
    RECOGNISE;

    private static final DiplomaticAction[] VALUES = values();

    public static DiplomaticAction of(int ordinal) {
        return VALUES[ordinal];
    }
}
