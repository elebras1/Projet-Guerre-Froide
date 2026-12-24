package com.populaire.projetguerrefroide.protocol.response;

public enum BuildingOwner {
    STATE("OWNER_STATE"),
    CAPITALISTS("OWNER_CAPITALISTS"),
    WORKERS("OWNER_WORKERS");

    private final String key;

    BuildingOwner(String key) {
        this.key = key;
    }

    public String key() {
        return this.key;
    }
}
