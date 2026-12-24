package com.populaire.projetguerrefroide.protocol.response;

public enum IndustryLimit {
    MACHINES, BUYERS, WORKERS, MATERIALS, UPKEEP, WORKS;

    private final String key = "INDUSTRY_LIMIT_" + this.name();

    public String key() {
        return this.key;
    }
}
